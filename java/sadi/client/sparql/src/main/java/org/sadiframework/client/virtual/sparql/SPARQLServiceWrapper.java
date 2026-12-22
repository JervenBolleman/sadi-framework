package org.sadiframework.client.virtual.sparql;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.sadiframework.SADIException;
import org.sadiframework.beans.RestrictionBean;
import org.sadiframework.client.Config;
import org.sadiframework.client.Service;
import org.sadiframework.client.ServiceInvocationException;
import org.sadiframework.utils.LabelUtils;
import org.sadiframework.utils.OwlUtils;
import org.sadiframework.utils.SPARQLStringUtils;

import org.apache.jena.graph.Node;
import org.apache.jena.graph.Triple;
import org.apache.jena.ontology.OntClass;
import org.apache.jena.ontology.Restriction;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;

/**
 * A proxy object which exposes a SPARQL endpoint as a Service.
 * @author Ben Vandervalk
 */
public class SPARQLServiceWrapper implements Service
{
	private static final Logger log = LoggerFactory.getLogger(SPARQLServiceWrapper.class);

	protected static final String RESULTS_LIMIT_CONFIG_KEY = "sadi.sparql.resultsLimit";
	protected static final String BATCH_QUERIES_CONFIG_KEY = "share.sparql.batchQueries";
	protected long resultsLimit;
	protected boolean batchQueries;
	
	protected SPARQLEndpoint endpoint;
	protected SPARQLRegistry registry;
	protected boolean mapInputsToObjectPosition;
	
	public SPARQLServiceWrapper(SPARQLEndpoint endpoint, SPARQLRegistry registry) {
		this(endpoint, registry, false);
	}
	
	public SPARQLServiceWrapper(SPARQLEndpoint endpoint, SPARQLRegistry registry, boolean mapInputsToObjectPosition) 
	{
		setEndpoint(endpoint);
		setRegistry(registry);
		setMapInputsToObjectPosition(mapInputsToObjectPosition);

		setResultsLimit(Config.getConfiguration().getLong(RESULTS_LIMIT_CONFIG_KEY, SPARQLEndpoint.NO_RESULTS_LIMIT));
		setBatchQueries(Config.getConfiguration().getBoolean(BATCH_QUERIES_CONFIG_KEY, true));
	}
	
	@Override
	public int hashCode() {
		return (getURI() + ":" + String.valueOf(mapInputsToObjectPosition())).hashCode();
	}
	
	@Override
	public boolean equals(Object o) {
		if(o instanceof SPARQLServiceWrapper) {
			SPARQLServiceWrapper asService = (SPARQLServiceWrapper)o;
			return getURI().equals(asService.getURI()) && (mapInputsToObjectPosition() == asService.mapInputsToObjectPosition());
		}
		return false;
	}
	
	/* (non-Javadoc)
	 * @see org.sadiframework.ServiceDescription#getURI()
	 */
	@Override
	public String getURI()
	{
		return getEndpoint().getURI();
	}
	
