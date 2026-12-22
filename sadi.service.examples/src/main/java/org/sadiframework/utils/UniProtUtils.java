package org.sadiframework.utils;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.sadiframework.utils.http.HttpClient;
import org.sadiframework.utils.uniprot.Citation;
import org.sadiframework.utils.uniprot.DatabaseCrossReference;
import org.sadiframework.utils.uniprot.DatabaseType;
import org.sadiframework.utils.uniprot.Gene;
import org.sadiframework.utils.uniprot.Name;
import org.sadiframework.utils.uniprot.Organism;
import org.sadiframework.utils.uniprot.ProteinDescription;
import org.sadiframework.utils.uniprot.Sequence;
import org.sadiframework.utils.uniprot.UniProtEntry;
import org.sadiframework.utils.uniprot.Value;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ca.elmonline.util.BatchIterator;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Resource;

/**
 * Utility methods for retrieving UniProt records, via the UniProt REST API
 * (<a href="https://www.uniprot.org/help/api">https://www.uniprot.org/help/api</a>).
 * This used to call the (now unobtainable) uniprotjapi library instead.
 */
public class UniProtUtils
{
	private static final Logger log = LoggerFactory.getLogger(UniProtUtils.class);
	private static final Cache cache = getCache();
	private static final HttpClient httpClient = new HttpClient();
	private static final ObjectMapper mapper = new ObjectMapper();

	private static final String UNIPROTKB_ACCESSIONS_URL = "https://rest.uniprot.org/uniprotkb/accessions";
	private static final String UNIPROTKB_SEARCH_URL = "https://rest.uniprot.org/uniprotkb/search";
	private static final int SEARCH_PAGE_SIZE = 500;
	private static final int MAX_SEARCH_PAGES = 50;
	private static final Pattern LINK_NEXT_PATTERN = Pattern.compile("<([^>]+)>;\\s*rel=\"next\"");

	/**
	 * The canonical namespace for UniProt entries. We identify UniProt
	 * proteins directly by their purl.uniprot.org IRI rather than via an
	 * LSRN record/identifier indirection.
	 */
	public static final String UNIPROT_URI_PREFIX = "http://purl.uniprot.org/uniprot/";

	/**
	 * The maximum number of accessions per request to the UniProt REST API's
	 * batch retrieval endpoint.
	 */
	public static int MAX_IDS_PER_REQUEST = 100;

	/**
	 * Returns the canonical purl.uniprot.org URI for the given UniProt
	 * accession (e.g. "P12345" -> "http://purl.uniprot.org/uniprot/P12345").
	 * @param id the UniProt accession
	 * @return the canonical URI
	 */
	public static String getUniProtUri(String id)
	{
		return UNIPROT_URI_PREFIX + id;
	}

	/**
	 * Returns (creating it if necessary) the resource identifying the
	 * UniProt entry with the given accession.
	 * @param model the model
	 * @param id the UniProt accession
	 * @return the resource
	 */
	public static Resource getUniProtResource(Model model, String id)
	{
		return model.createResource(getUniProtUri(id));
	}

	/**
	 * Mappings between UniProt crossreferences and LSRN record types.
	 * This list of mappings is not exhaustive; more database types may be
	 * added as necessary.
	 */
	private static final Map<DatabaseType, String> databaseTypeToLSRNNamespace;
	private static final Map<String, DatabaseType> lsrnNamespaceToDatabaseType;
	static {
		Map<DatabaseType, String> map = new EnumMap<DatabaseType, String>(DatabaseType.class);
		map.put(DatabaseType.ENSEMBL, "ENSEMBL");
		map.put(DatabaseType.FLYBASE, "FLYBASE");
		map.put(DatabaseType.GENEID, "GeneID");
		map.put(DatabaseType.HGNC, "HGNC");
		map.put(DatabaseType.KEGG, "KEGG");
		map.put(DatabaseType.MGI, "MGI");
		map.put(DatabaseType.RGD, "RGD");
		map.put(DatabaseType.SGD, "SGD");
		map.put(DatabaseType.ZFIN, "ZFIN");
		databaseTypeToLSRNNamespace = Collections.unmodifiableMap(map);

		Map<String, DatabaseType> inverse = new HashMap<String, DatabaseType>();
		for (Map.Entry<DatabaseType, String> entry: map.entrySet())
			inverse.put(entry.getValue(), entry.getKey());
		lsrnNamespaceToDatabaseType = Collections.unmodifiableMap(inverse);
	}

