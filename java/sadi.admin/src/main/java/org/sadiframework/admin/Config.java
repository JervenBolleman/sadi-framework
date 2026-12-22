package org.sadiframework.admin;

import net.sf.ehcache.CacheManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * sadi.admin configuration class.  The defaults can be overridden in
 * sadi.properties. 
 * (see {@link org.sadiframework.common.Config} for details)
 * 
 * @author Ben Vandervalk
 */
public class Config extends org.sadiframework.Config
{
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(Config.class);
	
	protected static final String DEFAULT_PROPERTIES_FILENAME = "sadi.admin.properties";
	protected static final String LOCAL_PROPERTIES_FILENAME = "sadi.properties";

	private static final Config theInstance = new Config(DEFAULT_PROPERTIES_FILENAME, LOCAL_PROPERTIES_FILENAME);
	private static CacheManager theCacheManager;
	
	public static Config getConfiguration()
	{
		return theInstance;
	}

	private Config(String defaultPropertiesFile, String localPropertiesFile)
	{
		super(defaultPropertiesFile, localPropertiesFile);
		
		/* by default, the CacheManager will search for ehcache.xml in the CLASSPATH 
		 * for its the configuration file */
		theCacheManager = new CacheManager();
	}

	public static CacheManager getCacheManager() 
	{
		return theCacheManager;
	}	
}