package org.sadiframework.registry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.Test;

import org.sadiframework.registry.utils.BitLy;

public class BitLyIT
{
	private static final Logger log = LoggerFactory.getLogger(BitLyIT.class);
	
	@Test
	public void testGetShortURL() throws Exception
	{
		String longURL = "http://elmonline.ca/";
		String shortURL = BitLy.getShortURL(longURL);
		log.info(String.format("%s should redirect to %s", shortURL, longURL));
	}
}
