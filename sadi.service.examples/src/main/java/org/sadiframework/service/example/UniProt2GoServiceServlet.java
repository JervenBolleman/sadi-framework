package org.sadiframework.service.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.service.annotations.ContactEmail;
import org.sadiframework.service.annotations.TestCase;
import org.sadiframework.service.annotations.TestCases;
import org.sadiframework.utils.XrefUtils;
import org.sadiframework.utils.uniprot.GoTerm;
import org.sadiframework.utils.uniprot.OntologyType;
import org.sadiframework.utils.uniprot.UniProtEntry;
import org.sadiframework.vocab.SIO;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.RDFS;

@ContactEmail("info@sadiframework.org")
@TestCases( {
		@TestCase(
				input = "http://sadiframework.org/examples/t/uniprot2go.input.1.rdf",
				output = "http://sadiframework.org/examples/t/uniprot2go.output.1.rdf"
		),
		@TestCase(
				input = "http://sadiframework.org/examples/t/uniprot2go.input.2.rdf",
				output = "http://sadiframework.org/examples/t/uniprot2go.output.2.rdf"
		)
} )
public class UniProt2GoServiceServlet extends UniProtServiceServlet
{
	private static final long serialVersionUID = 1L;
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(UniProt2GoServiceServlet.class);

	@Override
	public void processInput(UniProtEntry input, Resource output)
	{
		for (GoTerm goTerm: input.getGoTerms()) {
			Resource goNode = getGoNode(output.getModel(), goTerm);
			Property p = getRelationalProperty(goTerm);
			output.addProperty(p, goNode);
		}
	}

	private Resource getGoNode(Model model, GoTerm goTerm)
	{
		Resource goNode = XrefUtils.getGoResource(model, stripGoPrefix(goTerm.getGoId().getValue()));
		if (goNode.hasProperty(RDFS.label))
			return goNode;

		// add label...
		goNode.addProperty(RDFS.label, getLabel(goTerm));

		return goNode;
	}

	private static String stripGoPrefix(String goId)
	{
		return goId.startsWith("GO:") ? goId.substring(3) : goId;
	}

	private Property getRelationalProperty(GoTerm goTerm)
	{
		OntologyType goOntology = goTerm.getOntologyType();
		if (goOntology.equals(OntologyType.P)) { // biological process
			return SIO.is_participant_in;
		} else if (goOntology.equals(OntologyType.C)) { // cellular component
			return SIO.is_located_in;
		} else if (goOntology.equals(OntologyType.F)) { // molecular function
			return SIO.has_function;
		} else {
			return SIO.is_related_to;
		}
	}

	private static String getLabel(GoTerm goTerm)
	{
		return goTerm.getGoTerm().getValue();
	}
}
