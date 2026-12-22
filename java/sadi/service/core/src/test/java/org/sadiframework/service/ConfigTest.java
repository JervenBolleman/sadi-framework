package org.sadiframework.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.commons.configuration2.Configuration;
import org.junit.jupiter.api.Test;
import org.sadiframework.service.Config;

public class ConfigTest
{
	@Test
	public void testGetServiceConfiguration() throws Exception
	{
		Configuration serviceConfig = Config.getConfiguration().getServiceConfiguration("org.sadiframework.service.example.SimpleServiceServlet");
		assertTrue(serviceConfig.containsKey("rdf"));
	}
}
