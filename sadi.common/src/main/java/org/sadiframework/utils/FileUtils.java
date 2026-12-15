package org.sadiframework.utils;

import java.io.IOException;
import java.io.InputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FileUtils 
{
	private static final Logger log = LoggerFactory.getLogger(FileUtils.class);
	
	public static void simpleClose(InputStream in) 
	{
		try {
			in.close();
		} catch (IOException e) {
			log.warn("error occurred closing InputStream:", e);
		}
	}
}
