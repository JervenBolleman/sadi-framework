package org.sadiframework.client.virtual.sparql;

public class Config extends org.sadiframework.client.Config
{
	public static final String DEFAULT_PROPERTIES_FILENAME = "sadi.client.sparql.properties";
	
	private Config(String defaultPropertiesFile, String localPropertiesFile)
	{
		super(defaultPropertiesFile, localPropertiesFile);
	}
}
