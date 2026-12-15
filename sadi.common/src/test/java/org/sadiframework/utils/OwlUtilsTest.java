package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.rdfpath.RDFPath;
import org.sadiframework.utils.OwlUtils;


import org.apache.jena.datatypes.xsd.XSDDatatype;
import org.apache.jena.ontology.OntClass;
import org.apache.jena.ontology.OntModel;
import org.apache.jena.ontology.OntModelSpec;
import org.apache.jena.ontology.OntProperty;
import org.apache.jena.ontology.OntResource;
import org.apache.jena.ontology.Restriction;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.OWL;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.RDFS;

public class OwlUtilsTest
{
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(OwlUtilsTest.class);
	
	static final String NS = "http://sadiframework.org/ontologies/OwlUtilsTest.owl#";
	
	static OntModel model;
	
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		model = OwlUtils.createDefaultReasoningModel();
		model.read( OwlUtilsTest.class.getResourceAsStream("OwlUtilsTest.owl"), NS );
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
		model.close();
	}

	@BeforeEach
	public void setUp() throws Exception
	{
	}

	@AfterEach
	public void tearDown() throws Exception
	{
	}
	
	@Test
	public void testGetOWLModel()
	{
		OntModel owlModel = OwlUtils.getOWLModel();
		assertNotNull(owlModel.getOntClass(OWL.Thing.getURI()), "getOntClass(OWL.Thing) returned null");
	}
	
	@Test
	@SuppressWarnings("deprecation")
	public void testGetLabels()
	{
		OntClass c = model.getOntClass(NS + "RangeClass");
		OntProperty p = model.getOntProperty(NS + "rangedObjectProperty");
		assertEquals(String.format("[%s, %s]", OwlUtils.getLabel(c), OwlUtils.getLabel(p)),
				OwlUtils.getLabels(Arrays.asList(new OntResource[]{c, p}).iterator()));
	}
	
	@Test
	@SuppressWarnings("deprecation")
	public void testGetRestrictionString()
	{
		OntClass c = model.getOntClass(NS + "restrictionOnUndefinedProperty");
		assertEquals(String.format("undefinedProperty min 1"),
				OwlUtils.getRestrictionString(c.asRestriction()));
	}
	
	@Test
	public void testGetDefaultRange()
	{
		OntModel localModel = ModelFactory.createOntologyModel( OntModelSpec.OWL_MEM_MICRO_RULE_INF );
		OntProperty p = localModel.createOntProperty(NS + "p");
		assertEquals(localModel.createClass(RDFS.Resource.getURI()), OwlUtils.getDefaultRange(p),
				"default range of property isn't RDFS.Resource");
		OntProperty dataP = localModel.createDatatypeProperty(NS + "dataP");
		assertEquals(localModel.createClass(RDFS.Literal.getURI()), OwlUtils.getDefaultRange(dataP),
				"default range of datatype property isn't RDFS.Literal");
		OntProperty objectP = localModel.createObjectProperty(NS + "objectP");
		assertEquals(localModel.createClass(OWL.Thing.getURI()), OwlUtils.getDefaultRange(objectP),
				"default range of object property isn't OWL.Thing");
	}

	// see OwlUtilsIT#testListRestrictedPropertiesString for the String-URI
	// (network-dependent) variant of this test...

	@Test
	public void testListRestrictedPropertiesOntClass()
	{
		OntClass c = model.getOntClass(NS + "ClassWithRestriction");
		Set<OntProperty> properties = OwlUtils.listRestrictedProperties(c);
		assertTrue(propertyCollectionContains(properties, NS + "restrictedProperty"),
				"class did not provide expected predicate");
	}
	
	@Test
	public void testGetUsefulRangeOnRangedObjectProperty()
	{
		OntProperty p = model.getOntProperty(NS + "rangedObjectProperty");
		OntClass c = OwlUtils.getUsefulRange(p);
		assertTrue(c.getURI().equals(NS + "RangeClass"),
				"getUsefulRange did not return expected class");
	}
	
	@Test
	public void testGetUsefulRangeOnUnrangedObjectProperty()
	{
		OntProperty p = model.getOntProperty(NS + "unrangedObjectProperty");
		OntClass c = OwlUtils.getUsefulRange(p);
		assertTrue(c.equals(OWL.Thing),
				"getUsefulRange did not return expected class");
	}
	
	@Test
	public void testGetUsefulRangeOnRangedDatatypeProperty()
	{
		OntProperty p = model.getOntProperty(NS + "rangedDatatypeProperty");
		OntClass c = OwlUtils.getUsefulRange(p);
		assertTrue(c.getURI().equals("http://www.w3.org/2001/XMLSchema#string"),
				"getUsefulRange did not return expected class");
	}
	
	@Test
	public void testGetUsefulRangeOnUnrangedDatatypeProperty()
	{
		OntProperty p = model.getOntProperty(NS + "unrangedDatatypeProperty");
		OntClass c = OwlUtils.getUsefulRange(p);
		assertTrue(c.getURI().equals("http://www.w3.org/2000/01/rdf-schema#Literal"),
				"getUsefulRange did not return expected class");
	}
	
	@Test
	public void testGetUsefulRangeOnRDFProperty()
	{
		model.read(RDF.getURI());
		OntProperty p = model.getOntProperty(RDF.value.getURI());
		OntClass c = OwlUtils.getUsefulRange(p);
		assertTrue(c.getURI().equals("http://www.w3.org/2000/01/rdf-schema#Resource"),
				"getUsefulRange did not return expected class");
	}
	
	@Test
	public void testGetValuesFrom()
	{
		OntClass c = model.getOntClass(NS + "ClassWithRestriction");
		Set<String> restrictionValuesFrom = new HashSet<String>();
		for (Restriction r: OwlUtils.listRestrictions(c)) {
			OntResource valuesFrom = OwlUtils.getValuesFrom(r);
			if (valuesFrom.isURIResource())
				restrictionValuesFrom.add(valuesFrom.getURI());
		}
		assertTrue(restrictionValuesFrom.contains(NS + "ValuesFromClass"),
				"getValuesFrom did not return expected class");
	}
	
