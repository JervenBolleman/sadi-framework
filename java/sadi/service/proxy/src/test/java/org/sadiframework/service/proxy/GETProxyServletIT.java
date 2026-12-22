package org.sadiframework.service.proxy;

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
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import org.sadiframework.utils.ContentType;
import org.sadiframework.utils.ModelDiff;
import org.sadiframework.utils.RdfUtils;
import org.sadiframework.utils.http.HttpUtils;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * This used to proxy the live sadiframework.org "hello" example service,
 * which blocks automated clients. We're only testing our own proxying and
 * JSONP-wrapping logic here, not any particular remote service, so a
 * throwaway loopback SADI service stands in instead: GET on its URI
 * returns a minimal self-description, POST echoes back a fixed output.
 */
public class GETProxyServletIT
{
	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(GETProxyServletIT.class);

	private static final String LOCAL_SERVICE_URL =
	    String.format("http://localhost:%s/get-proxy", System.getProperty("jetty-maven-plugin.port"));

	private static final String SELF_DESCRIPTION =
			"<rdf:RDF xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"\n" +
			"    xmlns:mygrid=\"http://www.mygrid.org.uk/mygrid-moby-service#\">\n" +
			"  <mygrid:serviceDescription rdf:about=\"\">\n" +
			"    <mygrid:hasServiceNameText>Mock hello</mygrid:hasServiceNameText>\n" +
			"    <mygrid:hasServiceDescriptionText>a mock SADI service for GETProxyServletIT</mygrid:hasServiceDescriptionText>\n" +
			"    <mygrid:hasOperation>\n" +
			"      <mygrid:operation>\n" +
			"        <mygrid:inputParameter>\n" +
			"          <mygrid:parameter>\n" +
			"            <mygrid:objectType rdf:resource=\"http://www.w3.org/2002/07/owl#Thing\"/>\n" +
			"          </mygrid:parameter>\n" +
			"        </mygrid:inputParameter>\n" +
			"        <mygrid:outputParameter>\n" +
			"          <mygrid:parameter>\n" +
			"            <mygrid:objectType rdf:resource=\"http://www.w3.org/2002/07/owl#Thing\"/>\n" +
			"          </mygrid:parameter>\n" +
			"        </mygrid:outputParameter>\n" +
			"      </mygrid:operation>\n" +
			"    </mygrid:hasOperation>\n" +
			"  </mygrid:serviceDescription>\n" +
			"</rdf:RDF>\n";

	private static final String INPUT =
			"<rdf:RDF xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"\n" +
			"    xmlns:ex=\"http://example.com/mock-hello#\">\n" +
			"  <ex:Greeting rdf:about=\"http://example.com/mock-hello#greeting\">\n" +
			"    <ex:text>hello</ex:text>\n" +
			"  </ex:Greeting>\n" +
			"</rdf:RDF>\n";

	private static final String OUTPUT =
			"<rdf:RDF xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"\n" +
			"    xmlns:ex=\"http://example.com/mock-hello#\">\n" +
			"  <ex:Greeting rdf:about=\"http://example.com/mock-hello#greeting\">\n" +
			"    <ex:text>hello</ex:text>\n" +
			"    <ex:response>hello world</ex:response>\n" +
			"  </ex:Greeting>\n" +
			"</rdf:RDF>\n";

	private static HttpServer server;
	private static String serviceUrl;
	private static String inputUrl;

	@BeforeAll
	public static void setUpBeforeClass() throws Exception
	{
		System.setProperty("sadi.service.ignoreForcedURL", "true");

		server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
		server.createContext("/hello", GETProxyServletIT::handleHello);
		server.createContext("/hello-input.rdf", GETProxyServletIT::handleInput);
		server.start();
		int port = server.getAddress().getPort();
		serviceUrl = String.format("http://localhost:%d/hello", port);
		inputUrl = String.format("http://localhost:%d/hello-input.rdf", port);
	}

	@AfterAll
	public static void tearDownAfterClass() throws Exception
	{
		System.clearProperty("sadi.service.ignoreForcedURL");
		server.stop(0);
	}

	private static void handleHello(HttpExchange exchange) throws IOException
	{
		if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
			respond(exchange, SELF_DESCRIPTION);
		} else {
			exchange.getRequestBody().readAllBytes(); // drain the posted input
			respond(exchange, OUTPUT);
		}
	}

	private static void handleInput(HttpExchange exchange) throws IOException
	{
		respond(exchange, INPUT);
	}

	private static void respond(HttpExchange exchange, String body) throws IOException
	{
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/rdf+xml");
		exchange.sendResponseHeaders(200, bytes.length);
		try (OutputStream out = exchange.getResponseBody()) {
			out.write(bytes);
		}
	}

	@Test
	public void testJSONP() throws Exception
	{
		Map<String, String> params = new HashMap<String, String>();
		params.put("serviceURL", serviceUrl);
		params.put("inputURL", inputUrl);
		params.put("callback", "foo");
		CloseableHttpResponse response = HttpUtils.GET(new URL(LOCAL_SERVICE_URL), params);
		String jsonp = IOUtils.toString(response.getEntity().getContent());
		assertTrue(jsonp.startsWith("foo("), String.format("incorrect response %s", jsonp));
		assertTrue(jsonp.endsWith(");"), String.format("incorrect response %s", jsonp));
		Object rdf = null;
		try {
		    /* we should be able to use JsonUtils.read, but it assumes
		     * the JSON is an object and this is a plain string...
		     * rdf = JsonUtils.read(StringUtils.substring(jsonp, 4, -2));
		     */
		    rdf = new ObjectMapper().readValue(StringUtils.substring(jsonp, 4, -2), String.class);
		} catch (Exception e) {
			fail("argument to callback isn't valid JavaScript");
		}
		Model output = ModelFactory.createDefaultModel();
		try {
			RdfUtils.loadModelFromInlineRDF(output, rdf.toString(), ContentType.RDF_XML);
		} catch (Exception e) {
			fail("argument to callback isn't serialized RDF/XML");
		}
		Model expectedOutput = ModelFactory.createDefaultModel();
		RdfUtils.loadModelFromInlineRDF(expectedOutput, OUTPUT, ContentType.RDF_XML);
		ModelDiff diff = ModelDiff.diff(expectedOutput, output);
		assertTrue(diff.inXnotY.isEmpty() && diff.inYnotX.isEmpty(),
				"argument doesn't match expected output");
	}
}
