package org.sadiframework.utils.uniprot;

public record Gene(String geneName)
{
	public Value<String> getGeneName()
	{
		return new Value<String>(geneName);
	}
}
