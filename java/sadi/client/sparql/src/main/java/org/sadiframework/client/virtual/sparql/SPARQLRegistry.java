package org.sadiframework.client.virtual.sparql;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import org.apache.jena.graph.Triple;

import org.sadiframework.SADIException;
import org.sadiframework.client.Registry;
import org.sadiframework.client.Service;

/**
 * A registry that holds SPARQL endpoints.
 */

public interface SPARQLRegistry extends Registry
{
	public Collection<SPARQLEndpoint> getAllSPARQLEndpoints() throws SADIException;
	public SPARQLEndpoint getSPARQLEndpoint(String uri) throws SADIException;

	public Collection<SPARQLEndpoint> findSPARQLEndpointsByTriplePattern(Triple triplePattern) throws SADIException;

	public boolean subjectMatchesRegEx(String endpointURI, String uri) throws SADIException;
	public boolean objectMatchesRegEx(String endpointURI, String uri) throws SADIException;

	/**
	 * Implemented here (rather than by each implementing class) in terms of
	 * {@link #getAllServices()}: SPARQL/DARQ-backed registries don't query a
	 * paged/sorted subset of services directly, they just fetch everything
	 * and slice it in memory.
	 */
	@Override
	default Collection<Service> getAllServices(int limit, int offset) throws SADIException
	{
		return getAllServices(limit, offset, SortKey.getDefaultSortKey());
	}

	/**
	 * @see #getAllServices(int, int)
	 */
	@Override
	default Collection<Service> getAllServices(int limit, int offset, SortKey sort) throws SADIException
	{
		List<Service> all = new ArrayList<Service>(getAllServices());
		all.sort(buildComparator(sort));
		int from = Math.min(offset, all.size());
		int to = Math.min(offset + limit, all.size());
		return new ArrayList<Service>(all.subList(from, to));
	}

	private static Comparator<Service> buildComparator(SortKey sort)
	{
		Comparator<String> nullsFirst = Comparator.nullsFirst(Comparator.naturalOrder());
		switch (sort) {
		case NAME:
			return Comparator.comparing(Service::getName, nullsFirst);
		case NAME_REVERSE:
			return Comparator.comparing(Service::getName, nullsFirst).reversed();
		case URI:
			return Comparator.comparing(Service::getURI, nullsFirst);
		case URI_REVERSE:
			return Comparator.comparing(Service::getURI, nullsFirst).reversed();
		case INPUT_CLASS:
			return Comparator.comparing(Service::getInputClassURI, nullsFirst);
		case INPUT_CLASS_REVERSE:
			return Comparator.comparing(Service::getInputClassURI, nullsFirst).reversed();
		case OUTPUT_CLASS:
			return Comparator.comparing(Service::getOutputClassURI, nullsFirst);
		case OUTPUT_CLASS_REVERSE:
			return Comparator.comparing(Service::getOutputClassURI, nullsFirst).reversed();
		default:
			return Comparator.comparing(Service::getName, nullsFirst);
		}
	}
}
