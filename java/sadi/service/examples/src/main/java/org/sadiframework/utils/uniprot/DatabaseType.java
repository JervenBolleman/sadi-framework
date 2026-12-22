package org.sadiframework.utils.uniprot;

/**
 * The subset of UniProt cross-reference database types used by the
 * sadi.service.examples services. The constant names mirror the old
 * uniprotjapi {@code DatabaseType} enum; {@link #restDatabaseName} is the
 * exact "database" field value used by the UniProt REST API's JSON
 * representation of {@code uniProtKBCrossReferences}.
 */
public enum DatabaseType
{
	ENSEMBL("Ensembl"),
	FLYBASE("FlyBase"),
	GENEID("GeneID"),
	HGNC("HGNC"),
	KEGG("KEGG"),
	MGI("MGI"),
	RGD("RGD"),
	SGD("SGD"),
	ZFIN("ZFIN"),
	PDB("PDB"),
	PROSITE("PROSITE"),
	MIM("MIM"),
	GO("GO");

	private final String restDatabaseName;

	private DatabaseType(String restDatabaseName)
	{
		this.restDatabaseName = restDatabaseName;
	}

	public String getRestDatabaseName()
	{
		return restDatabaseName;
	}

	public static DatabaseType fromRestDatabaseName(String name)
	{
		for (DatabaseType type: values()) {
			if (type.restDatabaseName.equalsIgnoreCase(name))
				return type;
		}
		return null;
	}
}
