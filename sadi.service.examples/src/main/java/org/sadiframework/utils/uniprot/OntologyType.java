package org.sadiframework.utils.uniprot;

/**
 * GO aspect, mirroring uniprotjapi's {@code uk.ac.ebi.kraken.interfaces.uniprot.dbx.go.OntologyType}.
 * The UniProt REST API encodes this as a single-letter prefix ("C:", "P:" or "F:")
 * on the {@code GoTerm} property value of a GO cross-reference.
 */
public enum OntologyType
{
	P, C, F;

	public static OntologyType fromAspect(char aspect)
	{
		return switch (Character.toUpperCase(aspect)) {
			case 'P' -> P;
			case 'C' -> C;
			case 'F' -> F;
			default -> null;
		};
	}
}
