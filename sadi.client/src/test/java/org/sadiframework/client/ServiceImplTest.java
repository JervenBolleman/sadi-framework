package org.sadiframework.client;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.SADIException;
import org.sadiframework.client.ServiceImpl;


import org.apache.jena.ontology.Restriction;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.Resource;

public class ServiceImplTest
{
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(ServiceImplTest.class);

	private static final String DUMMY_SERVICE = "http://localhost/dummy";
	private static final String DUMMY_NS = "http://sadiframework.org/test/dummy.owl#";
	private static final String DUMMY_INPUT_CLASS = DUMMY_NS + "InputClass";
	private static final String DUMMY_OUTPUT_CLASS = DUMMY_NS + "OutputClass";
	private static final String DUMMY_INPUT_PREDICATE = DUMMY_NS + "inputProperty";
	private static final String DUMMY_OUTPUT_PREDICATE = DUMMY_NS + "outputProperty";
	private static final String DIRECT_INSTANCE = "http://localhost/dummy/directInstance";
	private static final String INFERRED_INSTANCE = "http://localhost/dummy/inferredInstance";
	private static final String DIRECT_INSTANCE_NO_PROPERTY = "http://localhost/dummy/directInstanceNoProperty";
	
	static ServiceImpl service;
	static Model inputModel;
	
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		service = createDummyService();
		inputModel = createInputModel();
	}
	
	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
		service = null;
		inputModel = null;
	}
	
	private static ServiceImpl createDummyService() throws SADIException
	{
		ServiceImpl service = new ServiceImpl();
		service.setURI(DUMMY_SERVICE);
		service.setInputClassURI(DUMMY_INPUT_CLASS);
		service.setOutputClassURI(DUMMY_OUTPUT_CLASS);
		service.ontModel.read(ServiceImplTest.class.getResourceAsStream("dummy.owl"), DUMMY_NS);
		return service;
	}
	
	private static Model createInputModel() throws Exception
	{
		Model model = ModelFactory.createDefaultModel();
		Resource inputClass = model.createResource(DUMMY_INPUT_CLASS);
		Property inputProperty = model.createProperty(DUMMY_INPUT_PREDICATE);
		Resource object = model.createResource();
		
		Resource directInstance = model.createResource(DIRECT_INSTANCE, inputClass);
		directInstance.addProperty(inputProperty, object);
		
		Resource inferredInstance = model.createResource(INFERRED_INSTANCE);
		inferredInstance.addProperty(inputProperty, object);
		
		model.createResource(DIRECT_INSTANCE_NO_PROPERTY, inputClass);
		
		return model;
	}
	
	// see ServiceImplIT#testOntology for the equivalent test exercising
	// OwlUtils.getOntClassWithLoad's network fetch of an undefined class's
	// defining ontology...

	@Test
	public void testGetRestrictions() throws Exception
	{
		Collection<Restriction> restrictions = service.getRestrictions();
		for (Restriction restriction: restrictions) {
			if (restriction.getOnProperty().getURI().equals(DUMMY_OUTPUT_PREDICATE))
				return;
		}
		fail("service does not provide expected predicate " + DUMMY_OUTPUT_PREDICATE);
	}
	
	@Test
	public void testIsInputInstance() throws Exception
	{
		assertTrue(service.isInputInstance(inputModel.getResource(DIRECT_INSTANCE)), "unrecognized direct input instance");
		assertTrue(service.isInputInstance(inputModel.getResource(INFERRED_INSTANCE)), "unrecognized inferred input instance");
//		assertFalse(service.isInputInstance(inputModel.getResource(DIRECT_INSTANCE_NO_PROPERTY)), "recognized input instance with no properties");
	}
	
	@Test
	public void testDiscoverInputInstances() throws Exception
	{
		Collection<Resource> instances = service.discoverInputInstances(inputModel);
		assertTrue(instances.contains(inputModel.getResource(DIRECT_INSTANCE)), "direct input instance not discovered");
		assertTrue(instances.contains(inputModel.getResource(INFERRED_INSTANCE)), "inferred input instance not discovered");
//		assertFalse(instances.contains(inputModel.getResource(DIRECT_INSTANCE_NO_PROPERTY)), "input instance with no properties discovered");
	}
}