	/**
	 * Returns the UniProt ID corresponding to the specified RDF
	 * node.  The node must have a URI.
	 * @param uniprotNode the RDF node
	 * @return the UniProt ID
	 * @throws IllegalArgumentException if the node does not have a URI
	 */
	public static String getUniProtId(Resource uniprotNode)
	{
		String id = LSRNUtils.getID(uniprotNode, LSRNUtils.getIdentifierClass("UniProt"));

		if(id == null) {
			log.warn("failsafe URI pattern failed to match");
			id = "";
		}

		return id;
	}

	/**
	 * Returns the UniProtEntries corresponding to the supplied UniProt IDs.
	 * Results are returned as a map from ID to Entry to get around the fact
	 * that multiple UniProt IDs can map to the same record.
	 * This isn't the most memory-efficient way to do this; it might be better
	 * at some point to implement an Iterator the way the UniProt API does.
	 * @param ids the UniProt ids of the records to retrieve
	 * @return the map of ID to UniProtEntry
	 */
	public synchronized static Map<String, UniProtEntry> getUniProtEntries(Collection<String> ids)
	{
		Map<String, UniProtEntry> entries = new HashMap<String, UniProtEntry>(ids.size());
		List<String> uncachedIds = new ArrayList<String>(ids.size());
		for (String id: ids) {
			Element element = cache.get(id);
			if (element == null) {
				uncachedIds.add(id);
			} else {
				entries.put(id, (UniProtEntry)element.getObjectValue());
			}
		}

		if (!uncachedIds.isEmpty()) {
			log.debug(String.format("calling UniProt REST API for %d uncached UniProt records", uncachedIds.size()));
			for (Collection<String> batch: BatchIterator.batches(uncachedIds, MAX_IDS_PER_REQUEST)) {
				for (UniProtEntry entry: fetchBatch(batch)) {
					String id = entry.getPrimaryUniProtAccession().getValue();
					if (ids.contains(id)) {
						entries.put(id, entry);
						cache.put(new Element(id, entry));
					} else {
						for (Value<String> secondaryAccession: entry.getSecondaryUniProtAccessions()) {
							id = secondaryAccession.getValue();
							if (ids.contains(id)) {
								entries.put(id, entry);
								cache.put(new Element(id, entry));
							}
						}
					}
				}
			}
		}

		return entries;
	}

	private static List<UniProtEntry> fetchBatch(Collection<String> ids)
	{
		List<String> sortedIds = new ArrayList<String>(ids);
		Collections.sort(sortedIds);
		String key = StringUtils.join(sortedIds, ",");
		try {
			String json;
			if (MockHttp.MODE == MockHttp.Mode.REPLAY) {
				json = MockHttp.replay("uniprot-accessions", key);
			} else {
				Map<String, String> params = new HashMap<String, String>();
				params.put("accessions", StringUtils.join(ids, ","));
				params.put("format", "json");
				CloseableHttpResponse response = httpClient.GET(new URL(UNIPROTKB_ACCESSIONS_URL), params);
				try {
					json = EntityUtils.toString(response.getEntity());
					if (response.getCode() != 200)
						throw new IOException(String.format("HTTP error %d from %s:\n%s", response.getCode(), UNIPROTKB_ACCESSIONS_URL, json));
				} finally {
					response.close();
				}
				if (MockHttp.MODE == MockHttp.Mode.RECORD)
					MockHttp.record("uniprot-accessions", key, json);
			}
			List<UniProtEntry> results = new ArrayList<UniProtEntry>();
			for (JsonNode entryNode: mapper.readTree(json).get("results"))
				results.add(parseEntry(entryNode));
			return results;
		} catch (IOException | ParseException e) {
			log.error(String.format("error retrieving UniProt entries for %s", ids), e);
			return Collections.emptyList();
		}
	}

	/**
	 * Returns the UniProt entries whose cross-references include the
	 * specified database type and id (e.g. DatabaseType.GENEID, "6928").
	 * @param databaseType the cross-referenced database
	 * @param id the id of the record in the cross-referenced database
	 * @return the matching UniProt entries
	 */
	public static List<UniProtEntry> searchByDatabaseCrossReference(DatabaseType databaseType, String id)
	{
		return search(buildCrossReferenceQuery(databaseType, id));
	}

	public static String buildCrossReferenceQuery(DatabaseType databaseType, String id)
	{
		// quoted because unquoted ids containing a colon (e.g. KEGG's
		// organism-prefixed "hsa:1991") are rejected by UniProt's query parser
		return String.format("(xref:\"%s-%s\")", databaseType.getRestDatabaseName().toLowerCase(), id);
	}

