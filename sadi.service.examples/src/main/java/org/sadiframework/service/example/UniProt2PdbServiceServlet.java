package org.sadiframework.service.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.service.annotations.ContactEmail;
import org.sadiframework.service.annotations.TestCase;
import org.sadiframework.service.annotations.TestCases;
import org.sadiframework.utils.SIOUtils;
import org.sadiframework.utils.uniprot.DatabaseCrossReference;
import org.sadiframework.utils.uniprot.DatabaseType;
import org.sadiframework.utils.uniprot.UniProtEntry;
import org.sadiframework.vocab.Properties;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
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

	private static final String PDB_PREFIX = "http://lsrn.org/PDB:";
	private static final Resource PDB_Type = ResourceFactory.createResource("http://purl.oclc.org/SADI/LSRN/PDB_Record");
	private static final Resource PDB_Identifier = ResourceFactory.createResource("http://purl.oclc.org/SADI/LSRN/PDB_Identifier");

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
		Resource pdbNode = model.createResource(getPdbUri(pdb), PDB_Type);

		// add identifier structure...
		SIOUtils.createAttribute(pdbNode, PDB_Identifier, pdb.getId().getValue());

		// add label...
		pdbNode.addProperty(RDFS.label, getLabel(pdb));

		return pdbNode;
	}

	private static String getPdbUri(DatabaseCrossReference pdb)
	{
		String pdbId = pdb.getId().getValue();
		return String.format("%s%s", PDB_PREFIX, pdbId);
	}

	private static String getLabel(DatabaseCrossReference pdb)
	{
		return pdb.toString();
	}
}
