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
				input = "http://sadiframework.org/examples/t/uniprot2omim.input.1.rdf",
				output = "http://sadiframework.org/examples/t/uniprot2omim.output.1.rdf"
		)
)
public class UniProt2OmimServiceServlet extends UniProtServiceServlet
{
	private static final long serialVersionUID = 1L;
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(UniProt2OmimServiceServlet.class);

	@Override
	public void processInput(UniProtEntry input, Resource output)
	{
		for (DatabaseCrossReference xref: input.getDatabaseCrossReferences(DatabaseType.MIM)) {
			Resource omimNode = createOmimNode(output.getModel(), xref);
			output.addProperty(SIO.is_causally_related_with, omimNode);
		}
	}

	private Resource createOmimNode(Model model, DatabaseCrossReference omim)
	{
		Resource omimNode = XrefUtils.getOmimResource(model, omim.getId().getValue());

		// add label...
		omimNode.addProperty(RDFS.label, getLabel(omim));

		return omimNode;
	}

	private static String getLabel(DatabaseCrossReference omim)
	{
		return omim.toString();
	}
}

