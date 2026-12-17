package org.sadiframework.client.virtual.sparql;

import org.apache.jena.graph.Node;
import org.apache.jena.graph.NodeFactory;

/**
 * Replaces the handful of Jena graph.test.NodeCreateUtils.create(String) calls
 * this package used to make; that class was always a Jena-internal test
 * helper, and modern Jena no longer ships it at all. This package only ever
 * used it to create variable nodes from a "?name" spec, or URI nodes
 * otherwise, so that's all this reimplements.
 */
class NodeUtils
{
	static Node createVarOrURINode(String spec)
	{
		return spec.startsWith("?") ? NodeFactory.createVariable(spec.substring(1)) : NodeFactory.createURI(spec);
	}
}
