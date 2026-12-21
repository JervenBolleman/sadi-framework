package org.sadiframework.utils.uniprot;

import java.util.Collections;
import java.util.Map;

/**
 * A single entry from the UniProt REST API's {@code uniProtKBCrossReferences}
 * array. Unlike uniprotjapi, which modelled each database type as its own
 * typed subclass with its own accession-number accessor, the REST JSON
 * represents every cross-reference the same way, so a single generic
 * {@link #getId()} accessor replaces all of the old per-type accessors.
 */
public record DatabaseCrossReference(DatabaseType database, String id, Map<String, String> properties)
{
	public DatabaseCrossReference
	{
		properties = properties == null ? Collections.emptyMap() : properties;
	}

	public DatabaseType getDatabase()
	{
		return database;
	}

	public Value<String> getId()
	{
		return new Value<String>(id);
	}

	public String getProperty(String key)
	{
		return properties.get(key);
	}

	@Override
	public String toString()
	{
		String description = properties.get("ProteinName");
		if (description == null)
			description = properties.get("GeneName");
		return description == null ? id : String.format("%s %s", id, description);
	}
}
