package org.sadiframework.utils;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.Test;

public class UniProtIdMapperClientIT {

	private static final Logger log = LoggerFactory.getLogger(UniProtIdMapperClient.class);

	@Test
	public void testInvokeUniprotIdMapper() throws IOException
	{
		URL url = UniProtIdMapperClientIT.class.getResource("/random.sgd.ids");
		List<String> sgdIds = FileUtils.readLines(new File(url.getPath()));
		Map<String, String> mappings = UniProtIdMapperClient.invoke("SGD", "UniProtKB", sgdIds);
		log.info(String.format("UniProt ID service returned %d mappings for %d input IDs: %s", mappings.size(), sgdIds.size(), mappings));
	}

}