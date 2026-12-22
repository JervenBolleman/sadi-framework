package org.sadiframework.share;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class ConfigIT
{
	/* VirtuosoSPARQLRegistry (configured as the "sparql" registry) queries
	 * its endpoint at construction time; biordf.net, its configured
	 * endpoint, is long dead, so point it at a throwaway loopback server
	 * that reports no bindings for any query, instead. */
	private static final String EMPTY_SPARQL_RESULTS =
			"<?xml version=\"1.0\"?>\n" +
			"<sparql xmlns=\"http://www.w3.org/2005/sparql-results#\">\n" +
			"  <head/>\n" +
			"  <results/>\n" +
			"</sparql>\n";

	private static HttpServer server;

	@BeforeAll
	public static void setUpBeforeClass() throws IOException
	{
		server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
		server.createContext("/sparql", ConfigIT::handle);
		server.start();
		String url = String.format("http://localhost:%d/sparql", server.getAddress().getPort());
		org.sadiframework.client.Config.getConfiguration().setProperty("sadi.registry.sparql.endpoint", url);
	}

	@AfterAll
	public static void tearDownAfterClass()
	{
		server.stop(0);
	}

	private static void handle(HttpExchange exchange) throws IOException
	{
		byte[] body = EMPTY_SPARQL_RESULTS.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/sparql-results+xml");
		exchange.sendResponseHeaders(200, body.length);
		try (OutputStream out = exchange.getResponseBody()) {
			out.write(body);
		}
	}

	@Test
	public void testRegistryConfiguration()
	{
		org.sadiframework.client.Config config = org.sadiframework.client.Config.getConfiguration();
		assertNotNull(config.getRegistry("sadi"), "missing main SADI registry");
		assertNotNull(config.getRegistry("sparql"), "missing SPARQL endpoint registry");
		assertNull(config.getRegistry("biomoby"), "BioMoby registry shouldn't be visible here");
	}
}
