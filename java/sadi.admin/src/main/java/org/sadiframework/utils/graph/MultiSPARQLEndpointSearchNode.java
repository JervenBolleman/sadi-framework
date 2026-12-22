package org.sadiframework.utils.graph;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.sadiframework.client.ServiceStatus;
import org.sadiframework.client.virtual.sparql.SPARQLEndpoint;
import org.sadiframework.client.virtual.sparql.SPARQLRegistry;
import org.sadiframework.utils.RdfUtils;
import org.sadiframework.utils.SPARQLStringUtils;

import org.apache.jena.graph.Node;
import org.apache.jena.graph.NodeFactory;
import org.apache.jena.graph.Triple;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;

public class MultiSPARQLEndpointSearchNode extends SearchNode<Triple> {

	public static final Logger log = LoggerFactory.getLogger(MultiSPARQLEndpointSearchNode.class);
	protected SPARQLRegistry registry;
	
	public MultiSPARQLEndpointSearchNode(SPARQLRegistry registry, Triple triple) {
		super(triple);
		setRegistry(registry);
	}
	
	protected SPARQLRegistry getRegistry() {
		return registry;
	}

	protected void setRegistry(SPARQLRegistry registry) {
		this.registry = registry;
	}

	@Override
	public Set<SearchNode<Triple>> getSuccessors() {

		Set<SearchNode<Triple>> successors = new HashSet<SearchNode<Triple>>();

		if(getNode().getObject().isLiteral() || getNode().getObject().isBlank()) {
			return successors;
		}

		try {
			
			Collection<Triple> triples = new ArrayList<Triple>();

			Node s = getNode().getObject();
			
			Triple queryPattern = Triple.create(s, NodeFactory.createVariable("p"), NodeFactory.createVariable("o"));
			String query = SPARQLStringUtils.getConstructQueryString(Collections.singletonList(queryPattern), Collections.singletonList(queryPattern));

			for(SPARQLEndpoint endpoint : getRegistry().getAllSPARQLEndpoints()) {
				if(getRegistry().getServiceStatus(endpoint.getURI()) == ServiceStatus.DEAD) {
					continue;
				}
				if(getRegistry().subjectMatchesRegEx(endpoint.getURI(), s.getURI())) {
					try {
						Model constructResult = ModelFactory.createDefaultModel();
						endpoint.constructQuery(query, constructResult);
						triples.addAll(RdfUtils.modelToTriples(constructResult));
					} catch(IOException e) {
						log.trace("failed to query endpoint " + endpoint, e);
					}
				}
			}
			
			for(Triple triple : triples) {
				successors.add(new MultiSPARQLEndpointSearchNode(getRegistry(), triple));
			}
			
		} catch(RuntimeException e) {
			throw e;
		} catch(Exception e) {
			throw new RuntimeException(e);
		}
		
		return successors;
	}

}
