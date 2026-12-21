package org.sadiframework.service.example;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.service.annotations.ContactEmail;
import org.sadiframework.service.annotations.Description;
import org.sadiframework.service.annotations.InputClass;
import org.sadiframework.service.annotations.Name;
import org.sadiframework.service.annotations.OutputClass;
import org.sadiframework.service.annotations.TestCase;
import org.sadiframework.service.annotations.TestCases;
import org.sadiframework.service.annotations.URI;
import org.sadiframework.service.simple.SimpleAsynchronousServiceServlet;
import org.sadiframework.utils.LSRNUtils;
import org.sadiframework.utils.RdfUtils;
import org.sadiframework.utils.SIOUtils;
import org.sadiframework.utils.http.HttpClient;
import org.sadiframework.vocab.Properties;
import org.sadiframework.vocab.SIO;

import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.jena.datatypes.xsd.XSDDatatype;
import org.apache.jena.rdf.model.Literal;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.RDFS;

/**
 * BLAST an amino acid sequence against the UniProt database,
 * including proteins from all organisms in the search.
 *
 * This submits to the EBI Job Dispatcher's NCBI BLAST+ REST API
 * (<a href="https://www.ebi.ac.uk/jdispatcher/docs/webservices/">https://www.ebi.ac.uk/jdispatcher/docs/webservices/</a>),
 * which replaced the (now unobtainable) uniprotjapi BLAST client that used
 * to back this service.
 *
 * TODO: Currently, this service submits one BLAST query at a time, and
 * waits for the results before submitting the next BLAST query.
 * However, the EBI BLAST API is asynchronous, and so we could
 * potentially speed things up by issuing multiple requests simultaneously
 * (so long as we don't push our luck).
 *
 * TODO: Currently there is no way for the caller to specify
 * parameters for the BLAST invocation(s).
 *
 * @author Ben Vandervalk
 */
@URI("http://sadiframework.org/examples/blastUniprot")
@Name("UniProt BLAST")
@Description("Issues a BLAST query against the UniProt database using BLASTP, similarity matrix BLOSUM_62, and an expect threshold of 10. A maximum 500 BLAST hits are returned, if the expectation cutoff is not reached. All organisms are included in the search.")
@ContactEmail("info@sadiframework.org")
@InputClass("http://semanticscience.org/resource/SIO_010015") // protein sequence
@OutputClass("http://sadiframework.org/examples/blast-uniprot.owl#UniProtBLASTedSequence")
@TestCases(
		@TestCase(
				input = "http://sadiframework.org/examples/t/blastUniprot.input.1.rdf",
				output = "http://sadiframework.org/examples/t/blastUniprot.output.1.rdf"
		)
)
public class BlastUniProtServiceServlet extends SimpleAsynchronousServiceServlet
{
	private static final Logger log = LoggerFactory.getLogger(BlastUniProtServiceServlet.class);
	private static final long serialVersionUID = 1L;
	private static final int BLAST_POLLING_INTERVAL = 5000;
	private static final int MAX_ALIGNMENTS = 500;
	private static final String CONTACT_EMAIL = "info@sadiframework.org";
	private static final String EBI_NCBIBLAST_URL = "https://www.ebi.ac.uk/Tools/services/rest/ncbiblast";

	private static final HttpClient httpClient = new HttpClient();
	private static final ObjectMapper mapper = new ObjectMapper();

	@Override
	protected Model createOutputModel()
	{
		Model model = super.createOutputModel();
		model.setNsPrefix("ublast", "http://sadiframework.org/examples/blast-uniprot.owl#");
		model.setNsPrefix("blast", "http://sadiframework.org/ontologies/blast.owl#");
		model.setNsPrefix("sio", "http://semanticscience.org/resource/");
		return model;
	}

	@Override
	public void processInput(Resource input, Resource output)
	{
		String sequence = input.getRequiredProperty(SIO.has_value).getString();
		log.debug(String.format("processing input %s with sequence\n%s", input, sequence));
		JsonNode blastResults = runBlast(sequence);
		Resource blastProcessNode = createBlastProcessNode(output.getModel(), blastResults);
		for (JsonNode hit: blastResults.get("hits")) {
			Resource blastHitNode = createBlastHit(output, hit);
			blastHitNode.addProperty(SIO.is_output_of, blastProcessNode);
		}
	}

