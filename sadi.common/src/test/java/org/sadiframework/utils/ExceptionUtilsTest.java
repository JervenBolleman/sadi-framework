package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.ExceptionUtils;
import org.sadiframework.utils.RdfUtils;
import org.sadiframework.vocab.SADI;


import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.RDFList;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.RDFS;

public class ExceptionUtilsTest
{
	private static final Logger log = LoggerFactory.getLogger(ExceptionUtils.class);
	
	@Test
	public void testCreateExceptionModel() throws Exception
	{
		String message = "this is the exception message";
		Exception exception = new Exception(message);
		Model model = ExceptionUtils.createExceptionModel(exception);
		log.debug(String.format("exception model:\n%s", RdfUtils.logModel(model)));
	}

	@Test
	public void testExceptionToRdf() throws Exception
	{
		String message = "this is the exception message";
		Exception exception = new Exception(message);
		List<String> stackTraceFromJava = new ArrayList<String>();
		for (StackTraceElement element: exception.getStackTrace()) {
			stackTraceFromJava.add(element.toString());
		}
		
		Model model = ModelFactory.createDefaultModel();
		Resource exceptionNode = ExceptionUtils.exceptionToRdf(model, exception);
		List<String> stackTraceFromRDF = new ArrayList<String>();
		for (RDFNode element: exceptionNode.getProperty(SADI.hasStackTrace).getObject().as(RDFList.class).asJavaList()) {
			stackTraceFromRDF.add(element.as(Resource.class).getProperty(RDFS.label).getLiteral().getLexicalForm());
		}
		
		for (String s: stackTraceFromJava)
			assertTrue(stackTraceFromRDF.contains(s), String.format("missing stack trace element %s", s));
		for (String s: stackTraceFromRDF)
			assertTrue(stackTraceFromJava.contains(s), String.format("superfluous stack trace element %s", s));
	}

	@Test
	public void testExceptionModelToString()
	{
	}
}
