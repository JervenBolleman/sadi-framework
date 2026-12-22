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
import org.sadiframework.utils.SPARQLStringUtils;
import org.sadiframework.vocab.SIO;

import org.apache.jena.query.QueryExecution;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;

@Name("Get cited articles")
@Description("Fetch a list of PubMed articles that are cited by the input PubMed article")
@ContactEmail("elmccarthy@gmail.com")
@InputClass("http://purl.oclc.org/SADI/LSRN/PMID_Record")
@OutputClass("http://sadiframework.org/ontologies/opencitations.owl#GetCitedArticlesOutputClass")
@TestCases({
	@TestCase(
			input = "/t/getCitedArticles-input.rdf", 
			output = "/t/getCitedArticles-output.rdf"
	)
})
public class GetCitedArticles extends OpenCitationsServiceServlet
{
	private static final Logger log = LoggerFactory.getLogger(GetCitedArticles.class);
	private static final long serialVersionUID = 1L;

	private static final String queryTemplate =
		"PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#>\n" +
		"PREFIX cito: <http://purl.org/spar/cito/>\n" + 
		"PREFIX fabio: <http://purl.org/spar/fabio/>\n" + 
		"SELECT DISTINCT ?citedPubmedId\n" + 
		"WHERE { " +
		"  ?article cito:cites ?cites .\n" + 
		"  ?article fabio:hasPubMedId %s% .\n" +
		"  ?cites fabio:hasPubMedId ?citedPubmedId .\n" +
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
				RDFNode citedPubmedId = binding.get("citedPubmedId");
				if (citedPubmedId != null && citedPubmedId.isLiteral()) {
					Resource cited = LSRNUtils.createInstance(
							output.getModel(), Vocab.PMID_Record, 
							citedPubmedId.asLiteral().getLexicalForm());
					output.addProperty(SIO.cites, cited);
				}
			}
		}
	}

	private static final class Vocab
	{
		private static Model m_model = ModelFactory.createDefaultModel();
		
		public static final Resource PMID_Record = m_model.createResource("http://purl.oclc.org/SADI/LSRN/PMID_Record");
	}
}
