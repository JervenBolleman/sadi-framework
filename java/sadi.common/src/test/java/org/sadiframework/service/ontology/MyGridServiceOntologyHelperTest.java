package org.sadiframework.service.ontology;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.ServiceDescription;
import org.sadiframework.beans.ServiceBean;
import org.sadiframework.service.ontology.MyGridServiceOntologyHelper;
import org.sadiframework.service.ontology.ServiceOntologyException;
import org.sadiframework.utils.ModelDiff;
import org.sadiframework.utils.RdfUtils;


import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.RDFS;

/**
 * @author Luke McCarthy
 */
public class MyGridServiceOntologyHelperTest
{
	private static Resource serviceNode;
	private static ServiceBean serviceDescription;
	
	/**
	 * @throws java.lang.Exception
	 */
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		String serviceURI = "http://sadiframework.org/examples/linear";
		Model model = ModelFactory.createDefaultModel();
		model.read(MyGridServiceOntologyHelperTest.class.getResourceAsStream("linear.rdf"), serviceURI);
		serviceNode = model.getResource(serviceURI);
		
		serviceDescription = new ServiceBean();
		serviceDescription.setURI(serviceURI);
		serviceDescription.setName("LinearRegression");
		serviceDescription.setDescription("Fits a least-squares regression line.");
		serviceDescription.setServiceProvider("wilkinsonlab.ca");
		serviceDescription.setContactEmail("mccarthy@elmonline.ca");
		serviceDescription.setAuthoritative(true);
		serviceDescription.setInputClassURI("http://sadiframework.org/examples/regression.owl#InputClass");
		serviceDescription.setOutputClassURI("http://sadiframework.org/examples/regression.owl#OutputClass");
		serviceDescription.setParameterClassURI("http://sadiframework.org/examples/regression.owl#ParameterClass");
		
		serviceNode.addLiteral(RDFS.label, serviceDescription.getName());
		serviceNode.addLiteral(RDFS.comment, serviceDescription.getDescription());
	}

	/**
	 * @throws java.lang.Exception
	 */
	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
		serviceNode.getModel().close();
		serviceNode = null;
		
		serviceDescription = null;
	}

	/**
	 * @throws java.lang.Exception
	 */
	@BeforeEach
	public void setUp() throws Exception
	{
	}

	/**
	 * @throws java.lang.Exception
	 */
	@AfterEach
	public void tearDown() throws Exception
	{
	}

	/**
	 * Test method for {@link org.sadiframework.service.ontology.AbstractServiceOntologyHelper#getServiceDescription(org.apache.jena.rdf.model.Resource)}.
	 */
	@Test
	public void testGetServiceDescription() throws ServiceOntologyException
	{
		ServiceDescription service = new MyGridServiceOntologyHelper().getServiceDescription(serviceNode);
		assertEquals(serviceDescription.getName(), service.getName(), "incorrect name");
		assertEquals(serviceDescription.getDescription(), service.getDescription(), "incorrect description");
		assertEquals(serviceDescription.getServiceProvider(), service.getServiceProvider(), "incorrect service provider");
		assertEquals(serviceDescription.getContactEmail(), service.getContactEmail(), "incorrect contact email");
		assertEquals(serviceDescription.isAuthoritative(), service.isAuthoritative(), "incorrect authoritative");
		assertEquals(serviceDescription.getInputClassURI(), service.getInputClassURI(), "incorrect input class");
		assertEquals(serviceDescription.getOutputClassURI(), service.getOutputClassURI(), "incorrect output class");
		assertEquals(serviceDescription.getParameterClassURI(), service.getParameterClassURI(), "incorrect parameter class");
	}

	/**
	 * Test method for {@link org.sadiframework.service.ontology.AbstractServiceOntologyHelper#createServiceNode(org.sadiframework.ServiceDescription, org.apache.jena.rdf.model.Model)}.
	 */
	@Test
	public void testCreateServiceNode() throws ServiceOntologyException
	{
		Model model = ModelFactory.createDefaultModel();
		new MyGridServiceOntologyHelper().createServiceNode(serviceDescription, model);
		if (!model.isIsomorphicWith(serviceNode.getModel())) {
			ModelDiff diff = ModelDiff.diff(model, serviceNode.getModel());
			StringBuilder buf = new StringBuilder();
			buf.append("model created by getServiceNode isn't as expected:\n");
			buf.append("statements in expected model missing from created model:\n");
			buf.append(RdfUtils.logStatements("\t", diff.inYnotX));
			buf.append("\n");
			buf.append("unexpected statements in created model:\n");
			buf.append(RdfUtils.logStatements("\t", diff.inXnotY));
			fail(buf.toString());
		}
	}
}
