package org.sadiframework.utils;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

import org.sadiframework.utils.RegExUtils.URIRegExBuilder;

public class RegExUtilsTest {

	@Test
	public void testEscapeForRegEx() 
	{
		final String input = "abcd\\.*efgh^$[]-+ijkl|()mnop";
		final String expectedOutput = "abcd\\\\\\.\\*efgh\\^\\$\\[\\]\\-\\+ijkl\\|\\(\\)mnop";

		try {
			String actualOutput = RegExUtils.escapeRegEx(input); 
			assertTrue(actualOutput.equals(expectedOutput));
		} catch (Exception e) {
			fail("Failed to escape metacharacters in regular expression: " + e);
		}
	}
	
	@Test
	public void testCollapsingURIRegexes() {
		
		/*
		 * smallRegExBuilder should recognize that all three prefixes don't
		 * fit under the length limit, identify that "http://kegg.bio2rdf.org/kegg:"
		 * is the longest common prefix, and then replace "http://kegg.bio2rdf.org/kegg:a:"
		 * and "http://kegg.bio2rdf.org/kegg:b:" with "http://kegg.bio2rdf.org/kegg:".
		 */
		
		Set<String> testURIs = new HashSet<String>();
		
		testURIs.add("http://kegg.bio2rdf.org/fake:a:gene1");
		testURIs.add("http://kegg.bio2rdf.org/fake:b:gene2");
		testURIs.add("http://uniprot.org/core:protein1");

		URIRegExBuilder largeRegExBuilder = new URIRegExBuilder(2048);
		for(String uri : testURIs) {
			largeRegExBuilder.addPrefixOfURIToRegEx(uri);
		}
		
		int totalLength = largeRegExBuilder.getRegEx().length();
		
		// set the max regex length to one character less than is needed for all three prefixes
		URIRegExBuilder smallRegExBuilder = new URIRegExBuilder(totalLength - 1);
		
		for(String uri : testURIs) {
			smallRegExBuilder.addPrefixOfURIToRegEx(uri);
		}
		
		assertFalse(smallRegExBuilder.getRegEx().contains("^http://kegg\\.bio2rdf\\.org/fake:a:"));
		assertFalse(smallRegExBuilder.getRegEx().contains("^http://kegg\\.bio2rdf\\.org/fake:b:"));
		assertTrue(smallRegExBuilder.getRegEx().contains("^http://kegg\\.bio2rdf\\.org/fake:"));
		assertTrue(smallRegExBuilder.getRegEx().contains("^http://uniprot\\.org/core:"));
	}
}
