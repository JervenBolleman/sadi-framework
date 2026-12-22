package org.sadiframework.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.apache.jena.rdf.model.RDFErrorHandler;
import org.apache.jena.shared.JenaException;

public class QueryableErrorHandler implements RDFErrorHandler
{
	private static final Logger log = LoggerFactory.getLogger(QueryableErrorHandler.class);
	
	private Exception lastError;
	private Exception lastWarning;
	
	public QueryableErrorHandler()
	{
	}

	public boolean hasLastError()
	{
		return lastError != null;
	}

	public Exception getLastError()
	{
		return lastError;
	}

	public boolean hasLastWarning()
	{
		return lastWarning != null;
	}

	public Exception getLastWarning()
	{
		return lastWarning;
	}

	public void clear()
	{
		lastError = null;
		lastWarning = null;
	}
	
	public void throwAndClear() throws Exception
	{
		Exception error = getLastError();
		clear();
		throw error;
	}
	
	/* (non-Javadoc)
	 * @see org.apache.jena.rdf.model.RDFErrorHandler#warning(java.lang.Exception)
	 */
	@Override
	public void warning(Exception e)
	{
		/* this warning comes up whenever Jena encounters an RDF document
		 * that links to an XSL stylesheet; it's annoying.
		 */
		if (e.getMessage().endsWith("A processing instruction is in RDF content. No processing was done."))
			return;
		
		log.warn(e.getMessage(), e);
		lastWarning = e;
	}
	
	/* (non-Javadoc)
	 * @see org.apache.jena.rdf.model.RDFErrorHandler#error(java.lang.Exception)
	 */
	@Override
	public void error(Exception e)
	{
		log.error(e.getMessage(), e);
		lastError = e;
	}

	/* (non-Javadoc)
	 * @see org.apache.jena.rdf.model.RDFErrorHandler#fatalError(java.lang.Exception)
	 */
	@Override
	public void fatalError(Exception e)
	{
		throw e instanceof RuntimeException ?
				(RuntimeException) e : new JenaException( e );
	}
}