	protected static JsonNode runBlast(String sequence)
	{
		try {
			Map<String, String> params = new HashMap<String, String>();
			params.put("email", CONTACT_EMAIL);
			params.put("program", "blastp");
			params.put("stype", "protein");
			params.put("database", "uniprotkb");
			params.put("matrix", "BLOSUM62");
			params.put("exp", "10");
			params.put("alignments", String.valueOf(MAX_ALIGNMENTS));
			params.put("scores", String.valueOf(MAX_ALIGNMENTS));
			params.put("sequence", sequence);

			log.debug("submitting job to EBI BLAST service");
			String jobId = post(new URL(EBI_NCBIBLAST_URL + "/run"), params).trim();
			log.debug(String.format("submitted job id %s", jobId));

			String status;
			do {
				try {
					Thread.sleep(BLAST_POLLING_INTERVAL);
				} catch (InterruptedException e) {
					log.warn(String.format("thread %d: ignoring InterruptedException", Thread.currentThread().getId()));
				}
				status = get(new URL(String.format("%s/status/%s", EBI_NCBIBLAST_URL, jobId))).trim();
				log.debug(String.format("polling job id %s: %s", jobId, status));
			} while ("RUNNING".equals(status) || "QUEUED".equals(status) || "NOT_FOUND".equals(status));

			if (!"FINISHED".equals(status))
				throw new IOException(String.format("EBI BLAST job %s ended with status %s", jobId, status));

			log.debug(String.format("finished job id %s", jobId));
			String json = get(new URL(String.format("%s/result/%s/json", EBI_NCBIBLAST_URL, jobId)));
			return mapper.readTree(json);
		} catch (IOException | ParseException e) {
			throw new RuntimeException("error running BLAST query against the EBI Job Dispatcher", e);
		}
	}

	private static String get(URL url) throws IOException, ParseException
	{
		CloseableHttpResponse response = httpClient.GET(url);
		try {
			String body = EntityUtils.toString(response.getEntity());
			if (response.getCode() != 200)
				throw new IOException(String.format("HTTP error %d from %s:\n%s", response.getCode(), url, body));
			return body;
		} finally {
			response.close();
		}
	}

	private static String post(URL url, Map<String, String> params) throws IOException, ParseException
	{
		CloseableHttpResponse response = httpClient.POST(url, params);
		try {
			String body = EntityUtils.toString(response.getEntity());
			if (response.getCode() != 200)
				throw new IOException(String.format("HTTP error %d from %s:\n%s", response.getCode(), url, body));
			return body;
		} finally {
			response.close();
		}
	}

	private Resource createBlastProcessNode(Model model, JsonNode blastResults)
	{
		Resource blastProcessNode = model.createResource(null, SIO.software_execution);
		Resource blastProgramNode = model.createResource(null, SIO.software_application);
		blastProcessNode.addProperty(SIO.has_agent, blastProgramNode);
		blastProgramNode.addLiteral(RDFS.label, blastResults.get("program").asText());
		SIOUtils.createAttribute(blastProgramNode, SIO.version_identifier, blastResults.get("version").asText());
		String database = blastResults.get("dbs").get(0).get("name").asText();
		Resource databaseNode = model.createResource();
		databaseNode.addLiteral(RDFS.label, database);
		blastProcessNode.addProperty(SIO.has_input, databaseNode);
		Literal startTime = model.createTypedLiteral(blastResults.get("start").asText(), XSDDatatype.XSDdateTime);
		SIOUtils.createAttribute(blastProcessNode, SIO.start_time, startTime);
		Literal stopTime = model.createTypedLiteral(blastResults.get("end").asText(), XSDDatatype.XSDdateTime);
		SIOUtils.createAttribute(blastProcessNode, SIO.end_time, stopTime);
		return blastProcessNode;
	}

	private static Resource createBlastHit(Resource querySequenceNode, JsonNode hit)
	{
		Model model = querySequenceNode.getModel();
		Resource uniprotSequenceNode = getUniProtSequenceNode(model, hit);
		Resource blastHitNode = model.createResource(null, Vocab.blast_hit);
		for (JsonNode hsp: hit.get("hit_hsps")) {
			Resource alignmentNode = createAlignmentNode(querySequenceNode, uniprotSequenceNode, hsp);
			blastHitNode.addProperty(SIO.has_part, alignmentNode);
		}
		return blastHitNode;
	}

	private static Resource getUniProtSequenceNode(Model model, JsonNode hit)
	{
		String uniprotId = hit.get("hit_acc").asText();
		String uri = getUniProtUri(uniprotId);
		Resource uniprotNode = model.getResource(uri);
		if (!uniprotNode.hasProperty(RDF.type)) {
			// first time here, so create the id structure...
			uniprotNode = LSRNUtils.createInstance(model, LSRNUtils.getClass("UniProt"), uniprotId);
			JsonNode taxonIdNode = hit.get("hit_uni_ox");
			if (taxonIdNode != null) {
				String taxonID = taxonIdNode.asText();
				Resource taxon = model.getResource(LSRNUtils.getURI("taxon", taxonID));
				if (!taxon.hasProperty(RDF.type)) {
					// first time here, so create the id structure...
					taxon = LSRNUtils.createInstance(model.getResource(LSRNUtils.getClassURI("taxon")), taxonID);
					uniprotNode.addProperty(Properties.fromOrganism, taxon);
				}
			}
		}
		Resource uniprotSequenceNode = RdfUtils.getPropertyValue(uniprotNode, SIO.has_attribute, SIO.protein_sequence);
		if (uniprotSequenceNode == null) {
			uniprotSequenceNode = model.createResource(null, SIO.protein_sequence);
			uniprotNode.addProperty(SIO.has_attribute, uniprotSequenceNode);
			uniprotSequenceNode.addProperty(SIO.is_attribute_of, uniprotNode);
		}
		return uniprotSequenceNode;
	}

