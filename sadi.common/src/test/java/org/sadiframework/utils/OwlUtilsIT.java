package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.OwlUtils;

import java.util.Set;

import org.apache.jena.ontology.OntModel;
import org.apache.jena.ontology.OntModelSpec;
import org.apache.jena.ontology.OntProperty;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.riot.system.streammgr.LocationMapper;
import org.apache.jena.riot.system.streammgr.StreamManager;

public class OwlUtilsIT
{
	private static final Logger log = LoggerFactory.getLogger(OwlUtilsIT.class);

	/* these test ontologies used to be fetched live from sadiframework.org;
	 * that host now blocks automated clients, so redirect the logical URIs
	 * to local copies bundled as test resources */
	@BeforeAll
	public static void setUpBeforeClass()
	{
		LocationMapper mapper = StreamManager.get().locationMapper();
		mapper.addAltEntry(
				"http://sadiframework.org/ontologies/test/MinimalOntologyTest.owl",
				OwlUtilsIT.class.getResource("MinimalOntologyTest.owl").toExternalForm());
		mapper.addAltEntry(
				"http://sadiframework.org/ontologies/test/InversePropertyTest.owl",
				OwlUtilsIT.class.getResource("InversePropertyTest.owl").toExternalForm());
		mapper.addAltEntry(
				"http://sadiframework.org/ontologies/test.owl",
				OwlUtilsIT.class.getResource("test.owl").toExternalForm());
	}

	@SuppressWarnings("deprecation")
	@Test
	public void testListRestrictedPropertiesString() throws Exception
	{
		String NS = "http://sadiframework.org/ontologies/test.owl#";
		Set<OntProperty> properties = OwlUtils.listRestrictedProperties(NS + "ClassWithRestriction");
		assertTrue(propertyCollectionContains(properties, NS + "restrictedProperty"),
				"class did not provide expected predicate");
	}

	private boolean propertyCollectionContains(Set<OntProperty> properties, String uri)
	{
		for (Property p: properties)
			if (p.getURI().equals(uri))
				return true;
		return false;
	}

	@Test
	public void testLoadMinimalOntologyForUri() throws Exception
	{
		OntModel model = ModelFactory.createOntologyModel( OntModelSpec.OWL_MEM_MICRO_RULE_INF );
		String pURI = "http://sadiframework.org/ontologies/test/InversePropertyTest.owl#p";
		String qURI = "http://sadiframework.org/ontologies/test/InversePropertyTest.owl#q";
		OwlUtils.loadMinimalOntologyForUri(model, pURI);
		OntProperty p = model.getOntProperty(pURI);
		assertNotNull(p, String.format("minimal model missing property %s", p));
		OntProperty q = model.getOntProperty(qURI);
		assertNotNull(q, String.format("minimal model missing property %s", q));
		assertTrue(p.isInverseOf(q), String.format("%s is not an inverse of %s", p, q));
		assertTrue(q.isInverseOf(p), String.format("%s is not an inverse of %s", q, p));
	}

	@Test
	public void testLoadMinimalOntologyFromUri()
	{
		String MINIMAL_ONTOLOGY_NS = "http://sadiframework.org/ontologies/test/MinimalOntologyTest.owl#";
		String rootUri = MINIMAL_ONTOLOGY_NS + "ClassD";

		Resource classD = ResourceFactory.createResource(MINIMAL_ONTOLOGY_NS + "ClassD");
		Resource classA = ResourceFactory.createResource(MINIMAL_ONTOLOGY_NS + "ClassA");
		Resource classB = ResourceFactory.createResource(MINIMAL_ONTOLOGY_NS + "ClassB");
		Resource classC = ResourceFactory.createResource(MINIMAL_ONTOLOGY_NS + "ClassC");
		Resource propA = ResourceFactory.createResource(MINIMAL_ONTOLOGY_NS + "PropertyA");
		Resource propB = ResourceFactory.createResource(MINIMAL_ONTOLOGY_NS + "PropertyB");
		Resource propC = ResourceFactory.createResource(MINIMAL_ONTOLOGY_NS + "PropertyC");
		Resource propD = ResourceFactory.createResource(MINIMAL_ONTOLOGY_NS + "PropertyD");
		Resource propE = ResourceFactory.createResource(MINIMAL_ONTOLOGY_NS + "PropertyE");
		
		try {
			OntModel ontModel = ModelFactory.createOntologyModel(OntModelSpec.OWL_MEM_MICRO_RULE_INF);
			OwlUtils.loadMinimalOntologyForUri(ontModel, rootUri);
			
			// stuff that the minimal model should have
			assertTrue(ontModel.containsResource(classA), String.format("minimal ontology is missing %s", classA));
			assertTrue(ontModel.containsResource(classB), String.format("minimal ontology is missing %s", classB));
			assertTrue(ontModel.containsResource(classD), String.format("minimal ontology is missing %s", classD));
			assertTrue(ontModel.containsResource(propA), String.format("minimal ontology is missing %s", propA));
			assertTrue(ontModel.containsResource(propB), String.format("minimal ontology is missing %s", propB));
			assertTrue(ontModel.containsResource(propC), String.format("minimal ontology is missing %s", propC));
			assertTrue(ontModel.containsResource(propD), String.format("minimal ontology is missing %s", propD));

			// stuff that the minimal model shouldn't have
			assertFalse(ontModel.containsResource(classC), String.format("minimal ontology should not contain %s", classC));
			assertFalse(ontModel.containsResource(propE), String.format("minimal ontology should not contain %s", propE));
			
		} catch(Exception e) {
			log.error("failed to load minimal ontology for %s", e);
			fail(String.format("failed to load minimal ontology for %s:\n%s", rootUri, e.getMessage()));
		}
	}
	
	// This isn't working right now; figure out why...
//	@Test
//	public void testCreateDummyInstance() throws Exception
//	{
//		OntModel model = ModelFactory.createOntologyModel( OntModelSpec.OWL_MEM_MICRO_RULE_INF );
//		OntClass clazz = OwlUtils.getOntClassWithLoad(model, "http://semanticscience.org/sadi/ontology/lipinskiserviceontology.owl#hbdasmilesmolecule");
//		Resource instance = OwlUtils.createDummyInstance(clazz);
//		System.out.println(RdfUtils.logStatements(instance.getModel()));
//		model.addSubModel(instance.getModel());
//		assertTrue(clazz.listInstances().toSet().contains(instance), String.format("dummy is not an instance of %s", clazz));
//	}
}
