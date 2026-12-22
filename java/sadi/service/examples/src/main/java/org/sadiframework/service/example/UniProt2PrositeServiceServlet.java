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
				input = "http://sadiframework.org/examples/t/uniprot2prosite.input.1.rdf",
				output = "http://sadiframework.org/examples/t/uniprot2prosite.output.1.rdf"
		)
)
public class UniProt2PrositeServiceServlet extends UniProtServiceServlet
{
	private static final long serialVersionUID = 1L;
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(UniProt2PrositeServiceServlet.class);

	@Override
	public void processInput(UniProtEntry input, Resource output)
	{
		for (DatabaseCrossReference xref: input.getDatabaseCrossReferences(DatabaseType.PROSITE)) {
			Resource prositeNode = createPrositeNode(output.getModel(), xref);
			output.addProperty(Properties.hasMotif, prositeNode);
		}
	}

	private Resource createPrositeNode(Model model, DatabaseCrossReference prosite)
	{
		Resource prositeNode = XrefUtils.getPrositeResource(model, prosite.getId().getValue());

		// add label...
		prositeNode.addProperty(RDFS.label, getLabel(prosite));

		return prositeNode;
	}

	private static String getLabel(DatabaseCrossReference prosite)
	{
		return prosite.toString();
	}
}
