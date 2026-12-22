package org.sadiframework.service.example;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.service.annotations.ContactEmail;
import org.sadiframework.service.annotations.TestCase;
import org.sadiframework.service.annotations.TestCases;
import org.sadiframework.utils.KeggUtils;
import org.sadiframework.utils.LSRNUtils;
import org.sadiframework.utils.XrefUtils;
import org.sadiframework.vocab.LSRN;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.OWL;

@ContactEmail("info@sadiframework.org")
@TestCases(
		@TestCase(
				input = "http://sadiframework.org/examples/t/keggGene2GeneXrefs.input.1.rdf",
				output = "http://sadiframework.org/examples/t/keggGene2GeneXrefs.output.1.rdf"
		)
)
public class KeggGene2GeneXrefsServiceServlet extends KeggServiceServlet
{
	private static final long serialVersionUID = 1L;
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(KeggGene2GeneXrefsServiceServlet.class);

	// Note: This list is not comprehensive. KEGG has a separate record for a gene
	// in each species, and it covers hundreds of different species.

	protected static final Map<String, BiFunction<Model, String, Resource>> KEGG_XREF_TO_RESOURCE;
	static {
		Map<String, BiFunction<Model, String, Resource>> map = new HashMap<String, BiFunction<Model, String, Resource>>();
		map.put("DictyBase", XrefUtils::getDictyBaseResource);
		// EcoGene: UniProt stopped tracking this cross-reference around 2018
		// and no working native URL exists for it anymore; omitted, same as
		// the WormBase case below.
		map.put("Ensembl", XrefUtils::getEnsemblResource);
		map.put("FlyBase", XrefUtils::getFlybaseResource);
		map.put("HGNC", XrefUtils::getHgncResource);
		map.put("MGI", XrefUtils::getMgiResource);
		map.put("NCBI-GeneID", XrefUtils::getEntrezGeneResource);
		map.put("OMIM", XrefUtils::getOmimResource);
		map.put("RGD", XrefUtils::getRgdResource);
		map.put("SGD", XrefUtils::getSgdResource);

		// TODO:
		//
		// => In LSRN: IDs for WormBase prefix are like WormBase:R13H7
		// => In KEGG: IDs for WormBase prefix are like WormBase:WBGene00001686
		//
		// To fix, add a new LSRN namespace called WormBase_GeneID and map to that instead.
		//
		//map.put("WormBase", LSRN.WormBase);

		map.put("ZFIN", XrefUtils::getZfinResource);
		KEGG_XREF_TO_RESOURCE = Collections.unmodifiableMap(map);
	}

	@Override
	protected Resource getInputLSRNIdentifierType() {
		return LSRNUtils.getIdentifierClass(LSRN.Namespace.KEGG_GENE);
	}

	@Override
	protected void processInput(String keggGeneId, String keggGeneRecord, Resource output)
	{
		Map<String,List<String>> xrefs = KeggUtils.getCrossReferences(keggGeneRecord);

		for (String xref : KEGG_XREF_TO_RESOURCE.keySet()) {
			if (xrefs.containsKey(xref)) {
				for(String id : xrefs.get(xref)) {
					BiFunction<Model, String, Resource> builder = KEGG_XREF_TO_RESOURCE.get(xref);
					Resource geneRecordNode = builder.apply(output.getModel(), id);
					output.addProperty(OWL.sameAs, geneRecordNode);
				}
			}
		}

	}

}
