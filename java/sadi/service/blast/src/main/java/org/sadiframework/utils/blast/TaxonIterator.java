package org.sadiframework.utils.blast;

import java.util.Iterator;

import org.apache.commons.collections4.Transformer;
import org.apache.commons.collections4.iterators.EmptyIterator;
import org.apache.commons.collections4.iterators.TransformIterator;
import org.apache.commons.configuration2.builder.fluent.Configurations;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaxonIterator extends TransformIterator
{
	private static final Logger log = LoggerFactory.getLogger(TaxonIterator.class);
	
	private static final Transformer transformer = new TaxonTransformer();
	
	static final String PREFIX = "blast.taxon";
	
	private static Iterator<?> getKeys()
	{
		try {
			return new Configurations().properties("blast.properties").subset(PREFIX).getKeys();
		} catch (ConfigurationException e) {
			log.error("error reading blast.properties", e);
			return EmptyIterator.INSTANCE;
		}
	}
	
	public TaxonIterator()
	{
		super(getKeys(), transformer);
	}
	
	public static class TaxonTransformer implements Transformer
	{
		public Object transform(Object input)
		{
			log.debug(String.valueOf(input));
			String s = (String)input;
			return s.replace("+", " ");
		}
	}
}
