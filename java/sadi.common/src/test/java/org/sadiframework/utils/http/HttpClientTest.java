package org.sadiframework.utils.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.IOUtils;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.ExceptionUtils;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * This used to hit a live SPARQL endpoint at dev.biordf.net, which no
 * longer exists (its DNS entry has been removed). We're only testing our
 * own GET/POST plumbing here, not any particular remote server, so a
 * throwaway loopback HTTP server stands in instead.
 */
public class HttpClientTest {

	protected static final Logger log = LoggerFactory.getLogger(HttpClientTest.class);

	protected static final String RESPONSE_BODY = "{\"results\":{\"bindings\":[]}}";

	protected static HttpServer server;
	protected static String testUrl;

	protected static HttpClient theClient = new HttpClient();

	@BeforeAll
	public static void setUpBeforeClass() throws IOException
	{
		server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
		server.createContext("/sparql", HttpClientTest::handle);
		server.start();
		testUrl = String.format("http://localhost:%d/sparql", server.getAddress().getPort());
	}

	@AfterAll
	public static void tearDownAfterClass()
	{
		server.stop(0);
	}

	private static void handle(HttpExchange exchange) throws IOException
	{
		byte[] body = RESPONSE_BODY.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/sparql-results+json");
		exchange.sendResponseHeaders(200, body.length);
		try (OutputStream os = exchange.getResponseBody()) {
			os.write(body);
		}
	}

	@Test
	public void testGET() {
		try {
			CloseableHttpResponse response = theClient.GET(new URL(testUrl));
			try {
				assertEquals(200, response.getCode());
				String body = IOUtils.toString(response.getEntity().getContent(), StandardCharsets.UTF_8);
				assertTrue(body.contains("bindings"), "unexpected response body: " + body);
			} finally {
				response.close();
			}
		} catch (IOException e) {
			fail("HTTP request failed: " + ExceptionUtils.getStackTrace(e));
		}
	}

	@Test
	public void testPOST() {
		try {
			Map<String,String> params = new HashMap<String,String>();
			params.put("query", "SELECT * WHERE { ?s ?p ?o } LIMIT 1");
			CloseableHttpResponse response = theClient.POST(new URL(testUrl), params);
			try {
				assertEquals(200, response.getCode());
				String body = IOUtils.toString(response.getEntity().getContent(), StandardCharsets.UTF_8);
				assertTrue(body.contains("bindings"), "unexpected response body: " + body);
			} finally {
				response.close();
			}
		} catch (IOException e) {
			fail("HTTP request failed: " + ExceptionUtils.getStackTrace(e));
		}
	}

}
