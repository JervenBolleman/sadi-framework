package org.sadiframework.service.opencitations;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.sadiframework.service.annotations.ContactEmail;
import org.sadiframework.service.annotations.Description;
import org.sadiframework.service.annotations.InputClass;
import org.sadiframework.service.annotations.Name;
import org.sadiframework.service.annotations.OutputClass;
import org.sadiframework.service.annotations.TestCase;
import org.sadiframework.service.annotations.TestCases;
import org.sadiframework.utils.LSRNUtils;
import org.sadiframework.utils.SIOUtils;
import org.sadiframework.utils.SPARQLStringUtils;
import org.sadiframework.vocab.SIO;

import org.apache.jena.query.QueryExecution;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;

@Name("Get PubMed abstract")
@Description("Fetch the abstract of a PubMed document as plain text")
@ContactEmail("elmccarthy@gmail.com")
@InputClass("http://purl.oclc.org/SADI/LSRN/PMID_Record")
@OutputClass("http://sadiframework.org/ontologies/opencitations.owl#GetAbstractOutputClass")
@TestCases({
	@TestCase(
			input = "/t/getAbstract-input.rdf", 
			output = "/t/getAbstract-output.rdf"
	)
})
public class GetAbstract extends OpenCitationsServiceServlet
{
	private static final Logger log = LoggerFactory.getLogger(GetAbstract.class);
	private static final long serialVersionUID = 1L;

	private static final String queryTemplate =
		"PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#>\n" +
		"PREFIX fabio: <http://purl.org/spar/fabio/>\n" + 
		"PREFIX frbr: <http://purl.org/vocab/frbr/core#>\n" + 
		"SELECT DISTINCT ?article ?pmid ?abstractText\n" + 
		"WHERE { " +
		"  ?article frbr:part ?abstract .\n" + 
		"  ?article fabio:hasPubMedId %s% .\n" +
		"  ?abstract a fabio:Abstract .\n" + 
		"  ?abstract rdf:value ?abstractText .\n" + 
		"}";
	
	@Override
	public void processInput(Resource input, Resource output)
	{
		String pmid = LSRNUtils.getID(input);
		if (pmid != null) {
			String query = SPARQLStringUtils.strFromTemplate(queryTemplate, pmid);
			log.debug(String.format("sending query to %s:\n%s", SPARQL_ENDPOINT, query));
			QueryExecution qe = QueryExecution.service(SPARQL_ENDPOINT).query(query).build();
			ResultSet resultSet = qe.execSelect();
			while (resultSet.hasNext()) {
				QuerySolution binding = resultSet.nextSolution();
				RDFNode abstractText = binding.get("abstractText");
				if (abstractText != null) {
					SIOUtils.createAttribute(output, SIO.has_part, SIO._abstract,
							abstractText.asLiteral().getLexicalForm());
				}
			}
		}
	}
}
