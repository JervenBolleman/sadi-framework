package org.sadiframework.utils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

import org.sadiframework.vocab.LSRN;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Resource;

/**
 * Builds canonical, native (non-LSRN) URIs for the external database
 * cross-references used throughout this module, mirroring the pattern
 * established by {@link UniProtUtils#getUniProtResource(Model, String)}.
 * Every URI template here is verified against either the database's own
 * site or against UniProt's own RDF representation of its cross-references
 * (UniProt operates purl.uniprot.org as a PURL resolver for the external
 * databases it cross-references, not just for its own accessions).
 */
public class XrefUtils
{
	public static String getEnsemblUri(String id) { return "http://rdf.ebi.ac.uk/resource/ensembl/" + id; }
	public static Resource getEnsemblResource(Model model, String id) { return model.createResource(getEnsemblUri(id)); }

	public static String getFlybaseUri(String id) { return "http://purl.uniprot.org/flybase/" + id; }
	public static Resource getFlybaseResource(Model model, String id) { return model.createResource(getFlybaseUri(id)); }

	public static String getEntrezGeneUri(String id) { return "http://purl.uniprot.org/geneid/" + id; }
	public static Resource getEntrezGeneResource(Model model, String id) { return model.createResource(getEntrezGeneUri(id)); }

	public static String getHgncUri(String id) { return "http://purl.uniprot.org/hgnc/" + id; }
	public static Resource getHgncResource(Model model, String id) { return model.createResource(getHgncUri(id)); }

	public static String getMgiUri(String id) { return "http://purl.uniprot.org/mgi/" + id; }
	public static Resource getMgiResource(Model model, String id) { return model.createResource(getMgiUri(id)); }

	public static String getRgdUri(String id) { return "http://purl.uniprot.org/rgd/" + id; }
	public static Resource getRgdResource(Model model, String id) { return model.createResource(getRgdUri(id)); }

	public static String getSgdUri(String id) { return "http://purl.uniprot.org/sgd/" + id; }
	public static Resource getSgdResource(Model model, String id) { return model.createResource(getSgdUri(id)); }

	public static String getZfinUri(String id) { return "http://purl.uniprot.org/zfin/" + id; }
	public static Resource getZfinResource(Model model, String id) { return model.createResource(getZfinUri(id)); }

	public static String getPdbUri(String id) { return "http://rdf.wwpdb.org/pdb/" + id; }
	public static Resource getPdbResource(Model model, String id) { return model.createResource(getPdbUri(id)); }

	public static String getPrositeUri(String id) { return "https://purl.expasy.org/prosite/signature/" + id; }
	public static Resource getPrositeResource(Model model, String id) { return model.createResource(getPrositeUri(id)); }

	public static String getOmimUri(String id) { return "http://purl.uniprot.org/mim/" + id; }
	public static Resource getOmimResource(Model model, String id) { return model.createResource(getOmimUri(id)); }

	public static String getGoUri(String id) { return "http://purl.obolibrary.org/obo/GO_" + id; }
	public static Resource getGoResource(Model model, String id) { return model.createResource(getGoUri(id)); }

	public static String getPubmedUri(String id) { return "http://purl.uniprot.org/pubmed/" + id; }
	public static Resource getPubmedResource(Model model, String id) { return model.createResource(getPubmedUri(id)); }

	public static String getTaxonUri(String id) { return "http://purl.uniprot.org/taxonomy/" + id; }
	public static Resource getTaxonResource(Model model, String id) { return model.createResource(getTaxonUri(id)); }

	public static String getDictyBaseUri(String id) { return "http://purl.uniprot.org/dictybase/" + id; }
	public static Resource getDictyBaseResource(Model model, String id) { return model.createResource(getDictyBaseUri(id)); }

	/** id keeps its KEGG organism/entry prefix as-is, e.g. "hsa:7157". */
	public static String getKeggGeneUri(String id) { return "http://purl.uniprot.org/kegg/" + id; }
	public static Resource getKeggGeneResource(Model model, String id) { return model.createResource(getKeggGeneUri(id)); }

	/* KEGG pathways and compounds aren't things UniProt cross-references, so
	 * they use KEGG's own entry page rather than a purl.uniprot.org URI. */
	public static String getKeggPathwayUri(String id) { return "https://www.kegg.jp/entry/" + id; }
	public static Resource getKeggPathwayResource(Model model, String id) { return model.createResource(getKeggPathwayUri(id)); }

	public static String getKeggCompoundUri(String id) { return "https://www.kegg.jp/entry/" + id; }
	public static Resource getKeggCompoundResource(Model model, String id) { return model.createResource(getKeggCompoundUri(id)); }

	public static String getPubChemSubstanceUri(String id) { return "https://pubchem.ncbi.nlm.nih.gov/substance/" + id; }
	public static Resource getPubChemSubstanceResource(Model model, String id) { return model.createResource(getPubChemSubstanceUri(id)); }

	/**
	 * Dispatch table for servlets that mint one of several namespaces
	 * generically, keyed by the same {@link LSRN.Namespace} string
	 * constants used to look up LSRN types. EcoGene is deliberately absent:
	 * UniProt stopped tracking it as a cross-reference around 2018 and no
	 * working native URL exists (same situation as WormBase, which was
	 * never implemented here for a similar reason).
	 */
	public static final Map<String, BiFunction<Model, String, Resource>> NAMESPACE_TO_RESOURCE;
	static {
		Map<String, BiFunction<Model, String, Resource>> map = new HashMap<String, BiFunction<Model, String, Resource>>();
		map.put(LSRN.Namespace.ENSEMBL, XrefUtils::getEnsemblResource);
		map.put(LSRN.Namespace.FLYBASE, XrefUtils::getFlybaseResource);
		map.put(LSRN.Namespace.ENTREZ_GENE, XrefUtils::getEntrezGeneResource);
		map.put(LSRN.Namespace.HGNC, XrefUtils::getHgncResource);
		map.put(LSRN.Namespace.MGI, XrefUtils::getMgiResource);
		map.put(LSRN.Namespace.RGD, XrefUtils::getRgdResource);
		map.put(LSRN.Namespace.SGD, XrefUtils::getSgdResource);
		map.put(LSRN.Namespace.ZFIN, XrefUtils::getZfinResource);
		map.put(LSRN.Namespace.PDB, XrefUtils::getPdbResource);
		map.put(LSRN.Namespace.OMIM, XrefUtils::getOmimResource);
		map.put(LSRN.Namespace.PMID, XrefUtils::getPubmedResource);
		map.put(LSRN.Namespace.DDB, XrefUtils::getDictyBaseResource);
		map.put(LSRN.Namespace.KEGG_GENE, XrefUtils::getKeggGeneResource);
		map.put(LSRN.Namespace.KEGG_PATHWAY, XrefUtils::getKeggPathwayResource);
		map.put(LSRN.Namespace.KEGG_COMPOUND, XrefUtils::getKeggCompoundResource);
		map.put(LSRN.Namespace.PUBCHEM_SUBSTANCE, XrefUtils::getPubChemSubstanceResource);
		NAMESPACE_TO_RESOURCE = Collections.unmodifiableMap(map);
	}

	public static Resource getResource(String lsrnNamespace, Model model, String id)
	{
		BiFunction<Model, String, Resource> fn = NAMESPACE_TO_RESOURCE.get(lsrnNamespace);
		return fn == null ? null : fn.apply(model, id);
	}
}
