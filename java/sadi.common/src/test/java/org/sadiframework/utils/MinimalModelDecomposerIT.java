package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.SADIException;
import org.sadiframework.utils.LSRNUtils;
import org.sadiframework.utils.MinimalModelDecomposer;
import org.sadiframework.utils.ModelChangedAdapter;
import org.sadiframework.utils.OwlUtils;
import org.sadiframework.utils.RdfUtils;
import org.sadiframework.utils.SIOUtils;


import org.apache.jena.ontology.OntClass;
import org.apache.jena.ontology.OntModel;
import org.apache.jena.ontology.OntModelSpec;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.rdf.model.Statement;
import org.apache.jena.riot.system.streammgr.LocationMapper;
import org.apache.jena.riot.system.streammgr.StreamManager;

public class MinimalModelDecomposerIT
{
	private static final Logger log = LoggerFactory.getLogger(MinimalModelDecomposerIT.class);

	private Model model;
	private OntModel ontModel;

	/* lsrn.org is now a dead, parked domain, and purl.oclc.org redirects
	 * the LSRN class PURLs to sadiframework.org, which blocks automated
	 * clients - redirect all three to local stand-ins instead */
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		LocationMapper mapper = StreamManager.get().locationMapper();
		mapper.addAltEntry(
				"http://purl.uniprot.org/uniprot/Q9NZD0",
				MinimalModelDecomposerIT.class.getResource("Q9NZD0.rdf").toExternalForm());
		mapper.addAltEntry(
				"http://purl.oclc.org/SADI/LSRN/UniProt_Record",
				MinimalModelDecomposerIT.class.getResource("UniProt_Record.owl").toExternalForm());
		mapper.addAltEntry(
				"http://purl.oclc.org/SADI/LSRN/UniProt_Identifier",
				MinimalModelDecomposerIT.class.getResource("UniProt_Identifier.owl").toExternalForm());
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
	}

	@BeforeEach
	public void setUp() throws Exception
	{
		model = ModelFactory.createDefaultModel();
		ontModel = ModelFactory.createOntologyModel(OntModelSpec.OWL_MEM_MICRO_RULE_INF);
	}

	@AfterEach
	public void tearDown() throws Exception
	{
		model.close();
		model = null;
		ontModel.close();
		ontModel = null;
	}

	@Test
	public void testDecomposeUniProtLSRN() throws SADIException
	{
		String namespace = "UniProt";
		String id = "Q9NZD0";
		String uri = "http://purl.uniprot.org/uniprot/" + id;
		model.read(uri);
		if (log.isTraceEnabled())
			log.trace(String.format("computing minimal model from\n%s", RdfUtils.logModel(model)));

		Model expectedModel = ModelFactory.createDefaultModel();
		OntClass uniprotRecord = OwlUtils.getOntClassWithLoad(ontModel, LSRNUtils.getClassURI(namespace));
		OntClass uniprotID = OwlUtils.getOntClassWithLoad(ontModel, LSRNUtils.getIdentifierClassURI(namespace));
		SIOUtils.createAttribute(expectedModel.createResource(uri), uniprotID, ResourceFactory.createPlainLiteral(id));
		
		ontModel.addSubModel(model);
		MinimalModelDecomposer mmd = new MinimalModelDecomposer(ontModel.getResource(uri), uniprotRecord);
		if (log.isTraceEnabled()) {
			mmd.getModel().register(new ModelChangedAdapter() {
				@Override
				public void addedStatement(Statement s) {
					log.trace(String.format("added statement %s", s));
				}
				@Override
				public void removedStatement(Statement s) {
					log.trace(String.format("removed statement %s", s));
				}
			});
		}
		mmd.decompose();
		
		if (log.isTraceEnabled()) {
			log.trace(String.format("minimal model:\n%s", RdfUtils.logModel(mmd.getModel())));
		}
		Resource Q9NZD0 = mmd.getModel().getResource(uri);
		assertEquals(id, LSRNUtils.getID(Q9NZD0));
	}
}
