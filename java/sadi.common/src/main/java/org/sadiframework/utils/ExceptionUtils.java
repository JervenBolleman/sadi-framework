package org.sadiframework.utils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.utils.ExceptionUtils;
import org.sadiframework.vocab.SADI;


import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.RDFList;
import org.apache.jena.rdf.model.ResIterator;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.RDFS;

public class ExceptionUtils
{
	private static final Logger log = LoggerFactory.getLogger(ExceptionUtils.class);
	
	public static final String NS = "http://sadiframework.org/ontologies/sadi.owl#";
	
	public static Model createExceptionModel(Throwable t)
	{
		Model model = ModelFactory.createDefaultModel();
		exceptionToRdf(model, t);
		return model;
	}
	
	public static Resource exceptionToRdf(Model model, Throwable t)
	{
		Resource exception = model.createResource();
		exception.addProperty(RDF.type, SADI.Exception);
		exception.addProperty(RDFS.label, StringUtils.defaultString(t.getMessage(), t.getClass().toString()));
		exception.addProperty(RDFS.comment, t.toString());
		RDFList stackTrace = model.createList();
		for (StackTraceElement e: t.getStackTrace()) {
			Resource element = model.createResource();
			element.addProperty(RDF.type, SADI.StackTraceElement);
			element.addProperty(RDFS.label, e.toString());
			stackTrace = stackTrace.with(element);
		}
		exception.addProperty(SADI.hasStackTrace, stackTrace);
		return exception;
	}
	
	public static String exceptionModelToString(Model model)
	{
		StringBuilder buf = new StringBuilder();
		for (ResIterator i = model.listResourcesWithProperty(RDF.type, SADI.Exception); i.hasNext(); ) {
			Resource exception = i.next();
			try {
				String next = exception.getProperty(RDFS.label).getLiteral().getLexicalForm();
				if (buf.length() > 0)
					buf.append(", ");
				buf.append(next);
			} catch (Exception e) {
				log.warn("error converting RDF exception to string", e);
			}
		}
		return buf.toString();
	}
	
	public static String getStackTrace(Throwable t) {
	    Writer stacktrace = new StringWriter();
	    PrintWriter printWriter = new PrintWriter(stacktrace);
	    t.printStackTrace(printWriter);
	    return stacktrace.toString();
	}
}
