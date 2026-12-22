package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.LabelUtils;
import org.sadiframework.utils.OnymizeUtils;
import org.sadiframework.utils.OwlUtils;

import org.apache.jena.ontology.OntClass;
import org.apache.jena.ontology.OntModel;
import org.apache.jena.ontology.OntModelSpec;
import org.apache.jena.ontology.Restriction;
import org.apache.jena.rdf.model.ModelFactory;

public class OnymizeUtilsTest
{
//	private static final Logger log = Logger.getLogger(OnymizeUtilsTest.class);
	
	static final String NS = "http://sadiframework.org/ontologies/OnymizeUtilsTest.owl#";
	
	static OntModel model;
	
	
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		model = ModelFactory.createOntologyModel( OntModelSpec.OWL_MEM_MICRO_RULE_INF );
		model.read( OwlUtilsTest.class.getResourceAsStream("OnymizeUtilsTest.owl"), NS );
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
		model.close();
	}
	
	@Test
	public void testGetClassByLabel()
	{
		OntClass classWithRestriction = model.getOntClass(NS + "ClassWithRestriction");
		Restriction r = OwlUtils.listRestrictions(classWithRestriction).iterator().next();
		String label = LabelUtils.getLabel(r);
		OntClass r2 = OnymizeUtils.getClassByLabel(model, label);
		assertEquals(r, r2);
	}
}
