package org.sadiframework.utils.blast;

import java.io.StringWriter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Node;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;

public class AbstractBLASTParserTest
{
	private static final Logger log = LoggerFactory.getLogger(AbstractBLASTParserTest.class);
	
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
		try {
			new AbstractBLASTParser() {
				@Override
				protected Resource getQuerySequence(Model model, Node iteration)
				{
					return model.createResource();
				}
				@Override
				protected Resource getHitSequence(Model model, Node iteration) {
					return model.createResource();
				}
			}.parseBLAST(model, AbstractBLASTParserTest.class.getResourceAsStream("/dragon-blast-report.xml"));
		} catch (Exception e) {
			e.printStackTrace();
		}
		// try writing to RDF/XML to catch any potential serialization errors...
		StringWriter buf = new StringWriter();
		model.write(buf, "RDF/XML");
		if (log.isDebugEnabled())
			log.debug(String.format("BLAST output\n%s", buf.toString()));
	}
}
