package org.sadiframework.utils.blast;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URLEncoder;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.blast.NCBIBLASTClient;

public class NCBIBLASTClientIT
{
	private static final Logger log = LoggerFactory.getLogger(NCBIBLASTClientIT.class);
	
	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
	}

	@BeforeEach
	public void setUp() throws Exception
	{
	}

	@AfterEach
	public void tearDown() throws Exception
	{
	}

	@Test
	public void testDoBLAST() throws Exception
	{
		String program = "blastn";
		String database = "GPIPE/9606/current/ref_contig";
		String escapedURI = URLEncoder.encode("http://lsrn.org/KEGG:hsa:9#seq", "UTF-8");
		String query =
			">" + escapedURI + "\n" + 
			"atggacattgaagcatatcttgaaagaattggctataagaagtctaggaacaaattggac\n" +
			"ttggaaacattaactgacattcttcaacaccagatccgagctgttccctttgagaacctt\n" +
			"aacatccattgtggggatgccatggacttaggcttagaggccatttttgatcaagttgtg\n" +
			"agaagaaatcggggtggatggtgtctccaggtcaatcatcttctgtactgggctctgacc\n" +
			"actattggttttgagaccacgatgttgggagggtatgtttacagcactccagccaaaaaa\n" +
			"tacagcactggcatgattcaccttctcctgcaggtgaccattgatggcaggaactacatt\n" +
			"gtcgatgctgggtttggacgctcataccagatgtggcagcctctggagttaatttctggg\n" +
			"aaggatcagcctcaggtgccttgtgtcttccgtttgacggaagagaatggattctggtat\n" +
			"ctagaccaaatcagaagggaacagtacattccaaatgaagaatttcttcattctgatctc\n" +
			"ctagaagacagcaaataccgaaaaatctactcctttactcttaagcctcgaacaattgaa\n" +
			"gattttgagtctatgaatacatacctgcagacatctccatcatctgtgtttactagtaaa\n" +
			"tcattttgttccttgcagaccccagatggggttcactgtttggtgggcttcaccctcacc\n" +
			"cataggagattcaattataaggacaatacagatctaatagagttcaagactctgagtgag\n" +
			"gaagaaatagaaaaagtgctgaaaaatatatttaatatttccttgcagagaaagcttgtg\n" +
			"cccaaacatggtgatagattttttactatttag";
		String result = IOUtils.toString(
				new NCBIBLASTClient().doBLAST(program, database, query));
		log.debug(String.format("BLAST result:\n%s", result));
		assertFalse(result.isEmpty(), "no results");
		assertTrue(result.contains(escapedURI), "result lost sequence ID");
		assertFalse(result.matches("No definition line"));
	}
}
