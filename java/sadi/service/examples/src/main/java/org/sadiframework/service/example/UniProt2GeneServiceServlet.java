package org.sadiframework.service.example;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.service.annotations.ContactEmail;
import org.sadiframework.service.annotations.TestCase;
import org.sadiframework.service.annotations.TestCases;
import org.sadiframework.utils.UniProtUtils;
import org.sadiframework.utils.XrefUtils;
import org.sadiframework.utils.uniprot.DatabaseCrossReference;
import org.sadiframework.utils.uniprot.UniProtEntry;
import org.sadiframework.vocab.LSRN;
import org.sadiframework.vocab.SIO;

import org.apache.jena.rdf.model.Resource;

@ContactEmail("info@sadiframework.org")
@TestCases(
		@TestCase(
				input = "http://sadiframework.org/examples/t/uniprot2gene.input.1.rdf",
				output = "http://sadiframework.org/examples/t/uniprot2gene.output.1.rdf"
		)
)
public class UniProt2GeneServiceServlet extends UniProtServiceServlet
{
	private static final long serialVersionUID = 1L;
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(UniProt2GeneServiceServlet.class);

	private static Set<String> geneRecordNamespaces;
	static {
		Set<String> set = new HashSet<String>();
		set.add(LSRN.Namespace.ENSEMBL);
		set.add(LSRN.Namespace.FLYBASE);
		set.add(LSRN.Namespace.ENTREZ_GENE);
		set.add(LSRN.Namespace.HGNC);
		set.add(LSRN.Namespace.KEGG_GENE);
		set.add(LSRN.Namespace.MGI);
		set.add(LSRN.Namespace.RGD);
		set.add(LSRN.Namespace.SGD);
		set.add(LSRN.Namespace.ZFIN);
		geneRecordNamespaces = Collections.synchronizedSet(Collections.unmodifiableSet(set));
	}

	@Override
	public void processInput(UniProtEntry input, Resource output)
	{
		for (DatabaseCrossReference xref: input.getDatabaseCrossReferences()) {

			String lsrnNamespace = UniProtUtils.getLSRNNamespace(xref.getDatabase());
			if (lsrnNamespace == null || !geneRecordNamespaces.contains(lsrnNamespace))
				continue;

			String databaseId = UniProtUtils.getDatabaseId(xref);
			if (databaseId == null)
				continue;

			Resource xrefNode = XrefUtils.getResource(lsrnNamespace, output.getModel(), databaseId);
			if (xrefNode == null)
				continue;
			output.addProperty(SIO.is_encoded_by, xrefNode);

		}
	}

}
