package org.sadiframework.share;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.apache.commons.configuration2.BaseConfiguration;
import org.apache.commons.configuration2.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class SHAREKnowledgeBaseTest
{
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
    public void testConfig() throws Exception
    {
        Configuration config = new BaseConfiguration();
        config.setProperty(SHAREKnowledgeBase.REASONER_SPEC_CONFIG_KEY, "org.apache.jena.ontology.OntModelSpec.OWL_MEM");
        SHAREKnowledgeBase kb = new SHAREKnowledgeBase(config);
        assertEquals(kb.getReasoningModel().getSpecification(), org.apache.jena.ontology.OntModelSpec.OWL_MEM);
    }
}
