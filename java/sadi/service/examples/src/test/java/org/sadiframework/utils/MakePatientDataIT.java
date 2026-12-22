package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sadiframework.vocab.Patients;
import org.sadiframework.vocab.Regression;
import org.sadiframework.vocab.SIO;

import ca.elmonline.util.CountingMap;

import org.apache.jena.ontology.OntModel;
import org.apache.jena.query.QueryExecution;
import org.apache.jena.query.QueryExecutionFactory;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.riot.system.streammgr.StreamManager;

public class MakePatientDataIT
{
	private static OntModel model;
	
	// no FROM clauses: QueryExecutionFactory.create(query, model) resolves them
	// independently of the passed-in model and silently yields no results if
	// that resolution fails, rather than falling back to model's own content
	private static final String LONG_QUERY =
		"PREFIX patients: <http://sadiframework.org/ontologies/patients.owl#> \n" +
		"PREFIX regress: <http://sadiframework.org/examples/regression.owl#> \n" + 
		"PREFIX sio: <http://semanticscience.org/resource/> \n" + 
		"SELECT ?patient ?bun ?creat \n" +
		"WHERE {\n" +
		"	?patient patients:creatinineLevels ?creats . \n" +
		"	?creats regress:hasRegressionModel ?model . \n" + 
		"	?model regress:slope ?slope\n" + 
		"		FILTER ( ?slope > 0 ) .\n" + 
		"	?creats sio:SIO_000059 ?creatEvent . \n" +
		"	?creatEvent sio:SIO_000008 ?creatMeasurementNode . \n" +
		"	?creatMeasurementNode a patients:Measurement . \n" +
		"	?creatMeasurementNode sio:SIO_000300 ?creat . \n" +
		"	?creatEvent sio:SIO_000008 ?creatOffNode . \n" +
		"	?creatOffNode a patients:Offset . \n" +
		"	?creatOffNode sio:SIO_000300 ?creatOff . \n" + 
		"	OPTIONAL { \n" + 
		"		?creats sio:SIO_000059 ?creatEvent2 . \n" + 
		"		?creatEvent2 sio:SIO_000008 ?creatOffNode2 . \n" + 
		"		?creatOffNode2 a patients:Offset . \n" + 
		"		?creatOffNode2 sio:SIO_000300 ?creatOff2 . \n" + 
		"		FILTER( ?creatOff2 > ?creatOff ) . \n" + 
		"   } . FILTER ( !bound(?creatOff2) ) . \n" + 
		"	?patient patients:BUNLevels ?buns . \n" + 
		"	?buns sio:SIO_000059 ?bunEvent . \n" +
		"	?bunEvent sio:SIO_000008 ?bunMeasurementNode . \n" +
		"	?bunMeasurementNode a patients:Measurement . \n" +
		"	?bunMeasurementNode sio:SIO_000300 ?bun . \n" +
		"	?bunEvent sio:SIO_000008 ?bunOffNode . \n" +
		"	?bunOffNode a patients:Offset . \n" +
		"	?bunOffNode sio:SIO_000300 ?bunOff . \n" + 
		"	OPTIONAL { \n" + 
		"		?buns sio:SIO_000059 ?bunEvent2 . \n" + 
		"		?bunEvent2 sio:SIO_000008 ?bunOffNode2 . \n" + 
		"		?bunOffNode2 a patients:Offset . \n" + 
		"		?bunOffNode2 sio:SIO_000300 ?bunOff2 . \n" + 
		"		FILTER( ?bunOff2 > ?bunOff ) . \n" + 
		"   } . FILTER ( !bound(?bunOff2) ) . \n" + 
		"}";

	@SuppressWarnings("unused")
	private static final String SHORT_QUERY = 
		"PREFIX patients: <http://sadiframework.org/ontologies/patients.owl#> \n" + 
		"PREFIX regress: <http://sadiframework.org/examples/regression.owl#> \n" + 
		"SELECT ?patient ?bun ?creat \n" +
		"WHERE {\n" +
		"	?patient a patients:LikelyRejector . \n" +
		"	?patient patients:creatinineLevels ?creats . \n" + 
		"	?creats regress:yForLargestX ?creat . \n" + 
		"	?patient patients:BUNLevels ?buns . \n" + 
		"	?buns regress:yForLargestX ?bun . \n" + 
		"}";
	
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		/* sadiframework.org blocks automated clients, so redirect to the local
		 * checkout of the site under ../sadiframework.org (a sibling of every
		 * module directory, including this one), and patients.owl's own
		 * import of regression.owl to this module's webapp copy */
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/ontologies/patients.rdf",
				"file:../../../../sadiframework.org/ontologies/patients.rdf");
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/ontologies/patients.owl",
				"file:../../../../sadiframework.org/ontologies/patients.owl");
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/examples/regression.owl",
				"file:src/main/webapp/regression.owl");
		model = OwlUtils.createDefaultReasoningModel();
		model.read("http://sadiframework.org/ontologies/patients.rdf");
		model.read("http://sadiframework.org/ontologies/patients.owl");
		
		// add slopes...
		for (RDFNode o: model.listObjectsOfProperty(Patients.creatinineLevels).toList()) {
			Resource collection = o.asResource();
			Resource regressionModel = model.createResource(Regression.LinearRegressionModel);
			regressionModel.addLiteral(Regression.slope, 1.0);
			collection.addProperty(Regression.hasRegressionModel, regressionModel);
		}
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
		model.close();
		model = null;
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
	public void testQuery()
	{
		QueryExecution qe = QueryExecutionFactory.create(LONG_QUERY, model);
		ResultSet resultSet = qe.execSelect();
		assertTrue(resultSet.hasNext(), "no results");
		CountingMap<RDFNode> seen = new CountingMap<RDFNode>();
		while (resultSet.hasNext()) {
			QuerySolution binding = resultSet.nextSolution();
			Resource patient = (Resource)binding.get("patient");
			assertFalse(seen.seen(patient), String.format("more than one binding for patient %s", patient));
			assertEquals(latest(patient.getPropertyResourceValue(Patients.creatinineLevels)), binding.get("creat"),
					String.format("sub-maximal value bound to ?creat for patient %s", patient));
			assertEquals(latest(patient.getPropertyResourceValue(Patients.bunLevels)), binding.get("bun"),
					String.format("sub-maximal value bound to ?bun for patient %s", patient));
		}
	}
	private RDFNode latest(Resource collection)
	{
		Resource latest = collection.getPropertyResourceValue(SIO.has_member);
		for (Iterator<Resource> events = RdfUtils.getPropertyValues(collection, SIO.has_member, null); events.hasNext(); ) {
			Resource event = events.next();
			if (getOffset(event) > getOffset(latest))
				latest = event;
		}
		return RdfUtils.getPropertyValue(latest, SIO.has_attribute, Patients.Measurement).getRequiredProperty(SIO.has_value).getObject();
	}
	private int getOffset(Resource event)
	{
		return RdfUtils.getPropertyValue(event, SIO.has_attribute, Patients.Offset).getRequiredProperty(SIO.has_value).getInt();
	}
}
