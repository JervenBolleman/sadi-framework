package org.sadiframework.service.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.service.annotations.ContactEmail;
import org.sadiframework.service.annotations.TestCase;
import org.sadiframework.service.annotations.TestCases;
import org.sadiframework.utils.SIOUtils;
import org.sadiframework.utils.uniprot.GoTerm;
import org.sadiframework.utils.uniprot.OntologyType;
import org.sadiframework.utils.uniprot.UniProtEntry;
import org.sadiframework.vocab.SIO;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.vocabulary.RDF;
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

	private static final String GO_PREFIX = "http://lsrn.org/GO:";
	private static final Resource GO_Type = ResourceFactory.createResource("http://purl.oclc.org/SADI/LSRN/GO_Record");
	private static final Resource GO_Identifier = ResourceFactory.createResource("http://purl.oclc.org/SADI/LSRN/GO_Identifier");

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
		Resource goNode = model.getResource(getGoUri(goTerm));
		if (goNode.hasProperty(RDF.type, GO_Type))
			return goNode;

		// add type...
		goNode.addProperty(RDF.type, GO_Type);

		// add identifier structure...
		SIOUtils.createAttribute(goNode, GO_Identifier, goTerm.getGoId().getValue());

		// add label...
		goNode.addProperty(RDFS.label, getLabel(goTerm));

		return goNode;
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

	private static String getGoUri(GoTerm goTerm)
	{
		String goId = goTerm.getGoId().getValue();
		if (goId.startsWith("GO:"))
			goId = goId.substring(3);
		return String.format("%s%s", GO_PREFIX, goId);
	}

	private static String getLabel(GoTerm goTerm)
	{
		return goTerm.getGoTerm().getValue();
	}
}