	/**
	 * Runs a UniProt REST API search query (e.g. built from
	 * {@link #buildCrossReferenceQuery(DatabaseType, String)}), following
	 * cursor-based pagination via the response's {@code Link} header, and
	 * returns all matching entries.
	 * @param query the UniProt query string
	 * @return the matching UniProt entries
	 */
	public static List<UniProtEntry> search(String query)
	{
		List<UniProtEntry> results = new ArrayList<UniProtEntry>();
		try {
			if (MockHttp.MODE == MockHttp.Mode.REPLAY) {
				for (int page = 0; page < MAX_SEARCH_PAGES; ++page) {
					String json;
					try {
						json = MockHttp.replay("uniprot-search", query + "__page" + page);
					} catch (IOException e) {
						break; // no (more) recorded pages
					}
					for (JsonNode entryNode: mapper.readTree(json).get("results"))
						results.add(parseEntry(entryNode));
				}
				return results;
			}
			Map<String, String> params = new HashMap<String, String>();
			params.put("query", query);
			params.put("format", "json");
			params.put("size", String.valueOf(SEARCH_PAGE_SIZE));
			URL url = new URL(UNIPROTKB_SEARCH_URL);
			for (int page = 0; url != null; ++page) {
				if (page >= MAX_SEARCH_PAGES) {
					log.warn(String.format("truncating search results for query '%s' after %d pages", query, page));
					break;
				}
				CloseableHttpResponse response = (page == 0) ? httpClient.GET(url, params) : httpClient.GET(url);
				try {
					String json = EntityUtils.toString(response.getEntity());
					if (response.getCode() != 200)
						throw new IOException(String.format("HTTP error %d from %s:\n%s", response.getCode(), url, json));
					if (MockHttp.MODE == MockHttp.Mode.RECORD)
						MockHttp.record("uniprot-search", query + "__page" + page, json);
					for (JsonNode entryNode: mapper.readTree(json).get("results"))
						results.add(parseEntry(entryNode));
					url = getNextPageUrl(response);
				} finally {
					response.close();
				}
			}
		} catch (IOException | ParseException e) {
			log.error(String.format("error executing UniProt search query '%s'", query), e);
		}
		return results;
	}

	private static URL getNextPageUrl(CloseableHttpResponse response) throws IOException
	{
		Header header = response.getFirstHeader("Link");
		if (header == null)
			return null;
		Matcher matcher = LINK_NEXT_PATTERN.matcher(header.getValue());
		return matcher.find() ? new URL(matcher.group(1)) : null;
	}

