package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Arrays;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.Test;

import org.sadiframework.utils.uniprot.UniProtEntry;

public class UniProtUtilsIT
{
	private static final Logger log = LoggerFactory.getLogger(UniProtUtilsIT.class);

	@Test
	public void testGetUniProtEntries()
	{
		log.info("querying UniProt REST API for P12345");
		Map<String, UniProtEntry> entries = UniProtUtils.getUniProtEntries(Arrays.asList("P12345"));
		UniProtEntry entry = entries.get("P12345");
		assertNotNull(entry, "no entry returned for P12345");
		assertEquals("P12345", entry.getPrimaryUniProtAccession().getValue(), "incorrect primary accession");
		log.info(String.format("found entry %s", entry.getPrimaryUniProtAccession().getValue()));
	}
}
