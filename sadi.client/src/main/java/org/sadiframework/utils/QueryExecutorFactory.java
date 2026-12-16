package org.sadiframework.utils;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.configuration2.Configuration;
import org.sadiframework.SADIException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.apache.jena.query.QueryExecution;
import org.apache.jena.query.QueryExecutionFactory;
import org.apache.jena.query.QueryFactory;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.riot.RDFDataMgr;
import org.apache.jena.riot.RDFFormat;
import org.apache.jena.update.UpdateAction;
import org.apache.jena.update.UpdateFactory;
import org.apache.jena.update.UpdateRequest;

/**
 * @author Luke McCarthy
 */
public class QueryExecutorFactory
{
	private static final Logger log = LoggerFactory.getLogger(QueryExecutorFactory.class);
	
	protected static final String SPARQL_ENDPOINT_KEY = "endpoint";
	protected static final String SPARQL_GRAPH_KEY = "graph";
	protected static final String FILE_KEY = "file";
	
	/**
	 * 
	 * @param config
	 * @return
	 */
	public static QueryExecutor createQueryExecutor(Configuration config)
	{
		String endpointURL = config.getString(SPARQL_ENDPOINT_KEY);
		String graphName = config.getString(SPARQL_GRAPH_KEY);
		String file = config.getString(FILE_KEY);
		if (endpointURL != null) {
			if (log.isDebugEnabled())
				log.debug(String.format("creating Virtuoso-backed registry model from %s(%s)", endpointURL, graphName));
			return QueryExecutorFactory.createSPARQLEndpointQueryExecutor(endpointURL, graphName);
		} else if (file != null) {
			if (log.isDebugEnabled())
				log.debug(String.format("creating file-backed registry model from %s", file));
			return QueryExecutorFactory.createFileModelQueryExecutor(file);
		} else {
			if (log.isDebugEnabled())
				log.warn("no configuration found; creating transient registry model");
			return QueryExecutorFactory.createJenaModelQueryExecutor();
		}
	}
	
	/**
	 * 
	 * @return
	 */
	public static QueryExecutor createJenaModelQueryExecutor()
	{
		return new JenaModelQueryExecutor(null);
	}

	/**
	 *
	 * @param path the path to the file containing the registry RDF
	 * @return
	 */
	public static QueryExecutor createFileModelQueryExecutor(String path)
	{
		File registryFile = new File(path);
		File parentDirectory = registryFile.getParentFile();
		if (parentDirectory == null)
			parentDirectory = new File(".");
		if (!parentDirectory.isDirectory())
			parentDirectory.mkdirs();

		return new JenaModelQueryExecutor(registryFile);
	}

	/**
	 * 
	 * @param endpointURL the URL of the SPARQL endpoint
	 * @return
	 */
	public static QueryExecutor createSPARQLEndpointQueryExecutor(String endpointURL)
	{
		return createSPARQLEndpointQueryExecutor(endpointURL, null);
	}
	
	/**
	 * 
	 * @param endpointURL the URL of the SPARQL endpoint
	 * @param graphName the name of a graph, or null
	 * @return
	 */
	public static QueryExecutor createSPARQLEndpointQueryExecutor(String endpointURL, String graphName)
	{
		return new SPARQLEndpointQueryExecutor(endpointURL, graphName);
	}
	
	protected static List<Map<String, String>> convertResults(ResultSet resultSet)
	{
		List<Map<String, String>> ourBindings = new ArrayList<Map<String, String>>();
		while (resultSet.hasNext()) {
			QuerySolution binding = resultSet.next();
			Map<String, String> ourBinding = new HashMap<String, String>();
			for (Iterator<String> i = binding.varNames(); i.hasNext(); ) {
				String variable = i.next();
				ourBinding.put(variable, RdfUtils.getPlainString(binding.get(variable).asNode()));
			}
			ourBindings.add(ourBinding);
		}
		return ourBindings;
	}
	
	/**
	 * A QueryExecutor backed by either a single RDF file (if constructed with
	 * a non-null File) or a transient in-memory model (if constructed with
	 * null). Jena's old ModelMaker abstraction, which this class used to be
	 * built on, was removed years ago, along with the RDB (JDBC-backed)
	 * model implementation it also supported; there's no replacement for the
	 * latter, so JDBC-backed registries are no longer supported here.
	 */
	public static class JenaModelQueryExecutor implements QueryExecutor, UpdateQueryExecutor
	{
		private final File file;
		private Model transientModel;

		public JenaModelQueryExecutor(File file)
		{
			this.file = file;
		}

