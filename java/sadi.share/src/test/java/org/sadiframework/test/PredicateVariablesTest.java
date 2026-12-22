package org.sadiframework.test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DurationFormatUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

import org.sadiframework.share.Config;
import org.sadiframework.share.SHAREQueryClient;
import org.sadiframework.utils.SPARQLStringUtils;

/**
 * Tests for queries that use variables in the predicate
 * positions of triple patterns.
 * 
 * These queries are separate from the demo queries run by
 * QueryClientTest because they are extremely slow.  Also,
 * they will not work when Pellet is being used, because
 * Pellet doesn't allow predicate variables.
 */
public class PredicateVariablesTest 
{
	public final static Logger log = LoggerFactory.getLogger(PredicateVariablesTest.class);

	protected Configuration config = Config.getConfiguration(); 
	
	protected final static String PREDICATE_VARIABLES_CONFIG_KEY = "share.allowPredicateVariables";
	protected boolean allowPredicateVariablesOldValue;
	
	protected StopWatch stopWatch = new StopWatch();
	
	@BeforeEach
	public void setUp()
	{
		allowPredicateVariablesOldValue = config.getBoolean(PREDICATE_VARIABLES_CONFIG_KEY, false);
		config.setProperty(PREDICATE_VARIABLES_CONFIG_KEY, true);
	}

	@AfterEach
	public void tearDown()
	{
		config.setProperty(PREDICATE_VARIABLES_CONFIG_KEY, allowPredicateVariablesOldValue);
	}
	
	protected void testQueryFromFile(String queryFile) 
	{
		testQueryFromFile(queryFile, true);
	}
	
	protected void testQueryFromFile(String queryFile, boolean requireResults)
	{
		try {
			String query = SPARQLStringUtils.readFully(getClass().getResource(queryFile));
			testQuery(query, requireResults);
		} catch(IOException e) {
			fail("error reading query file: \n" + ExceptionUtils.getStackTrace(e));
		}
	}
	
	
	protected void testQuery(String query, boolean requireResults)
	{
		log.info( String.format("executing query\n%s", query) );
		
		stopWatch.start();
		List<Map<String, String>> results = new SHAREQueryClient().synchronousQuery(query);
		stopWatch.stop();
		
		StringBuffer buf = new StringBuffer("query finished in ");
		buf.append( DurationFormatUtils.formatDurationHMS(stopWatch.getTime()) );
		if (results.isEmpty())
			buf.append("\nno results");
		else
			for (Map<String, String> binding: results) {
				buf.append("\n");
				buf.append(binding);
			}
		log.info( buf.toString() );
		
		if(requireResults)
			assertFalse(results.isEmpty(), String.format("query \"%s\" returned no results", query));
	}

	/* 
	 * These tests are disabled because they are currently very 
	 * slow and consume a huge amount of memory. 
	 */

	@Test
	public void testQuery1()
	{
		testQueryFromFile("predicate.variable.query1.sparql");
	}
	@Test
	public void testQuery2()
	{
		testQueryFromFile("predicate.variable.query2.sparql");
	}
	@Test
	public void testQuery3()
	{
		testQueryFromFile("predicate.variable.query3.sparql");
	}
	@Test
	public void testQuery4()
	{
		testQueryFromFile("predicate.variable.query4.sparql");
	}
	@Test
	public void testQuery5()
	{
		testQueryFromFile("predicate.variable.query5.sparql");
	}
	@Test
	public void testQuery6()
	{
		testQueryFromFile("predicate.variable.query6.sparql");
	}
	@Test
	public void testQuery7()
	{
		/* This query is *supposed* to have no results.
		 * The purpose of the test is to check for graceful
		 * failure in the case where a predicate variable 
		 * has only literal or blank-node bindings.
		 */
		testQueryFromFile("predicate.variable.query7.sparql", false);
	}
	
}
