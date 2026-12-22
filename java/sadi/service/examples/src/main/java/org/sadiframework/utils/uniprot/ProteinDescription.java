package org.sadiframework.utils.uniprot;

import java.util.Collections;
import java.util.List;

public record ProteinDescription(Name recommendedName, List<Name> alternativeNames)
{
	public ProteinDescription
	{
		alternativeNames = alternativeNames == null ? Collections.emptyList() : alternativeNames;
	}

	public boolean hasRecommendedName()
	{
		return recommendedName != null;
	}

	public Name getRecommendedName()
	{
		return recommendedName;
	}

	public boolean hasAlternativeNames()
	{
		return !alternativeNames.isEmpty();
	}

	public List<Name> getAlternativeNames()
	{
		return alternativeNames;
	}
}
