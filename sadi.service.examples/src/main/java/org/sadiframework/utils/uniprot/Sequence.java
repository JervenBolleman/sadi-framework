package org.sadiframework.utils.uniprot;

/**
 * Mirrors uniprotjapi's {@code uk.ac.ebi.kraken.interfaces.common.Sequence};
 * unlike most other fields in this package {@code getValue()} returns a
 * plain String, matching the old API exactly.
 */
public record Sequence(String value)
{
	public String getValue()
	{
		return value;
	}
}
