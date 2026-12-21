package org.sadiframework.utils.uniprot;

public record Organism(String scientificName)
{
	public Value<String> getScientificName()
	{
		return new Value<String>(scientificName);
	}
}
