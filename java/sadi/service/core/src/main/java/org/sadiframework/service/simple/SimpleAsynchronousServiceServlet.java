package org.sadiframework.service.simple;

import org.sadiframework.service.AsynchronousServiceServlet;

import org.apache.jena.rdf.model.Resource;

/**
 * @author Luke McCarthy
 */
public abstract class SimpleAsynchronousServiceServlet extends AsynchronousServiceServlet
{
	private static final long serialVersionUID = 1L;

	/* (non-Javadoc)
	 * @see org.sadiframework.service.AsynchronousServiceServlet#processInput(org.apache.jena.rdf.model.Resource, org.apache.jena.rdf.model.Resource)
	 */
	@Override
	public abstract void processInput(Resource input, Resource output);
}