	private static Resource createAlignmentNode(Resource querySequence, Resource matchSequence, JsonNode hsp)
	{
		Resource querySubsequence = createSubsequence(querySequence,
				hsp.get("hsp_query_from").asInt(),
				hsp.get("hsp_query_to").asInt(),
				hsp.get("hsp_qseq").asText());

		Resource matchSubsequence = createSubsequence(matchSequence,
				hsp.get("hsp_hit_from").asInt(),
				hsp.get("hsp_hit_to").asInt(),
				hsp.get("hsp_hseq").asText());

		Resource alignmentNode = querySequence.getModel().createResource(null, Vocab.sequence_alignment);
		/* e value has to be decimal because doubles aren't precise enough;
		 * the fact that the API returns a double is a bug...
		 */
		BigDecimal expectation = new BigDecimal(hsp.get("hsp_expect").asText());
		Literal e = ResourceFactory.createTypedLiteral(expectation.toPlainString(), XSDDatatype.XSDdecimal);
		SIOUtils.createAttribute(alignmentNode, Vocab.expectation, e);
		// this identity value is not a percentage identity, so it violates our OWL...
		//SIOUtils.createAttribute(alignmentNode, Vocab.identity, hsp.get("hsp_identity").asDouble());
		SIOUtils.createAttribute(alignmentNode, Vocab.bits, hsp.get("hsp_bit_score").asDouble());
		SIOUtils.createAttribute(alignmentNode, Vocab.score, hsp.get("hsp_score").asInt());
		SIOUtils.createAttribute(alignmentNode, Vocab.consensus_sequence, hsp.get("hsp_mseq").asText());
		alignmentNode.addProperty(SIO.has_part, querySubsequence);
		alignmentNode.addProperty(SIO.has_part, matchSubsequence);
		return alignmentNode;
	}

	private static Resource createSubsequence(Resource sequenceNode, int start, int stop, String subsequence)
	{
		Resource subsequenceNode = sequenceNode.getModel().createResource(null, SIO.protein_sequence);
		sequenceNode.addProperty(SIO.has_part, subsequenceNode);
		subsequenceNode.addProperty(SIO.is_part_of, sequenceNode);
		SIOUtils.createAttribute(subsequenceNode, SIO.sequence_start_position, start);
		SIOUtils.createAttribute(subsequenceNode, SIO.sequence_stop_position, stop);
		subsequenceNode.addProperty(SIO.has_value, subsequence);
		return subsequenceNode;
	}

	private static String getUniProtUri(String uniprotId)
	{
		return String.format("%s%s", Vocab.UNIPROT_PREFIX, uniprotId);
	}

	private static class Vocab
	{
		public static final String UNIPROT_PREFIX = "http://lsrn.org/UniProt:";

		public static final Resource blast_hit = ResourceFactory.createResource("http://sadiframework.org/ontologies/blast.owl#BlastHit");
		public static final Resource sequence_alignment = ResourceFactory.createResource("http://sadiframework.org/ontologies/blast.owl#SequenceAlignment");
		public static final Resource expectation = ResourceFactory.createResource("http://sadiframework.org/ontologies/blast.owl#expectation");
//		public static final Resource identity = ResourceFactory.createResource("http://sadiframework.org/ontologies/blast.owl#identity");
		public static final Resource bits = ResourceFactory.createResource("http://sadiframework.org/ontologies/blast.owl#bits");
		public static final Resource score = ResourceFactory.createResource("http://sadiframework.org/ontologies/blast.owl#score");
//		public static final Resource subsequence = ResourceFactory.createResource("http://sadiframework.org/ontologies/blast.owl#SubSequence");
		public static final Resource consensus_sequence = ResourceFactory.createResource("http://sadiframework.org/ontologies/blast.owl#Consensus");

//		// these will be replaced by SIO types soon...
//		public static final Resource start_position = ResourceFactory.createResource("http://sadiframework.org/ontologies/blast.owl#startPosition");
//		public static final Resource stop_position = ResourceFactory.createResource("http://sadiframework.org/ontologies/blast.owl#stopPosition");
	}
}
