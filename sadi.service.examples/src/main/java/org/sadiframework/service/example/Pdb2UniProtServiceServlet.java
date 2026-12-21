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
import org.sadiframework.vocab.LSRN;
import org.sadiframework.vocab.Properties;

import java.util.List;

import org.apache.jena.rdf.model.Resource;

@ContactEmail("info@sadiframework.org")
@TestCases(
		@TestCase(
				input = "http://sadiframework.org/examples/t/pdb2uniprot.input.1.rdf",
				output = "http://sadiframework.org/examples/t/pdb2uniprot.output.1.rdf"
		)
)
public class Pdb2UniProtServiceServlet extends SimpleAsynchronousServiceServlet
{
	private static final long serialVersionUID = 1L;
	private static final Logger log = LoggerFactory.getLogger(Pdb2UniProtServiceServlet.class);

	@Override
	public void processInput(Resource input, Resource output)
	{
		String pdbId = LSRNUtils.getID(input, LSRNUtils.getIdentifierClass(LSRN.Namespace.PDB));

		if(pdbId == null) {
			log.error(String.format("unable to determine PDB ID for %s", input));
			return;
		}

	    List<UniProtEntry> entries = UniProtUtils.searchByDatabaseCrossReference(DatabaseType.PDB, pdbId.toUpperCase());

	    for (UniProtEntry uniprotEntry : entries) {
    		String uniprotId = uniprotEntry.getPrimaryUniProtAccession().getValue();
	    	Resource uniprotNode = LSRNUtils.createInstance(output.getModel(), LSRNUtils.getClass(LSRN.Namespace.UNIPROT), uniprotId);
	    	output.addProperty(Properties.is3DStructureOf, uniprotNode);
	    }
	}
}
