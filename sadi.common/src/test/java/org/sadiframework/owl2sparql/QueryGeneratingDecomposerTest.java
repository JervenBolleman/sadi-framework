package org.sadiframework.owl2sparql;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.OwlUtils;
import org.sadiframework.utils.RdfUtils;


import org.apache.jena.ontology.OntClass;
import org.apache.jena.ontology.OntModel;
import org.apache.jena.query.QueryExecution;
import org.apache.jena.query.QueryExecutionFactory;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.RDF;

public class QueryGeneratingDecomposerTest
{
	private static final Logger log = LoggerFactory.getLogger(QueryGeneratingDecomposerTest.class);
	private static final String NS = "http://sadiframework.org/ontologies/dummy#";
	private static Model model;
	private static OntModel ontModel;
	
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		model = ModelFactory.createDefaultModel();
		model.read(QueryGeneratingDecomposerTest.class.getResourceAsStream("QueryGeneratingDecomposerTest.rdf"), NS);
		ontModel = OwlUtils.createDefaultReasoningModel();
		ontModel.read(QueryGeneratingDecomposerTest.class.getResourceAsStream("QueryGeneratingDecomposerTest.owl"), NS);
		ontModel.addSubModel(model);
		ontModel.rebind(); // might not be necessary...
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
		model.close();
		model = null;
		ontModel.close();
		ontModel = null;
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
	public void testGetQuery()
	{
		test("SuperClass", new String[] {
				"SuperClassInstance", 
				"SuperClassInstanceSuperPropertyRangeSuperClass",
				"SuperClassInstanceSubPropertyRangeSuperClass", 
				"SuperClassInstanceSubPropertyRangeSubClass",
				"SubClassInstance",
				"superPropertyRangeSuperClass",
				"superPropertyRangeSubClass",
				"subPropertyRangeSubClass"});
		test("SubClass", new String[] {
				"SubClassInstance"});
		test("UnionOfRestrictions", new String[] {
				"withP", "withQ", "withPQ"});
		test("IntersectionOfRestrictions", new String[] {
				"withPQ"});
	}
	
	private static void test(String className, String[] instanceNames)
	{
		OntClass c = ontModel.getOntClass(NS + className);
		String query = OwlUtils.getConstructQuery(c);
		if (log.isDebugEnabled()) {
			log.debug(String.format("generated query for %s\n%s", c, query));
		}
		QueryExecution qe = QueryExecutionFactory.create(query, model);
		Model results = qe.execConstruct();
		if (log.isDebugEnabled()) {
			log.debug(String.format("results of construct for %s\n%s", c, RdfUtils.logModel(results)));
		}
		List<Resource> instances = new ArrayList<Resource>(instanceNames.length);
		for (String resourceName: instanceNames) {
			instances.add(model.getResource(NS + resourceName));
		}
		for (Resource r: instances) {
			assertTrue(r.inModel(results).hasProperty(RDF.type, c),
					String.format("missing instance %s of class %s", r, c));
		}
		for (Iterator<Resource> i = results.listSubjectsWithProperty(RDF.type, c); i.hasNext(); ) {
			Resource r = i.next();
			if (!r.inModel(ontModel).hasProperty(RDF.type, c))
				fail(String.format("superfluous instance %s of class %s", r, c));
		}
	}
}