//	@Test
//	public void testLoadOntologyForURI() throws Exception
//	{
//		OntModel model = OwlUtils.createDefaultReasoningModel();
//		model.getDocumentManager().getFileManager().getLocationMapper().addAltEntry(
//				"http://sadiframework.org/ontologies/OwlUtilsTest.owl", 
//				OwlUtilsTest.class.getResource("OwlUtilsTest.owl").toExternalForm());
//		model.load("");
//	}
	
	@Test
	public void testGetEquivalentProperties()
	{
		OntProperty p = model.getOntProperty( NS + "p" );
		OntProperty equivalentToP = model.getOntProperty( NS + "equivalentToP" );
		OntProperty subP = model.getOntProperty( NS + "subP" );
		OntProperty subEquivalentToP = model.getOntProperty( NS + "subEquivalentToP" );
		Set<OntProperty> equivs;

		{
			equivs = OwlUtils.getEquivalentProperties(p);
			assertTrue(equivs.contains(p), String.format("getEquivalentProperties(p) fails to return %s", p));
			assertTrue(equivs.contains(equivalentToP), String.format("getEquivalentProperties(p) fails to return %s", equivalentToP));
			assertFalse(equivs.contains(subP), String.format("getEquivalentProperties(p) incorrectly returns %s", subP));
			assertFalse(equivs.contains(subEquivalentToP), String.format("getEquivalentProperties(p) incorrectly returns %s", subEquivalentToP));
		}
		{
			equivs = OwlUtils.getEquivalentProperties(p, true);
			assertTrue(equivs.contains(p), String.format("getEquivalentProperties(p, true) fails to return %s", p));
			assertTrue(equivs.contains(equivalentToP), String.format("getEquivalentProperties(p, true) fails to return %s", equivalentToP));
			assertTrue(equivs.contains(subP), String.format("getEquivalentProperties(p, true) fails to return %s", subP));
			assertTrue(equivs.contains(subEquivalentToP), String.format("getEquivalentProperties(p, true) fails to return %s", subEquivalentToP));
		}
		{
			equivs = OwlUtils.getEquivalentProperties(p, false);
			assertTrue(equivs.contains(p), String.format("getEquivalentProperties(p, false) fails to return %s", p));
			assertTrue(equivs.contains(equivalentToP), String.format("getEquivalentProperties(p, false) fails to return %s", equivalentToP));
			assertFalse(equivs.contains(subP), String.format("getEquivalentProperties(p, false) incorrectly returns %s", subP));
			assertFalse(equivs.contains(subEquivalentToP), String.format("getEquivalentProperties(p, false) incorrectly returns %s", subEquivalentToP));
		}
	}
	
	public void testExtractMinimalOntology()
	{
//		OwlUtils.extractMinimalOntology(Model target, Model source, String uri);
	}
	
	@Test
	public void testCreateRestrictions()
	{
		RDFPath path1 = new RDFPath(
			"http://semanticscience.org/resource/SIO_000300",
				XSDDatatype.XSDstring.getURI());
		Resource root1 = model.createResource("root1");
		path1.createLiteralRootedAt(root1, "value1");
		OntClass r1 = OwlUtils.createRestrictions(model, path1, false);
		assertTrue(root1.hasProperty(RDF.type, r1), String.format("%s is not an instance of %s (created by %s)",
				root1, r1, path1));

		RDFPath path2 = new RDFPath(
			"http://semanticscience.org/resource/SIO_000008",
				"http://semanticscience.org/resource/SIO_000116",
			"http://semanticscience.org/resource/SIO_000300",
				XSDDatatype.XSDstring.getURI());
		Resource root2 = model.createResource("root2");
		path2.createLiteralRootedAt(root2, "value2");

		OntClass r2 = OwlUtils.createRestrictions(model, path2);
		assertTrue(root2.hasProperty(RDF.type, r2), String.format("%s is not an instance of %s (created by %s)",
				root2, r2, path2));
	}

	@Test
	public void testGetReasonerSpec() throws Exception
	{
	    assertEquals(org.apache.jena.ontology.OntModelSpec.OWL_MEM_MICRO_RULE_INF,
	            OwlUtils.getReasonerSpec("org.apache.jena.ontology.OntModelSpec.OWL_MEM_MICRO_RULE_INF"),
	            "failed for org.apache.jena.ontology.OntModelSpec.OWL_MEM_MICRO_RULE_INF");
	}
	
	private boolean propertyCollectionContains(Set<OntProperty> properties, String uri)
	{
		for (Property p: properties)
			if (p.getURI().equals(uri))
				return true;
		return false;
	}
}
