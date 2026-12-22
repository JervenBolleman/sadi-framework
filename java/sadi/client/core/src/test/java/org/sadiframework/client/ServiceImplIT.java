package org.sadiframework.client;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.OwlUtils;

import org.apache.jena.ontology.OntClass;
import org.apache.jena.ontology.OntModel;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.riot.system.streammgr.StreamManager;

/**
 * The network-dependent counterpart of {@link ServiceImplTest}: exercises
 * {@link OwlUtils#getOntClassWithLoad(OntModel, String)}'s fetch, over HTTP,
 * of the ontology that defines an as-yet-unknown class.
 */
public class ServiceImplIT
{
	private static final String DUMMY_NS = "http://sadiframework.org/test/dummy.owl#";
	private static final String DUMMY_INPUT_CLASS = DUMMY_NS + "InputClass";
	private static final String DUMMY_OUTPUT_CLASS = DUMMY_NS + "OutputClass";
	private static final String DUMMY_INPUT_PREDICATE = DUMMY_NS + "inputProperty";
	private static final String DIRECT_INSTANCE = "http://localhost/dummy/directInstance";
	private static final String INFERRED_INSTANCE = "http://localhost/dummy/inferredInstance";

	/* sadiframework.org blocks automated clients, so redirect to a local copy */
	@BeforeAll
	public static void setUpBeforeClass()
	{
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/test/dummy.owl",
				ServiceImplIT.class.getResource("/dummy.owl").toExternalForm());
	}

	@Test
	public void testOntology() throws Exception
	{
		OntModel model = OwlUtils.createDefaultReasoningModel();
		OntClass inputClass = OwlUtils.getOntClassWithLoad(model, DUMMY_INPUT_CLASS);
		assertNotNull(inputClass, String.format("input class %s is undefined", DUMMY_INPUT_CLASS));
		OntClass outputClass = OwlUtils.getOntClassWithLoad(model, DUMMY_OUTPUT_CLASS);
		assertNotNull(outputClass, String.format("output class %s is undefined", DUMMY_OUTPUT_CLASS));
		model.add(createInputModel());
		assertTrue(model.getIndividual(DIRECT_INSTANCE).hasOntClass(inputClass), String.format("direct instance %s does not have type %s", DIRECT_INSTANCE, DUMMY_INPUT_CLASS));
		assertTrue(model.getIndividual(INFERRED_INSTANCE).hasOntClass(inputClass), String.format("indirect instance %s does not have type %s", INFERRED_INSTANCE, DUMMY_INPUT_CLASS));
	}

	private static Model createInputModel()
	{
		Model model = ModelFactory.createDefaultModel();
		Resource inputClass = model.createResource(DUMMY_INPUT_CLASS);
		Property inputProperty = model.createProperty(DUMMY_INPUT_PREDICATE);
		Resource object = model.createResource();

		Resource directInstance = model.createResource(DIRECT_INSTANCE, inputClass);
		directInstance.addProperty(inputProperty, object);

		Resource inferredInstance = model.createResource(INFERRED_INSTANCE);
		inferredInstance.addProperty(inputProperty, object);

		return model;
	}
}
