package org.sadiframework.service.example;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sadiframework.SADIException;
import org.sadiframework.utils.OwlUtils;


import org.apache.jena.ontology.OntClass;
import org.apache.jena.ontology.OntModel;

public class LinearRegressionServiceServletTest
{
	private static final Logger log = LoggerFactory.getLogger(LinearRegressionServiceServletTest.class);
	
	private static final String NS = "http://sadiframework.org/examples/regression.owl#";
	
	private OntModel model;
	
	@BeforeEach
	public void before() throws SADIException
	{
		model = OwlUtils.createDefaultReasoningModel();
		log.debug("reading patients.rdf...");
		model.read(LinearRegressionServiceServletTest.class.getResourceAsStream("/fakepatient/patients.rdf"), "");
		log.debug("reading patients.owl...");
		model.read("file:../../../../sadiframework.org/ontologies/patients.owl");
		log.debug("reading regression.owl...");
		model.read("file:src/main/webapp/regression.owl");
		log.debug("preparing...");
		model.prepare();
		log.debug("done");
	}
	
	@AfterEach
	public void after()
	{
		model.close();
		model = null;
	}
	
	@Test
	public void testOWL() throws Exception
	{
		findInstances(model.getOntClass(NS + "X"));
		findInstances(model.getOntClass(NS + "Y"));
		findInstances(model.getOntClass(NS + "PairedValue"));
		findInstances(model.getOntClass(NS + "InputClass"));
	}
	private void findInstances(OntClass c)
	{
		assertTrue(c.listInstances().hasNext(), String.format("failed to identify dynamic instances of %s", c));
	}
}