	private static UniProtEntry parseEntry(JsonNode node)
	{
		String primaryAccession = textOrNull(node.get("primaryAccession"));

		List<String> secondaryAccessions = new ArrayList<String>();
		if (node.has("secondaryAccessions"))
			for (JsonNode n: node.get("secondaryAccessions"))
				secondaryAccessions.add(n.asText());

		ProteinDescription proteinDescription = parseProteinDescription(node.get("proteinDescription"));

		List<Gene> genes = new ArrayList<Gene>();
		if (node.has("genes"))
			for (JsonNode geneNode: node.get("genes")) {
				JsonNode geneNameNode = geneNode.get("geneName");
				if (geneNameNode != null)
					genes.add(new Gene(textOrNull(geneNameNode.get("value"))));
			}

		JsonNode organismNode = node.get("organism");
		Organism organism = organismNode == null ? null : new Organism(textOrNull(organismNode.get("scientificName")));
		List<String> taxonomyIds = new ArrayList<String>();
		if (organismNode != null && organismNode.has("taxonId"))
			taxonomyIds.add(String.valueOf(organismNode.get("taxonId").asLong()));

		JsonNode sequenceNode = node.get("sequence");
		Sequence sequence = sequenceNode == null ? null : new Sequence(textOrNull(sequenceNode.get("value")));

		List<DatabaseCrossReference> xrefs = new ArrayList<DatabaseCrossReference>();
		List<org.sadiframework.utils.uniprot.GoTerm> goTerms = new ArrayList<org.sadiframework.utils.uniprot.GoTerm>();
		if (node.has("uniProtKBCrossReferences")) {
			for (JsonNode xrefNode: node.get("uniProtKBCrossReferences")) {
				DatabaseType type = DatabaseType.fromRestDatabaseName(textOrNull(xrefNode.get("database")));
				if (type == null)
					continue;
				String id = textOrNull(xrefNode.get("id"));
				Map<String, String> properties = new HashMap<String, String>();
				if (xrefNode.has("properties"))
					for (JsonNode propertyNode: xrefNode.get("properties"))
						properties.put(textOrNull(propertyNode.get("key")), textOrNull(propertyNode.get("value")));
				xrefs.add(new DatabaseCrossReference(type, id, properties));
				if (type == DatabaseType.GO) {
					String goTermProperty = properties.get("GoTerm");
					if (goTermProperty != null && goTermProperty.length() > 2 && goTermProperty.charAt(1) == ':')
						goTerms.add(new org.sadiframework.utils.uniprot.GoTerm(id, goTermProperty.charAt(0), goTermProperty.substring(2)));
				}
			}
		}

		List<Citation> citations = new ArrayList<Citation>();
		if (node.has("references")) {
			for (JsonNode referenceNode: node.get("references")) {
				JsonNode citationNode = referenceNode.get("citation");
				if (citationNode == null)
					continue;
				String citationType = textOrNull(citationNode.get("citationType"));
				String title = textOrNull(citationNode.get("title"));
				List<String> authors = new ArrayList<String>();
				if (citationNode.has("authors"))
					for (JsonNode a: citationNode.get("authors"))
						authors.add(a.asText());
				List<String> authoringGroup = new ArrayList<String>();
				if (citationNode.has("authoringGroup"))
					for (JsonNode a: citationNode.get("authoringGroup"))
						authoringGroup.add(a.asText());
				String pubmedId = null;
				if (citationNode.has("citationCrossReferences"))
					for (JsonNode xrefNode: citationNode.get("citationCrossReferences"))
						if ("PubMed".equalsIgnoreCase(textOrNull(xrefNode.get("database")))) {
							pubmedId = textOrNull(xrefNode.get("id"));
							break;
						}
				citations.add(new Citation(citationType, title, authors, authoringGroup, pubmedId));
			}
		}

		return new UniProtEntry(primaryAccession, secondaryAccessions, proteinDescription, genes, organism,
				taxonomyIds, sequence, xrefs, goTerms, citations);
	}

	private static ProteinDescription parseProteinDescription(JsonNode node)
	{
		if (node == null)
			return null;
		Name recommendedName = parseName(node.get("recommendedName"));
		List<Name> alternativeNames = new ArrayList<Name>();
		if (node.has("alternativeNames"))
			for (JsonNode n: node.get("alternativeNames")) {
				Name name = parseName(n);
				if (name != null)
					alternativeNames.add(name);
			}
		return new ProteinDescription(recommendedName, alternativeNames);
	}

	private static Name parseName(JsonNode node)
	{
		if (node == null)
			return null;
		JsonNode fullNameNode = node.get("fullName");
		String fullName = fullNameNode == null ? null : textOrNull(fullNameNode.get("value"));
		JsonNode shortNamesNode = node.get("shortNames");
		String shortName = (shortNamesNode != null && shortNamesNode.isArray() && !shortNamesNode.isEmpty())
				? textOrNull(shortNamesNode.get(0).get("value")) : null;
		return new Name(fullName, shortName);
	}

	private static String textOrNull(JsonNode node)
	{
		return (node == null || node.isNull()) ? null : node.asText();
	}

	public static String getLSRNNamespace(DatabaseType databaseType)
	{
		return databaseTypeToLSRNNamespace.get(databaseType);
	}

	public static DatabaseType getDatabaseType(String lsrnNamespace)
	{
		return lsrnNamespaceToDatabaseType.get(lsrnNamespace);
	}

	public static String getDatabaseId(DatabaseCrossReference xref)
	{
		String id = xref.getId().getValue();
		if (id == null)
			return null;

		switch (xref.getDatabase()) {
		case HGNC:
			return StringUtils.removeStart(id, "HGNC:");
		case MGI:
			return StringUtils.removeStart(id, "MGI:");
		default:
			return id;
		}
	}

	private static Cache getCache()
	{
		String cacheName = "UniProtCache";
		CacheManager manager = CacheManager.create();
		Cache cache = new Cache(
				cacheName, // name
				500, // number of in-memory elements
				true, // overflow to disk
				false, // eternal
				14400, // time-to-live (in seconds)
				14400, // time-to-idle (in seconds)
				true, // disk-persistent
				14400 // disk-expiry interval (in seconds)
		);
		manager.addCache(cache);
		return manager.getCache(cacheName);
	}

}
