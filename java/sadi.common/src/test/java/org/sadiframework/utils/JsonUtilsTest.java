package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.JsonUtils;

public class JsonUtilsTest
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
	public void testReadWrite()
	{
		Map<String, String> before = new HashMap<String, String>();
		before.put("foo", "FOO");
		before.put("bar", "BAR");
		String s = JsonUtils.write(before);
		assertFalse(s.isEmpty(), "JSON string is empty");
		Map<?, ?> after = (Map<?, ?>)JsonUtils.read(s);
		assertEquals(before, after, "decoded object not equal to encoded object");
	}
}
