package org.sadiframework.utils.uniprot;

/**
 * A GO annotation, mirroring uniprotjapi's {@code uk.ac.ebi.kraken.interfaces.uniprot.dbx.go.Go}.
 * Derived from a {@code DatabaseType.GO} cross-reference whose {@code GoTerm}
 * property value is of the form {@code "C:nucleus"} (aspect-prefixed term name).
 */
public record GoTerm(String goId, char aspect, String term)
{
	public Value<String> getGoId()
	{
		return new Value<String>(goId);
	}

	public Value<String> getGoTerm()
	{
		return new Value<String>(term);
	}

	public OntologyType getOntologyType()
	{
		return OntologyType.fromAspect(aspect);
	}
}
