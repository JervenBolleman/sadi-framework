package org.sadiframework.service.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.service.annotations.ContactEmail;
import org.sadiframework.service.annotations.TestCase;
import org.sadiframework.service.annotations.TestCases;
import org.sadiframework.utils.XrefUtils;
import org.sadiframework.utils.uniprot.DatabaseCrossReference;
import org.sadiframework.utils.uniprot.DatabaseType;
import org.sadiframework.utils.uniprot.UniProtEntry;
import org.sadiframework.vocab.Properties;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.RDFS;

@ContactEmail("info@sadiframework.org")
@TestCases(
		@TestCase(
				input = "http://sadiframework.org/examples/t/uniprot2pdb.input.1.rdf",
				output = "http://sadiframework.org/examples/t/uniprot2pdb.output.1.rdf"
		)
)
public class UniProt2PdbServiceServlet extends UniProtServiceServlet
{
	private static final long serialVersionUID = 1L;
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(UniProt2PdbServiceServlet.class);

	@Override
	public void processInput(UniProtEntry input, Resource output)
	{
		for (DatabaseCrossReference xref: input.getDatabaseCrossReferences(DatabaseType.PDB)) {
			Resource pdbNode = createPdbNode(output.getModel(), xref);
//			output.addProperty(SIO.has_attribute, pdbNode);
			output.addProperty(Properties.has3DStructure, pdbNode);
		}
	}

	private Resource createPdbNode(Model model, DatabaseCrossReference pdb)
	{
		Resource pdbNode = XrefUtils.getPdbResource(model, pdb.getId().getValue());

		// add label...
		pdbNode.addProperty(RDFS.label, getLabel(pdb));

		return pdbNode;
	}

	private static String getLabel(DatabaseCrossReference pdb)
	{
		return pdb.toString();
	}
}
