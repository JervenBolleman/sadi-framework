package org.sadiframework.utils;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.RdfUtils;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.riot.system.streammgr.StreamManager;
import org.apache.jena.vocabulary.OWL;
import org.apache.jena.vocabulary.RDF;

public class RdfUtilsIT
{
	/* sadiframework.org blocks automated clients, so redirect to the local
	 * checkout of the site under ../sadiframework.org (a sibling of every
	 * module directory, including this one) */
	@BeforeAll
	public static void setUpBeforeClass()
	{
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/ontologies/sadi.owl",
				"file:../../sadiframework.org/ontologies/sadi.owl");
	}

	@Test
	public void testLoadModelFromRemoteURL() throws IOException
	{
		Model model = ModelFactory.createDefaultModel();
		String ontology = "http://sadiframework.org/ontologies/sadi.owl";
		RdfUtils.loadModelFromString(model, ontology);
		assertTrue(model.contains(ResourceFactory.createResource(ontology), RDF.type, OWL.Ontology));
		model.close();
	}
}
