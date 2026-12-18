package org.sadiframework.service.blast;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.commons.io.output.NullOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.service.blast.NCBIBLASTServiceServlet;
import org.sadiframework.service.blast.MasterServlet.Taxon;
import org.sadiframework.utils.RdfUtils;


import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.irix.IRIException;

public class NCBIBLASTServiceServletTest
{
	private static Logger log = LoggerFactory.getLogger(NCBIBLASTServiceServletTest.class);
	
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
	}

	@BeforeEach
	public void setUp() throws Exception
	{
	}

	@AfterEach
	public void tearDown() throws Exception
	{
	}
	
	@Test
	public void testParseBLAST() throws Exception
	{
		Model model = ModelFactory.createDefaultModel();
		model.setNsPrefix("ncbi-blast", "http://sadiframework.org/services/blast/ncbi-blast.owl#");
		model.setNsPrefix("blast", "http://sadiframework.org/ontologies/blast.owl#");
		model.setNsPrefix("sio", "http://semanticscience.org/resource/");
		Taxon human = new Taxon();
		human.name = "human";
		human.id = "9606";
		new NCBIBLASTServiceServlet.BLASTParser(human).parseBLAST(model, NCBIBLASTServiceServletTest.class.getResourceAsStream("/blast-report.xml"));
		assertFalse(model.isEmpty(), "empty result model");
		if (log.isDebugEnabled())
			log.debug(String.format("BLAST RDF:\n%s", RdfUtils.logModel(model)));
		try {
			model.write(new FileOutputStream("/tmp/blast-report.n3"), "N3");
		} catch (IOException e) {
			log.error(String.format("error writing to /tmp/blast-report.n3: %s", e));
		}
		try {
			model.write(new NullOutputStream(), "RDF/XML");
		} catch (IRIException e) {
			fail("result model contains invalid URIs");
		}
	}
}
