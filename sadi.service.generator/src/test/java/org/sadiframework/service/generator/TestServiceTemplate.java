package org.sadiframework.service.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.beans.ServiceBean;

import org.apache.jena.ontology.OntClass;
import org.apache.jena.ontology.OntModel;
import org.apache.jena.ontology.OntModelSpec;
import org.apache.jena.rdf.model.ModelFactory;

public class TestServiceTemplate
{
	private static final Logger log = LoggerFactory.getLogger(TestServiceTemplate.class);

	@Test
	public void testServiceTemplate() throws Exception
	{
		OntModel model = ModelFactory.createOntologyModel(OntModelSpec.OWL_MEM);
		model.read(TestServiceTemplate.class.getResourceAsStream("/hello.owl"), "http://example.com/hello.owl#");
		OntClass inputClass = model.getOntClass("http://example.com/hello.owl#NamedIndividual");
		OntClass outputClass = model.getOntClass("http://example.com/hello.owl#GreetedIndividual");
		File sourcePackage = File.createTempFile("package", "");
		sourcePackage.delete();
		log.debug(String.format("creating package directory %s", sourcePackage));
		sourcePackage.mkdir();
		File classFile = new File(sourcePackage, "ServiceClass.java");
		String serviceClass = String.format("%s.%s", sourcePackage.getName(), "ServiceClass");
		ServiceBean serviceBean = new ServiceBean();
		serviceBean.setName("hello");
		serviceBean.setInputClassURI(inputClass.getURI());
		serviceBean.setOutputClassURI(outputClass.getURI());
		serviceBean.setContactEmail("incognito@mailinator.com");
		log.debug(String.format("creating class file in %s", classFile));
		new GenerateService().writeClassFile(classFile, serviceClass, inputClass, outputClass, serviceBean, false);
		String[] args = new String[] { "-d", sourcePackage.getParent(), classFile.getAbsolutePath() };
		log.debug(String.format("executing javac with args %s", StringUtils.join(args, " ")));
		JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
		ByteArrayOutputStream compilerOutput = new ByteArrayOutputStream();
		int status = compiler.run(null, null, compilerOutput, args);
		assertEquals(0, status, String.format("javac returned status %d:\n%s", status,
				compilerOutput.toString(StandardCharsets.UTF_8)));
	}
}
