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
import org.sadiframework.vocab.SIO;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.RDFS;

@ContactEmail("info@sadiframework.org")
@TestCases(
		@TestCase(
				input = "http://sadiframework.org/examples/t/uniprot2kegg.input.1.rdf",
				output = "http://sadiframework.org/examples/t/uniprot2kegg.output.1.rdf"
		)
)
public class UniProt2KeggServiceServlet extends UniProtServiceServlet
{
	private static final long serialVersionUID = 1L;
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(UniProt2KeggServiceServlet.class);

	@Override
	public void processInput(UniProtEntry input, Resource output)
	{
		for (DatabaseCrossReference xref: input.getDatabaseCrossReferences(DatabaseType.KEGG)) {
			Resource keggNode = createKeggNode(output.getModel(), xref);
			output.addProperty(SIO.is_encoded_by, keggNode);
		}
	}

	private Resource createKeggNode(Model model, DatabaseCrossReference kegg)
	{
		Resource keggNode = XrefUtils.getKeggGeneResource(model, kegg.getId().getValue());

		// add label...
		keggNode.addProperty(RDFS.label, getLabel(kegg));

		return keggNode;
	}

	private static String getLabel(DatabaseCrossReference kegg)
	{
		return kegg.toString();
	}

}