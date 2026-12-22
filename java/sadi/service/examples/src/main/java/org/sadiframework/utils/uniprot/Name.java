package org.sadiframework.utils.uniprot;

/**
 * Mirrors uniprotjapi's {@code uk.ac.ebi.kraken.interfaces.uniprot.description.Name},
 * flattened to plain strings since the REST JSON's {@code fullName}/{@code shortNames}
 * are always single values (or absent) rather than multi-field lists.
 */
public record Name(String fullName, String shortName)
{
	public String getFullName()
	{
		return fullName;
	}

	public String getShortName()
	{
		return shortName;
	}
}