	/* (non-Javadoc)
	 * @see org.sadiframework.ServiceDescription#getName()
	 */
	public String getName()
	{
		return getURI();
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.ServiceDescription#getDescription()
	 */
	public String getDescription()
	{
		return null;
	}
		
	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#getInputClass()
	 */
	public OntClass getInputClass()
	{
		return OwlUtils.OWL_Nothing;
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#getOutputClass()
	 */
	public OntClass getOutputClass()
	{
		return OwlUtils.OWL_Nothing;
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#invokeService(org.apache.jena.rdf.model.Resource)
	 */
	@Override
	public Model invokeService(Resource inputNode) throws ServiceInvocationException
	{
		return invokeService(Collections.singleton(inputNode));
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#invokeService(java.lang.Iterable)
	 */
	@Override
	public Model invokeService(Iterable<Resource> inputNodes) throws ServiceInvocationException
	{
		return invokeService(inputNodes.iterator());
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#invokeService(java.util.Iterator)
	 */
	@Override
	public Model invokeService(Iterator<Resource> inputNodes) throws ServiceInvocationException
	{
		return invokeServiceOnRDFNodes(inputNodes, ModelFactory.createDefaultModel());
	}

//	/* (non-Javadoc)
//	 * @see org.sadiframework.client.Service#invokeService(java.util.Collection, java.lang.String)
//	 */
//	public Collection<Triple> invokeService(Collection<Resource> inputNodes, String predicate) throws ServiceInvocationException
//	{
//		return invokeServiceOnRDFNodes(inputNodes, predicate);
//	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#isInputInstance(org.apache.jena.rdf.model.Resource)
	 */
	public boolean isInputInstance(Resource resource)
	{
		boolean matches = false;
		
		// we can't use blank nodes as input to a SPARQL endpoint
		if(resource.isAnon())
			return false;
		
		try {
			if(mapInputsToObjectPosition()) {
				matches = getRegistry().objectMatchesRegEx(getEndpoint().getURI(), resource.getURI());
			}
			else {
				matches = getRegistry().subjectMatchesRegEx(getEndpoint().getURI(), resource.getURI());
			}
		} catch(SADIException e) {
			throw new RuntimeException("error communicating with SPARQL registry: ", e);
		}

		return matches;
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#discoverInputInstances(org.apache.jena.rdf.model.Model)
	 */
	public Collection<Resource> discoverInputInstances(Model inputModel)
	{
		log.warn("discoverInputInstances not yet implemented");
		return new ArrayList<Resource>(0);
	}

	public long getResultsLimit() { return resultsLimit; }
	public void setResultsLimit(long limit) { resultsLimit = limit; }
	
	public boolean getBatchQueries() { return batchQueries; }
	public void setBatchQueries(boolean batchQueries) { this.batchQueries = batchQueries; }
	
	public SPARQLEndpoint getEndpoint() { return endpoint; }
	public void setEndpoint(SPARQLEndpoint endpoint) {	this.endpoint = endpoint;	}

	public SPARQLRegistry getRegistry() { return registry; }
	public void setRegistry(SPARQLRegistry registry) { this.registry = registry; }

	public boolean mapInputsToObjectPosition() { return mapInputsToObjectPosition; }
	public void setMapInputsToObjectPosition(boolean predicateInverted) { this.mapInputsToObjectPosition = predicateInverted; }


	
	protected Model invokeServiceOnRDFNode(RDFNode inputURIorLiteral, Model accum) throws ServiceInvocationException
	{
		try {
			Triple queryPattern = getTriplePatternRepresentingServiceInvocation(inputURIorLiteral);
			String query = SPARQLStringUtils.getConstructQueryString(Collections.singletonList(queryPattern), Collections.singletonList(queryPattern));
			// blank nodes should be okay if we're using a model...
//			return filterOutTriplesWithBlankNodes(getEndpoint().constructQuery(query, model));
			return getEndpoint().constructQuery(query, accum);
		} catch (IOException e) {
			throw new ServiceInvocationException(e.getMessage(),e);
		}
	}
	
	protected Model invokeServiceOnRDFNode(RDFNode inputURIorLiteral, String predicate, Model accum) throws ServiceInvocationException 
	{
		try {
			Triple queryPattern = getTriplePatternRepresentingServiceInvocation(inputURIorLiteral, predicate);
			String query = SPARQLStringUtils.getConstructQueryString(Collections.singletonList(queryPattern), Collections.singletonList(queryPattern));
			// blank nodes should be okay if we're using a model...
//			return filterOutTriplesWithBlankNodes(getEndpoint().constructQuery(query));
			return getEndpoint().constructQuery(query, accum);
		} catch (IOException e) {
			throw new ServiceInvocationException(e.getMessage());
		}
	}

	public Model invokeServiceOnRDFNodes(Iterator<? extends RDFNode> inputNodes, Model accum) throws ServiceInvocationException 
	{
		if(!getEndpoint().ping()) {
			throw new ServiceInvocationException("SPARQL endpoint not responding: " + getEndpoint());
		}

		while (inputNodes.hasNext()) {
			invokeServiceOnRDFNode(inputNodes.next(), accum);
		}
		// blank nodes should be okay if we're using a model...
//		return filterOutTriplesWithBlankNodes(triples);
		return accum;
	}

	public Model invokeServiceOnRDFNodes(Collection<? extends RDFNode> inputNodes, String predicate, Model accum) throws ServiceInvocationException 
	{
		if(inputNodes.size() > 1 && !getEndpoint().ping()) {
			throw new ServiceInvocationException("SPARQL endpoint not responding: " + getEndpoint());
		}
		
		for (RDFNode inputNode: inputNodes) {
			invokeServiceOnRDFNode(inputNode, predicate, accum);
		}
		// blank nodes should be okay if we're using a model...
//		return filterOutTriplesWithBlankNodes(triples);
		return accum;
	}
	
	@Override
	public String toString()
	{
		return getURI();
	}
	
	protected Triple getTriplePatternRepresentingServiceInvocation(RDFNode inputURIorLiteral) 
	{
		Triple triplePattern;
		Node var1 = NodeUtils.createVarOrURINode("?var1");
		Node var2 = NodeUtils.createVarOrURINode("?var2");

		if(mapInputsToObjectPosition()) {
			triplePattern = Triple.create(var1, var2, inputURIorLiteral.asNode());
		}
		else {
			if(inputURIorLiteral.isLiteral()) {
				throw new RuntimeException("used a triple pattern where the subject is a literal.");
			}
			triplePattern = Triple.create(inputURIorLiteral.asNode(), var1, var2);
		}
		return triplePattern;
	}

	protected Triple getTriplePatternRepresentingServiceInvocation(RDFNode inputURIorLiteral, String predicate) 
	{
		Triple triplePattern;
		Node var1 = NodeUtils.createVarOrURINode("?var1");
		Node p = NodeUtils.createVarOrURINode(predicate);

		if(mapInputsToObjectPosition()) {
			triplePattern = Triple.create(var1, p, inputURIorLiteral.asNode());
		}
		else {
			if(inputURIorLiteral.isLiteral()) {
				throw new RuntimeException("used a triple pattern where the subject is a literal.");
			}
			triplePattern = Triple.create(inputURIorLiteral.asNode(), p, var1);
		}
		return triplePattern;
	}
	
	protected String getConstructQuery(RDFNode inputURIorLiteral, String predicate) 
	{
		Triple triplePattern = getTriplePatternRepresentingServiceInvocation(inputURIorLiteral, predicate);
		return SPARQLStringUtils.getConstructQueryString(Collections.singletonList(triplePattern), Collections.singletonList(triplePattern));
	}
	
	protected String getConstructQuery(RDFNode inputURIorLiteral) 
	{
		Triple triplePattern = getTriplePatternRepresentingServiceInvocation(inputURIorLiteral);
		return SPARQLStringUtils.getConstructQueryString(Collections.singletonList(triplePattern), Collections.singletonList(triplePattern));
	}
	
	/**
	 * Return the input collection of triples, less any triples that reference blank nodes.
	 * This filtering is necessary because blank nodes cannot be reconciled across 
	 * distributed RDF data sources. Further, they cannot be used as inputs to 
	 * SADI services or SPARQL endpoints. 
	 * 
	 * @param triples
	 * @return the input collection of triples, with any triples that reference blank
	 * nodes removed.
	 */
	protected Collection<Triple> filterOutTriplesWithBlankNodes(Collection<Triple> triples) {
		
		Collection<Triple> filtered = new ArrayList<Triple>();
		for(Triple triple : triples) {
			if(triple.getSubject().isBlank() || triple.getPredicate().isBlank() || triple.getObject().isBlank()) {
				log.warn("omitting triple with blank node(s) from results: " + triple);
				continue;
			}
			filtered.add(triple);
		}
		return filtered;
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.ServiceDescription#getServiceProvider()
	 */
	@Override
	public String getServiceProvider()
	{
		return null;
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.ServiceDescription#getContactEmail()
	 */
	@Override
	public String getContactEmail()
	{
		return null;
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.ServiceDescription#isAuthoritative()
	 */
	@Override
	public boolean isAuthoritative()
	{
		return false;
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#getInputClassURI()
	 */
	@Override
	public String getInputClassURI()
	{
		return getInputClass().getURI();
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#getInputClassLabel()
	 */
	@Override
	public String getInputClassLabel()
	{
		return LabelUtils.getLabel(getInputClass());
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#getOutputClassURI()
	 */
	@Override
	public String getOutputClassURI()
	{
		return getOutputClass().getURI();
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#getOutputClassLabel()
	 */
	@Override
	public String getOutputClassLabel()
	{
		return LabelUtils.getLabel(getOutputClass());
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.ServiceDescription#getRestrictionBeans()
	 */
	@Override
	public Collection<RestrictionBean> getRestrictionBeans()
	{
		return Collections.emptyList();
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.ServiceDescription#getParameterClassURI()
	 */
	@Override
	public String getParameterClassURI()
	{
		return null;
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.ServiceDescription#getParameterClassLabel()
	 */
	@Override
	public String getParameterClassLabel()
	{
		return null;
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.client.Service#getRestrictions()
	 */
	@Override
	public Collection<Restriction> getRestrictions() throws SADIException
	{
		return Collections.emptyList();
	}
}
