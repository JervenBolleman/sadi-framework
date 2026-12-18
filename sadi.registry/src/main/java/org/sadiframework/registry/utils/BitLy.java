package org.sadiframework.registry.utils;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sadiframework.utils.JsonUtils;
import org.sadiframework.utils.http.HttpClient;

/**
 * Utility class to shorten URLs used to tweet service registrations.
 * @author Luke McCarthy
 */
public class BitLy
{
	private static final Logger log = LoggerFactory.getLogger(BitLy.class);

	private static String shortenURL = "http://api.bit.ly/v3/shorten";
	private static String login = "sadiframework";
	private static String apiKey = "R_686040b90c295ce340555f253837bb61";

	public static String getShortURL(String longURL) throws IOException
	{
		Map<String, String> params = new HashMap<String, String>();
		params.put("login", login);
		params.put("apiKey", apiKey);
		params.put("longUrl", longURL);
		params.put("format", "json");
		CloseableHttpResponse response = new HttpClient().GET(new URL(shortenURL), params);
		int statusCode = response.getCode();
		if (statusCode != 200)
			throw new IOException(String.format("HTTP error %d from %s", statusCode, shortenURL));
		String json;
		try {
			json = EntityUtils.toString(response.getEntity());
		} catch (ParseException e) {
			throw new IOException(String.format("error parsing response from %s", shortenURL), e);
		}
		log.info(String.format("received response:\n%s", json));
		Object top = JsonUtils.read(json);
		if (!(top instanceof Map))
			throw new IOException(String.format("failed to parse JSON response\n\t%s", json));
		Map<?, ?> dataMap = (Map<?, ?>)((Map<?, ?>)top).get("data");
		if (dataMap == null)
			throw new IOException(String.format("unexpected JSON response\n\t%s", json));
		return (String)dataMap.get("url");
	}
}
