package org.sadiframework.registry;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.sadiframework.SADIException;
import org.sadiframework.beans.ServiceBean;
import org.sadiframework.utils.RdfUtils;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.riot.system.streammgr.StreamManager;

public class RegistryIT
{
	static Registry registry;
	static final String SERVICE_URI = "http://sadiframework.org/examples/linear-async";

	/* sadiframework.org blocks automated clients, and linear-async only ever
	 * existed as a live deployment with no local source in this repo, so
	 * redirect all of these to local fixtures instead */
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/examples/linear-async",
				RegistryIT.class.getResource("linear-async.rdf").toExternalForm());
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/test/undefined-input-class",
				RegistryIT.class.getResource("undefined-input-class.rdf").toExternalForm());
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/test/undefined-output-class",
				RegistryIT.class.getResource("undefined-output-class.rdf").toExternalForm());
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/test/empty.owl",
				RegistryIT.class.getResource("empty.owl").toExternalForm());
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/examples/regression.owl",
				RegistryIT.class.getResource("/regression.owl").toExternalForm());

		Model model = ModelFactory.createDefaultModel();
		registry = new Registry(model);
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
		registry.getModel().close();
	}

	@BeforeEach
	public void setUp() throws Exception
	{
	}

	@AfterEach
	public void tearDown() throws Exception
	{
		registry.getModel().removeAll();
	}

	/**
	 * Test method for {@link org.sadiframework.registry.Registry#registerService(java.lang.String)}.
	 */
	@Test
	public void testRegisterService() throws Exception
	{
		registry.registerService(SERVICE_URI);
		assertTrue(registry.getRegisteredServiceNodes().toSet().contains(ResourceFactory.createResource(SERVICE_URI)),
				"registry did not contain service after registration");

		/* TODO put dummy services up with flawed definitions and test to make
		 * sure the registry throws appropriate exceptions...
		 */
	}

	@Test
	public void testRegisterServiceUndefinedInputClass() throws Exception
	{
		assertThrows(SADIException.class, () -> registry.registerService("http://sadiframework.org/test/undefined-input-class"));
	}

	@Test
	public void testRegisterServiceUndefinedOutputClass() throws Exception
	{
		assertThrows(SADIException.class, () -> registry.registerService("http://sadiframework.org/test/undefined-output-class"));
	}

	/**
	 * Test method for {@link org.sadiframework.registry.Registry#unregisterService(java.lang.String)}.
	 */
	@Test
	public void testUnregisterService() throws Exception
	{
		registry.registerService(SERVICE_URI);
		registry.unregisterService(SERVICE_URI);
		assertFalse(registry.getRegisteredServiceNodes().toSet().contains(ResourceFactory.createResource(SERVICE_URI)),
				"registry still contained service after unregistration");
		assertTrue(registry.getModel().isEmpty(),
				RdfUtils.logStatements("registry is not empty after unregistration:", registry.getModel()));
	}

	/**
	 * Test method for {@link org.sadiframework.registry.Registry#getRegisteredServiceNodes()}.
	 */
	@Test
	public void testGetRegisteredServiceNodes() throws Exception
	{
		registry.registerService(SERVICE_URI);
		assertTrue(registry.getRegisteredServiceNodes().toSet().contains(ResourceFactory.createResource(SERVICE_URI)),
				"registered service nodes did not contain service");
	}

	/**
	 * Test method for {@link org.sadiframework.registry.Registry#getRegisteredServices()}.
	 */
	@Test
	public void testGetRegisteredServices() throws Exception
	{
		registry.registerService(SERVICE_URI);
		for (ServiceBean service: registry.getRegisteredServices()) {
			if (service.getURI().equals(SERVICE_URI))
				return;
		}
		fail("registered services did not contain service");
	}
}
