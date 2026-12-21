package org.sadiframework.utils.uniprot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A single {@code references[].citation} entry from the UniProt REST API,
 * flattened from the old uniprotjapi {@code Citation}/{@code JournalArticle}/
 * {@code CitationXrefs} class hierarchy since the REST JSON has no such
 * subtyping: every citation carries a plain {@code citationType} string,
 * and the PubMed id (if any) is just one entry in its
 * {@code citationCrossReferences} array.
 */
public record Citation(String citationType, String title, List<String> authors, List<String> authoringGroup, String pubmedId)
{
	public Citation
	{
		authors = authors == null ? Collections.emptyList() : authors;
		authoringGroup = authoringGroup == null ? Collections.emptyList() : authoringGroup;
	}

	public boolean isJournalArticle()
	{
		return "journal article".equalsIgnoreCase(citationType);
	}

	public String getTitle()
	{
		return title;
	}

	public List<Value<String>> getAuthors()
	{
		List<Value<String>> result = new ArrayList<Value<String>>(authors.size());
		for (String author: authors)
			result.add(new Value<String>(author));
		return result;
	}

	public List<Value<String>> getAuthoringGroup()
	{
		List<Value<String>> result = new ArrayList<Value<String>>(authoringGroup.size());
		for (String group: authoringGroup)
			result.add(new Value<String>(group));
		return result;
	}

	public Value<String> getPubmedId()
	{
		return pubmedId == null ? null : new Value<String>(pubmedId);
	}
}
