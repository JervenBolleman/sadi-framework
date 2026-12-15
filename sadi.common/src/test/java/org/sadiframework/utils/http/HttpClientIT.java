package org.sadiframework.utils.http;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.Test;
import org.sadiframework.utils.ExceptionUtils;


public class HttpClientIT {

	protected static final Logger log = LoggerFactory.getLogger(HttpClientIT.class);

	protected static final String TEST_URL = "http://dev.biordf.net/sparql";
	protected static final String TEST_QUERY = "SELECT * WHERE { ?s ?p ?o } LIMIT 1";

	protected static HttpClient theClient = new HttpClient();
	
	@Test
	public void testGET() {
		try {
			CloseableHttpResponse response = theClient.GET(new URL(TEST_URL));
			response.getEntity().getContent().close();
		} catch (IOException e) {
			fail("HTTP request failed: " + ExceptionUtils.getStackTrace(e));
		}
	}

	@Test
	public void testPOST() {
		try {
			Map<String,String> params = new HashMap<String,String>();
			params.put("query", TEST_QUERY);
			CloseableHttpResponse response = theClient.POST(new URL(TEST_URL), params);
			response.getEntity().getContent().close();
		} catch(IOException e) {
			fail("HTTP request failed: " + ExceptionUtils.getStackTrace(e));
		}
	}

}
