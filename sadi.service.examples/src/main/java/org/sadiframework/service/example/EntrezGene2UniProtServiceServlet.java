package org.sadiframework.service.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.service.annotations.ContactEmail;
import org.sadiframework.service.annotations.TestCase;
import org.sadiframework.service.annotations.TestCases;
import org.sadiframework.service.simple.SimpleAsynchronousServiceServlet;
import org.sadiframework.utils.LSRNUtils;
import org.sadiframework.utils.UniProtUtils;
import org.sadiframework.utils.uniprot.DatabaseType;
import org.sadiframework.utils.uniprot.UniProtEntry;
import org.sadiframework.vocab.SIO;

import java.util.List;

import org.apache.jena.rdf.model.Resource;


/**
 * Maps Entrez Gene IDs to UniProt IDs.
 *
 * I am using the UniProt API for this service because there
 * were a number of obstacles to using the NCBI web services for
 * retrieving Entrez Gene cross-references. The primary problem is
 * that the XML encodings of Entrez Gene records are huge (between
 * 500k and 10MB).
 *
 * Unfortunately, batch processing of inputs is not possible for this
 * service when using the UniProt API.
 *
 * Note: I tried to accomplish batching by using
 * "Set operations on entry iterators" as described at
 * {@link http://www.ebi.ac.uk/uniprot/remotingAPI/doc.html#set}.
 * Unfortunately, this did not work. (The effect is the same as
 * issuing the queries separately.)
 */
@ContactEmail("info@sadiframework.org")
@TestCases(
		@TestCase(
				input = "http://sadiframework.org/examples/t/entrezGene2Uniprot.input.1.rdf",
				output = "http://sadiframework.org/examples/t/entrezGene2Uniprot.output.1.rdf"
		)
)
public class EntrezGene2UniProtServiceServlet extends SimpleAsynchronousServiceServlet
{
	private static final long serialVersionUID = 1L;
	private static final Logger log = LoggerFactory.getLogger(EntrezGene2UniProtServiceServlet.class);

	@Override
	public void processInput(Resource input, Resource output)
	{
		String entrezGeneId = LSRNUtils.getID(input, LSRNUtils.getIdentifierClass("GeneID"));

		if(entrezGeneId == null) {
			log.error(String.format("skipping input, unable to determine EntrezGene ID for %s", input));
			return;
		}

	    List<UniProtEntry> entries = UniProtUtils.searchByDatabaseCrossReference(DatabaseType.GENEID, entrezGeneId);

	    for (UniProtEntry uniprotEntry : entries) {
	    	String id = uniprotEntry.getPrimaryUniProtAccession().getValue();
	    	Resource uniprotNode = LSRNUtils.createInstance(output.getModel(), LSRNUtils.getClass("UniProt"), id);
	    	output.addProperty(SIO.encodes, uniprotNode);
	    }
	}
}
