package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.apache.jena.rdf.model.ResourceFactory;

public class UniProtUtilsTest
{
	@Test
	public void testGetUniprotId()
	{
		String message = "incorrect UniProt ID from URI";
		assertEquals("P12345", UniProtUtils.getUniProtId(ResourceFactory.createResource("http://purl.uniprot.org/uniprot/P12345")), message);
		assertEquals("P12345", UniProtUtils.getUniProtId(ResourceFactory.createResource("http://www.uniprot.org/uniprot/P12345")), message);
		assertEquals("P12345", UniProtUtils.getUniProtId(ResourceFactory.createResource("http://www.uniprot.org/uniprot/P12345.rdf")), message);
		assertEquals("P12345", UniProtUtils.getUniProtId(ResourceFactory.createResource("http://lsrn.org/UniProt:P12345")), message);
		assertEquals("P12345", UniProtUtils.getUniProtId(ResourceFactory.createResource("http://lsrn.org/unknown_namespace:P12345")), message);
		assertEquals("P12345", UniProtUtils.getUniProtId(ResourceFactory.createResource("http://example.com/foo.rdf#P12345")), message);
	}
}
