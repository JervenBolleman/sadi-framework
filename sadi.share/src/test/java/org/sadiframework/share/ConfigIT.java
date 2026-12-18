package org.sadiframework.share;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class ConfigIT
{
	@Test
	public void testRegistryConfiguration()
	{
		org.sadiframework.client.Config config = org.sadiframework.client.Config.getConfiguration();
		assertNotNull(config.getRegistry("sadi"), "missing main SADI registry");
		assertNotNull(config.getRegistry("sparql"), "missing SPARQL endpoint registry");
		assertNull(config.getRegistry("biomoby"), "BioMoby registry shouldn't be visible here");
	}
}
