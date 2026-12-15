package org.sadiframework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.commons.configuration2.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sadiframework.Config;

public class ConfigTest
{
	private static Logger log = LoggerFactory.getLogger(ConfigTest.class);
	
	@BeforeEach
	public void setUp() throws Exception
	{
	}

	@AfterEach
	public void tearDown() throws Exception
	{
	}

	@Test
	public void testGetConfiguration()
	{
		Configuration config = Config.getConfiguration();
		assertTrue(config.containsKey("sadi.defaultReasoner"), "Config missing global key");
		assertTrue(config.containsKey("sadi.localKey"), "Config missing local key");
		assertEquals(config.getString("sadi.defaultReasoner"), config.getString("sadi.localKey"),
				"Config did not expand property variable");
		assertEquals(System.getenv("HOME"), config.getString("sadi.home"),
				"Config did not expand environment variable");
	}
	
	@Test
	public void testGetDefaultReasoner()
	{
		log.info(String.format("default reasoner spec is %s", Config.getConfiguration().getString("sadi.defaultReasoner")));
	}
}