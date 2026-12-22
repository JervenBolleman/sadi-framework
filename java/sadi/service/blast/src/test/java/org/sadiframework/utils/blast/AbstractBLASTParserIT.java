package org.sadiframework.utils.blast;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.OwlUtils;

import org.apache.jena.ontology.OntModel;
import org.apache.jena.ontology.OntModelSpec;
import org.apache.jena.ontology.OntResource;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.riot.system.streammgr.StreamManager;

public class AbstractBLASTParserIT
{
	/* sadiframework.org blocks automated clients, so redirect to the local
	 * checkout of the site under ../../../../sadiframework.org (a sibling of
	 * the java/ directory, four levels up from this module) */
	@BeforeAll
	public static void setUpBeforeClass()
	{
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/ontologies/blast.owl",
				"file:../../../../sadiframework.org/ontologies/blast.owl");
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
	public void testVocab() throws Exception
	{
		/* TODO extract SIO terms used in blast.owl (with labels, hierarchy and inverses)
		 * into a sio-simple.owl and publish that (we can add to it as needed...)
		 */
		OntModel model = ModelFactory.createOntologyModel(OntModelSpec.OWL_MEM);
		Collection<Resource> undefined = new ArrayList<Resource>();
		Field[] declaredFields = AbstractBLASTParser.Vocab.class.getDeclaredFields();
		for (Field field : declaredFields) {
			if (Resource.class.isAssignableFrom(field.getType())) {
				Resource r = (Resource)field.get(null);
				OntResource defined = OwlUtils.getOntResourceWithLoad(model, r.getURI());
				if (defined == null)
					undefined.add(r);
			}
		}
		assertTrue(undefined.isEmpty(), String.format("found undefined resources: %s", undefined));
	}
}
