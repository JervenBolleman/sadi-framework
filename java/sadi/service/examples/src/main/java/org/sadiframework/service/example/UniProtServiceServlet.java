package org.sadiframework.service.example;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.service.AsynchronousServiceServlet;
import org.sadiframework.service.ServiceCall;
import org.sadiframework.utils.UniProtUtils;
import org.sadiframework.utils.uniprot.UniProtEntry;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Resource;

public abstract class UniProtServiceServlet extends AsynchronousServiceServlet
{
	private static final long serialVersionUID = 1L;
	private static final Logger log = LoggerFactory.getLogger(UniProtServiceServlet.class);
	
	@Override
	protected Model createOutputModel()
	{
		Model model = super.createOutputModel();
		model.setNsPrefix("sio", "http://semanticscience.org/resource/");
		model.setNsPrefix("lsrn", "http://purl.oclc.org/SADI/LSRN/");
		model.setNsPrefix("sadi", "http://sadiframework.org/ontologies/properties.owl#");
		return model;
	}

	@Override
	public int getInputBatchSize()
	{
		// override input batch size to match UniProtUtils.MAX_IDS_PER_REQUEST...
		return UniProtUtils.MAX_IDS_PER_REQUEST;
	}
	
	@Override
	protected void processInputBatch(ServiceCall call)
	{
		Collection<Resource> inputNodes = call.getInputNodes();
		Model outputModel = call.getOutputModel();
		Map<String, Resource> idToOutputNode = new HashMap<String, Resource>(inputNodes.size());
		for (Resource inputNode: inputNodes) {
			String id = UniProtUtils.getUniProtId(inputNode);
			idToOutputNode.put(id, outputModel.getResource(inputNode.getURI()));
		}
		Set<Entry<String, UniProtEntry>> entries = UniProtUtils.getUniProtEntries(idToOutputNode.keySet()).entrySet();
		log.debug(String.format("retrieved %d entries", entries.size()));
		for (Entry<String, UniProtEntry> entry: entries) {
			processInput(entry.getValue(), idToOutputNode.get(entry.getKey()));
		}
	}

	public abstract void processInput(UniProtEntry input, Resource output);
}
