package org.sadiframework.client;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.client.Config;
import org.sadiframework.client.Registry;

public class ConfigTest
{
	private static Config config;
	
	@BeforeAll
	public static void setUp() throws Exception
	{
		config = Config.getConfiguration();
	}

	@AfterAll
	public static void tearDown() throws Exception
	{
		config = null;
	}

	@Test
	public void testGetRegistries()
	{
		List<Registry> registries = config.getRegistries();
		assertFalse(registries.isEmpty(), "Client.config contains no registry entries");
	}
}
