package org.sadiframework.utils.graph;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.client.virtual.sparql.SPARQLEndpoint;
import org.sadiframework.utils.RdfUtils;
import org.sadiframework.utils.SPARQLStringUtils;
import org.sadiframework.utils.graph.OpenGraphIterator.NodeVisitationConstraintBase;

import org.apache.jena.graph.Node;
import org.apache.jena.graph.NodeFactory;
import org.apache.jena.graph.Triple;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.vocabulary.RDF;

/**
 * When traversing a SPARQL endpoint, avoid visiting nodes with
 * the same rdf:type more than once.
 */
public class RDFTypeConstraint extends NodeVisitationConstraintBase<Resource> 
{
	protected final static Logger log = LoggerFactory.getLogger(RDFTypeConstraint.class);
	
	protected SPARQLEndpoint endpoint;
	protected Set<Resource> visitedTypes = new HashSet<Resource>();
	
	public RDFTypeConstraint(SPARQLEndpoint endpoint) {
		setEndpoint(endpoint);
	}
	
	@Override
	public boolean isVisitable(Resource node) 
	{
		boolean foundUnvisitedType = false;
		for(Resource type : getTypes(node)) {
			if(!typeIsVisited(type)) {
				log.trace("encountered unvisited rdf:type " + type.getURI());
				foundUnvisitedType = true;
			}
		}
		
		if(!foundUnvisitedType) {
			log.trace("skipping node " + node.getURI() + ", all rdf:types have already been visited");
		}
		return foundUnvisitedType;
	}
	
	@Override
	public void visit(Resource node) {
		for(Resource type : getTypes(node)) {
			setTypeAsVisited(type);
		}
	}

	protected Set<Resource> getTypes(Resource node) {

		Set<Resource> types = new HashSet<Resource>();

		try {
			Triple queryPattern = Triple.create(node.asNode(), RDF.type.asNode(), NodeFactory.createVariable("type"));
			String query = SPARQLStringUtils.getConstructQueryString(Collections.singletonList(queryPattern), Collections.singletonList(queryPattern));
			Model constructResult = ModelFactory.createDefaultModel();
			getEndpoint().constructQuery(query, constructResult);
			Collection<Triple> triples = RdfUtils.modelToTriples(constructResult);
			
			for(Triple triple : triples) {
				Node o = triple.getObject();
				if(o.isURI()) {
					types.add(ResourceFactory.createResource(o.getURI()));
				}
			}
		} catch(RuntimeException e) {
			throw e;
		} catch(Exception e) {
			throw new RuntimeException(e);
		}
		
		return types;
	}
	
	protected SPARQLEndpoint getEndpoint() {
		return endpoint;
	}

	protected void setEndpoint(SPARQLEndpoint endpoint) {
		this.endpoint = endpoint;
	}
	
	protected boolean typeIsVisited(Resource type) {
		return visitedTypes.contains(type);
	}
	
	public void setTypeAsVisited(Resource type) {
		visitedTypes.add(type);
	}
}