		public Model getModel()
		{
			if (file != null) {
				Model model = ModelFactory.createDefaultModel();
				if (file.isFile())
					RDFDataMgr.read(model, file.getAbsolutePath());
				return model;
			} else {
				if (transientModel == null)
					transientModel = ModelFactory.createDefaultModel();
				return transientModel;
			}
		}

		private void writeToFile(Model model) throws SADIException
		{
			if (file == null)
				return;
			try (java.io.OutputStream out = new java.io.FileOutputStream(file)) {
				RDFDataMgr.write(out, model, RDFFormat.RDFXML_PRETTY);
			} catch (java.io.IOException e) {
				throw new SADIException(String.format("error writing registry model to %s", file), e);
			}
		}

		/* (non-Javadoc)
		 * @see org.sadiframework.utils.QueryExecutor#executeQuery(java.lang.String)
		 */
		@Override
		public List<Map<String, String>> executeQuery(String query) throws SADIException
		{
			Model model = getModel(); // refresh model (important for files...)
			try {
				QueryExecution qe = QueryExecutionFactory.create(query, model);
				try {
					ResultSet resultSet = qe.execSelect();
					return convertResults(resultSet);
				} finally {
					qe.close();
				}
			} catch (RuntimeException e) { // probably JenaException...
				throw new SADIException(e.getMessage(), e);
			}
		}

		/* (non-Javadoc)
		 * @see org.sadiframework.utils.QueryExecutor#executeConstructQuery(java.lang.String)
		 */
		@Override
		public Model executeConstructQuery(String query) throws SADIException
		{
			Model model = getModel(); // refresh model (important for files...)
			try {
				QueryExecution qe = QueryExecutionFactory.create(query, model);
				try {
					return qe.execConstruct();
				} finally {
					qe.close();
				}
			} catch (RuntimeException e) { // probably JenaException...
				throw new SADIException(e.getMessage(), e);
			}
		}

		/* (non-Javadoc)
		 * @see org.sadiframework.utils.UpdateQueryExecutor#executeUpdateQuery(java.lang.String)
		 */
		@Override
		public void executeUpdateQuery(String query) throws SADIException
		{
			Model model = getModel(); // refresh model (important for files...)
			try {
				UpdateRequest request = UpdateFactory.create(query);
				UpdateAction.execute(request, model);
				writeToFile(model);
			} catch (RuntimeException e) { // probably JenaException...
				throw new SADIException(e.getMessage(), e);
			}
		}

		/* (non-Javadoc)
		 * @see java.lang.Object#toString()
		 */
		@Override
		public String toString()
		{
			return file != null ? String.format("file(%s)", file) : "transient";
		}
	}
	
	/* TODO implement SPARQL UPDATE and authentication on SPARQLEndpointQueryExecutor...
	 */
	public static class SPARQLEndpointQueryExecutor implements QueryExecutor
	{
		protected String endpointURL;
		protected String graphName;
		
		public SPARQLEndpointQueryExecutor(String endpointURL, String graphName)
		{
			this.endpointURL = endpointURL;
			this.graphName = graphName;
		}
		
		/* (non-Javadoc)
		 * @see org.sadiframework.utils.QueryExecutor#executeQuery(java.lang.String)
		 */
		@Override
		public List<Map<String, String>> executeQuery(String query) throws SADIException
		{
			QueryExecution qe = buildServiceQueryExecution(query);
			try {
				ResultSet resultSet = qe.execSelect();
				return convertResults(resultSet);
			} catch (Exception e) {
				log.error("error executing query", e);
				throw new SADIException(e.getMessage(), e);
			} finally {
				qe.close();
			}
		}

		/* (non-Javadoc)
		 * @see org.sadiframework.utils.QueryExecutor#executeConstructQuery(java.lang.String)
		 */
		@Override
		public Model executeConstructQuery(String query) throws SADIException
		{
			QueryExecution qe = buildServiceQueryExecution(query);
			try {
				return qe.execConstruct();
			} catch (Exception e) {
				log.error("error executing query", e);
				throw new SADIException(e.getMessage(), e);
			} finally {
				qe.close();
			}
		}

		private QueryExecution buildServiceQueryExecution(String queryString)
		{
			org.apache.jena.query.Query query = QueryFactory.create(queryString);
			return graphName != null ?
					QueryExecution.service(endpointURL).query(query).addDefaultGraphURI(graphName).build() :
					QueryExecution.service(endpointURL).query(query).build();
		}
		
		/* (non-Javadoc)
		 * @see java.lang.Object#toString()
		 */
		@Override
		public String toString()
		{
			return String.format("%s(%s)", endpointURL, graphName);
		}
	}
}
