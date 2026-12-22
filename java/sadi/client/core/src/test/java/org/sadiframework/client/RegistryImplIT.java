package org.sadiframework.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.apache.commons.lang3.time.StopWatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.client.Registry;
import org.sadiframework.client.RegistryImpl;
import org.sadiframework.client.Service;
import org.sadiframework.client.ServiceInputPair;
import org.sadiframework.client.ServiceStatus;
import org.sadiframework.utils.QueryExecutorFactory;
import org.sadiframework.utils.QueryExecutorFactory.JenaModelQueryExecutor;


import org.apache.jena.ontology.OntClass;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.riot.system.streammgr.StreamManager;

public class RegistryImplIT
{
	private static final Logger log = LoggerFactory.getLogger(RegistryImplIT.class);
	
	private static final String SERVICE_URI = "http://sadiframework.org/examples/linear";
	private static final String SERVICE_PREDICATE = "http://sadiframework.org/examples/regression.owl#hasRegressionModel";
	private static final String DIRECT_INPUT_INSTANCE = "http://sadiframework.org/examples/input/regressionDirect";
	private static final String INFERRED_INPUT_INSTANCE = "http://sadiframework.org/examples/input/regressionInferred";
	private static final String CONNECTED_CLASS = "http://sadiframework.org/examples/regression.owl#RegressionModel";
	
	private static Registry registry;
	private static Model inputModel;
	
	StopWatch timer;
	
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		StreamManager.get().locationMapper().addAltEntry(
				"http://sadiframework.org/examples/regression.owl",
				RegistryImplIT.class.getResource("/regression.owl").toExternalForm());

		/* the registry used to be backed by a live SPARQL endpoint
		 * (biordf.net), long dead; load the same test data locally instead */
		JenaModelQueryExecutor backend = (JenaModelQueryExecutor)QueryExecutorFactory.createJenaModelQueryExecutor();
		backend.getModel().read(RegistryImplIT.class.getResourceAsStream("registry-test-data.rdf"), "");
		registry = new RegistryImpl(backend);

		inputModel = ModelFactory.createDefaultModel();
		inputModel.read( RegistryImplIT.class.getResourceAsStream("regression-input.rdf"), "");
	}
	
	@BeforeEach
	public void setUp() throws Exception
	{
		timer = new StopWatch();
		timer.start();
	}

	@AfterEach
	public void tearDown() throws Exception
	{
		timer.stop();
		log.info(String.format("test finished in %dms.", timer.getTime()));
	}
	
	@Test
	public void testGetService() throws Exception
	{
		assertNotNull(registry.getService(SERVICE_URI), String.format("failed to find service %s", SERVICE_URI));
	}
	
	@Test
	public void testGetAllServices() throws Exception
	{
		assertFalse(registry.getAllServices().isEmpty(), "no services found in registry");
	}
	
	@Test
	public void testGetAllServicesIntInt() throws Exception
	{
		Set<String> seen = new HashSet<String>();
		int limit=1, offset=0, servicesReturned=0;
		do {
			offset += servicesReturned;
			Collection<Service> services = ((RegistryImpl)registry).getAllServices(limit, offset);
			servicesReturned = services.size();
			log.debug(String.format("found %d services", servicesReturned));
			for (Service service: services) {
				if (seen.contains(service.getURI()))
					fail(String.format("saw %s twice", service));
				else
					seen.add(service.getURI());
			}
		} while (servicesReturned == limit);
	}
	
	@Test
	public void testGetServiceStatus() throws Exception
	{
		assertEquals(ServiceStatus.OK, registry.getServiceStatus(SERVICE_URI), "no service status in registry");
	}

	@Test
	public void testFindServicesByAttachedProperty() throws Exception
	{
		assertTrue(serviceCollectionContains(registry.findServicesByAttachedProperty(ResourceFactory.createProperty(SERVICE_PREDICATE)), SERVICE_URI), String.format("failed to find service %s matching predicate %s", SERVICE_URI, SERVICE_PREDICATE));
	}
	
	@Test
	public void testFindServicesByInputClass() throws Exception
	{
		OntClass inputClass = registry.getService(SERVICE_URI).getInputClass();
		assertTrue(serviceCollectionContains(registry.findServicesByInputClass(inputClass), SERVICE_URI), String.format("failed to find service %s matching input class %s", SERVICE_URI, inputClass));
	}
	
//	@Test
//	public void testFindServicesByOutputClass() throws Exception
//	{
//		OntClass outputClass = registry.getService(SERVICE_URI).getOutputClass();
//		assertTrue(//				serviceCollectionContains(registry.findServicesByOutputClass(outputClass), SERVICE_URI), String.format("failed to find service %s matching output class %s", SERVICE_URI, outputClass));
//	}
	
	@Test
	public void testFindServicesByConnectedClass() throws Exception
	{
		OntClass connectedClass = registry.getService(SERVICE_URI).getOutputClass().getOntModel().getOntClass(CONNECTED_CLASS);
		assertTrue(serviceCollectionContains(registry.findServicesByConnectedClass(connectedClass), SERVICE_URI), String.format("failed to find service %s matching connected class %s", SERVICE_URI, connectedClass));
	}
	
	@Test
	public void testDiscoverServicesResource() throws Exception
	{
		assertTrue(serviceCollectionContains(registry.discoverServices(inputModel.getResource(DIRECT_INPUT_INSTANCE)), SERVICE_URI), String.format("failed to find service %s from input %s", SERVICE_URI, DIRECT_INPUT_INSTANCE));
		assertTrue(serviceCollectionContains(registry.discoverServices(inputModel.getResource(INFERRED_INPUT_INSTANCE)), SERVICE_URI), String.format("failed to find service %s from input %s", SERVICE_URI, INFERRED_INPUT_INSTANCE));
	}

	@Test
	public void testDiscoverServicesModel() throws Exception
	{
		Collection<? extends ServiceInputPair> pairs = registry.discoverServices(inputModel);
		assertTrue(serviceInputPairCollectionContains(pairs, SERVICE_URI, DIRECT_INPUT_INSTANCE), "failed to find direct service input pair");
		assertTrue(serviceInputPairCollectionContains(pairs, SERVICE_URI, INFERRED_INPUT_INSTANCE), "failed to find inferred service input pair");
	}

	@Test
	@SuppressWarnings("deprecation")
	public void testFindPredicatesBySubject() throws Exception
	{
		Collection<String> predicates;
		predicates = registry.findPredicatesBySubject(inputModel.getResource(DIRECT_INPUT_INSTANCE));
		assertTrue(predicates.contains(SERVICE_PREDICATE), "failed to find predicate for direct input");
		predicates = registry.findPredicatesBySubject(inputModel.getResource(INFERRED_INPUT_INSTANCE));
		assertTrue(predicates.contains(SERVICE_PREDICATE), "failed to find predicate for inferred input");
	}
	
//	public void testFindServicesByAttachedPropertyLabel() throws Exception
//	{
//		((RegistryImpl)registry).findServicesByAttachedPropertyLabel("`");
//	}
	
	private boolean serviceCollectionContains(Collection<? extends Service> services, String serviceUri)
	{
		for (Service service: services)
			if (service.getURI().equals(serviceUri))
				return true;
		
		return false;
	}
	
	private boolean serviceInputPairCollectionContains(Collection<? extends ServiceInputPair> pairs, String serviceUri, String inputUri)
	{
		for (ServiceInputPair pair: pairs)
			if (pair.getService().getURI().equals(serviceUri)) {
				for (Resource r: pair.getInput())
					if (r.getURI().equals(inputUri))
						return true;
			}
		
		return false;
	}
}
