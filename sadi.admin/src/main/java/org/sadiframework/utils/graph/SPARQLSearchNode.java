/**
 * 
 */
package org.sadiframework.utils.graph;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.sadiframework.client.virtual.sparql.SPARQLEndpoint;
import org.sadiframework.utils.RdfUtils;
import org.sadiframework.utils.SPARQLStringUtils;

import org.apache.jena.graph.Node;
import org.apache.jena.graph.Triple;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;

public class SPARQLSearchNode extends SearchNode<Resource> {

	protected SPARQLEndpoint endpoint;
	
	public SPARQLSearchNode(SPARQLEndpoint endpoint, Resource node) {
		super(node);
		setEndpoint(endpoint);
	}
	
	@Override
	public Set<SearchNode<Resource>> getSuccessors() {
		
		Set<SearchNode<Resource>> successors = new HashSet<SearchNode<Resource>>();
		try {
			String query = "CONSTRUCT { %u% ?p ?o } WHERE { %u% ?p ?o }";
			query = SPARQLStringUtils.strFromTemplate(query, getNode().getURI(), getNode().getURI());
			Model constructResult = ModelFactory.createDefaultModel();
			getEndpoint().constructQuery(query, constructResult);
			Collection<Triple> triples = RdfUtils.modelToTriples(constructResult);
			for(Triple triple : triples) {
				Node o = triple.getObject();
				if(o.isURI()) {
					Resource successor = ResourceFactory.createResource(o.getURI());
					successors.add(new SPARQLSearchNode(getEndpoint(), successor));
				}
			}
		} catch(RuntimeException e) {
			throw e;
		} catch(Exception e) {
			throw new RuntimeException(e);
		}
		
		return successors;
	}

	public SPARQLEndpoint getEndpoint() {
		return endpoint;
	}

	public void setEndpoint(SPARQLEndpoint endpoint) {
		this.endpoint = endpoint;
	}
}