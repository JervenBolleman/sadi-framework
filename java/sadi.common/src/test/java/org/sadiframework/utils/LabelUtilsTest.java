package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.LabelUtils;

import org.apache.jena.rdf.model.ResourceFactory;

public class LabelUtilsTest
{
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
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
	public void testGetLabelsResource()
	{
		assertFalse(LabelUtils.getLabels(ResourceFactory.createResource()).hasNext());
	}

	@Test
	public void testGetLabelsResourceString()
	{
//		fail("Not yet implemented");
	}

	@Test
	public void testGetLabelResource()
	{
		assertEquals("label text", LabelUtils.getLabel(ResourceFactory.createResource("urn:label:label%20text")));
	}

	@Test
	public void testGetLabelResourceString()
	{
//		fail("Not yet implemented");
	}

	@Test
	public void testGetDefaultLabel() throws Exception
	{
		assertEquals("label text", LabelUtils.getDefaultLabel(ResourceFactory.createResource("urn:label:label%20text")));
	}

	@Test
	public void testGetDescriptionResource()
	{
//		fail("Not yet implemented");
	}

	@Test
	public void testGetDescriptionResourceString()
	{
//		fail("Not yet implemented");
	}

	@Test
	public void testToStringRDFNode()
	{
//		fail("Not yet implemented");
	}

	@Test
	public void testGetRestrictionString()
	{
//		fail("Not yet implemented");
	}

	@Test
	public void testGetClassString()
	{
//		fail("Not yet implemented");
	}
}
