package org.sadiframework.utils.uniprot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A UniProtKB entry, parsed from the UniProt REST API's JSON representation.
 * This mirrors the subset of uniprotjapi's {@code UniProtEntry} interface
 * used by the sadi.service.examples services, so that most call sites only
 * need an import change.
 */
public record UniProtEntry(
		String primaryAccession,
		List<String> secondaryAccessions,
		ProteinDescription proteinDescription,
		List<Gene> genes,
		Organism organism,
		List<String> ncbiTaxonomyIds,
		Sequence sequence,
		List<DatabaseCrossReference> databaseCrossReferences,
		List<GoTerm> goTerms,
		List<Citation> citations)
{
	public UniProtEntry
	{
		secondaryAccessions = secondaryAccessions == null ? Collections.emptyList() : secondaryAccessions;
		genes = genes == null ? Collections.emptyList() : genes;
		ncbiTaxonomyIds = ncbiTaxonomyIds == null ? Collections.emptyList() : ncbiTaxonomyIds;
		databaseCrossReferences = databaseCrossReferences == null ? Collections.emptyList() : databaseCrossReferences;
		goTerms = goTerms == null ? Collections.emptyList() : goTerms;
		citations = citations == null ? Collections.emptyList() : citations;
	}

	public Value<String> getPrimaryUniProtAccession()
	{
		return new Value<String>(primaryAccession);
	}

	public List<Value<String>> getSecondaryUniProtAccessions()
	{
		List<Value<String>> result = new ArrayList<Value<String>>(secondaryAccessions.size());
		for (String accession: secondaryAccessions)
			result.add(new Value<String>(accession));
		return result;
	}

	public ProteinDescription getProteinDescription()
	{
		return proteinDescription;
	}

	public List<Gene> getGenes()
	{
		return genes;
	}

	public Organism getOrganism()
	{
		return organism;
	}

	public List<Value<String>> getNcbiTaxonomyIds()
	{
		List<Value<String>> result = new ArrayList<Value<String>>(ncbiTaxonomyIds.size());
		for (String taxonId: ncbiTaxonomyIds)
			result.add(new Value<String>(taxonId));
		return result;
	}

	public Sequence getSequence()
	{
		return sequence;
	}

	public List<DatabaseCrossReference> getDatabaseCrossReferences()
	{
		return databaseCrossReferences;
	}

	public List<DatabaseCrossReference> getDatabaseCrossReferences(DatabaseType type)
	{
		List<DatabaseCrossReference> result = new ArrayList<DatabaseCrossReference>();
		for (DatabaseCrossReference xref: databaseCrossReferences)
			if (xref.getDatabase() == type)
				result.add(xref);
		return result;
	}

	public List<GoTerm> getGoTerms()
	{
		return goTerms;
	}

	public List<Citation> getCitationsNew()
	{
		return citations;
	}
}
