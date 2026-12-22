package org.sadiframework.service;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.SADIException;
import org.sadiframework.client.ServiceFactory;
import org.sadiframework.client.ServiceImpl;
import org.sadiframework.client.ServiceInvocationException;
import org.sadiframework.client.testing.ServiceTester;
import org.sadiframework.service.annotations.URI;
import org.sadiframework.service.ontology.MyGridServiceOntologyHelper;
import org.sadiframework.utils.ModelDiff;
import org.sadiframework.utils.RdfUtils;


import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.util.LocationMapper;
import org.apache.jena.util.ResourceUtils;

public abstract class ServiceServletTestBase
{
	private static final Logger log = LoggerFactory.getLogger(ServiceServletTestBase.class);
	
	public static final String PRODUCTION_URI_PREFIX = "http://sadiframework.org/examples/";
	public static final String LOCAL_URI_PREFIX = String.format("http://localhost:%s/",
	        StringUtils.defaultIfEmpty(System.getProperty("jetty-maven-plugin.port"), "8180"));
	
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		System.setProperty("sadi.service.ignoreForcedURL", "true");
		LocationMapper.get().addAltPrefix(PRODUCTION_URI_PREFIX, LOCAL_URI_PREFIX);
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
		System.clearProperty("sadi.service.ignoreForcedURL");
		LocationMapper.get().removeAltPrefix(PRODUCTION_URI_PREFIX);
	}
	
	private Iterable<org.sadiframework.client.testing.TestCase> getTestCases(ServiceImpl service)
	{
		MyGridServiceOntologyHelper helper = new MyGridServiceOntologyHelper();
		for (RDFNode testCaseNode: helper.getTestCasePath().getValuesRootedAt(service.getServiceModel().getResource(service.getURI()))) {
			Resource testCaseResource = testCaseNode.asResource();
			RDFNode input = helper.getTestInputPath().getValuesRootedAt(testCaseResource).iterator().next();
			if (input.isURIResource() && input.asResource().getURI().startsWith(PRODUCTION_URI_PREFIX)) {
				String newURI = input.asResource().getURI().replaceAll(PRODUCTION_URI_PREFIX, LOCAL_URI_PREFIX);
				input = ResourceUtils.renameResource(input.asResource(), newURI);
			}
			RDFNode output = helper.getTestOutputPath().getValuesRootedAt(testCaseResource).iterator().next();
			if (output.isURIResource() && output.asResource().getURI().startsWith(PRODUCTION_URI_PREFIX)) {
				String newURI = output.asResource().getURI().replaceAll(PRODUCTION_URI_PREFIX, LOCAL_URI_PREFIX);
				output = ResourceUtils.renameResource(output.asResource(), newURI);
			}
		}
		return service.getTestCases();
	}
	
	@Test
	public void testLocalService() throws Exception
	{
		ServiceImpl service = getLocalServiceInstance();
		String serviceFileName = getServiceFileNameBase(service);
		int i=0;
		int fail=0;
		for (org.sadiframework.client.testing.TestCase testCase: getTestCases(service)) {
			++i;
			log.info(String.format("testing case %d", i));
			writeModel(testCase.getInputModel(), String.format("target/%s.input.%d", serviceFileName, i));
			writeModel(testCase.getExpectedOutputModel(), String.format("target/%s.expected.%d", serviceFileName, i));
			Model outputModel;
			try {
				log.debug("calling service");
				outputModel = service.invokeServiceUnparsed(testCase.getInputModel());
//			} catch (IOException e) {
			} catch (ServiceInvocationException e) {
				log.error(String.format("error invoking service %s: %s", service, e.getMessage()), e);
				++fail;
				continue;
			}
			writeModel(outputModel, String.format("target/%s.output.%d", serviceFileName, i));
			log.debug("comparing expected output to actual output");
			if (!compareOutput(outputModel, testCase.getExpectedOutputModel())) {
				++fail;
				continue;
			}
//			try {
//				sanityCheckOutput(service, outputModel);
//			} catch (SADIException e) {
//				log.warn(e.getMessage());
//			}
		}
		if (i == 0)
			fail("no test cases");
		if (fail > 0)
			fail(String.format("failed %d/%d test cases", fail, i));
	}
	
	private String getServiceFileNameBase(ServiceImpl service)
	{
		String[] elements = service.getURI().split("/");
		return elements[elements.length-1];
	}
	
	private void writeModel(Model model, String filename)
	{
		filename = filename.concat(".rdf");
		try {
			model.write(new FileOutputStream(filename), "RDF/XML-ABBREV");
		} catch (FileNotFoundException e) {
			log.error(String.format("error writing to %s", filename), e);
		}
	}
	
	protected boolean compareOutput(Model output, Model expected)
	{
		if (output.isIsomorphicWith(expected)) {
			return true;
		} else {
			ModelDiff diff = ModelDiff.diff(output, expected);
			if (!diff.inXnotY.isEmpty())
				log.error("service output had unexpected statements:\n" + RdfUtils.logStatements("\t", diff.inXnotY));
			if (!diff.inYnotX.isEmpty())
				log.error("service output had missing statements:\n" + RdfUtils.logStatements("\t", diff.inYnotX));
			return false;
		}
	}
	
	protected void sanityCheckOutput(ServiceImpl service, Model output) throws SADIException
	{
		log.debug("sanity checking output");
		ServiceTester.sanityCheckOutput(service, output);
	}
	
	protected String getLocalServiceURL()
	{
		URI annotation = getClass().getAnnotation(URI.class);
		return annotation == null ? null : annotation.value();
	}
	
	protected ServiceImpl getLocalServiceInstance() throws SADIException
	{
            String localServiceURL = getLocalServiceURL();
//	    log.debug(String.format("connecting to local service %s", localServiceURL));
	    return (ServiceImpl)ServiceFactory.createService(localServiceURL);
	}
}
