package org.sadiframework.utils.blast;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.blast.TaxonIterator;

public class TaxonIteratorTest
{
	private TaxonIterator taxons;
	
	@BeforeEach
	public void before()
	{
		taxons = new TaxonIterator();
	}
	
	@Test
	public void testKeys()
	{
		while (taxons.hasNext()) {
			String taxon = (String)taxons.next();
			assertFalse(taxon.startsWith(TaxonIterator.PREFIX), String.format("key %s still has prefix", taxon));
			assertFalse(taxon.contains("+"), String.format("key %s has untranslated +", taxon));
		}
	}
}
