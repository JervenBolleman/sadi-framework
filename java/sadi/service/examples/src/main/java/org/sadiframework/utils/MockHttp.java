package org.sadiframework.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lets utility classes that call external, mutable REST APIs (UniProt, KEGG,
 * etc.) record and replay those calls, so the integration test suite isn't at
 * the mercy of upstream data drift or outages.
 * <p>
 * Controlled by the {@code sadi.service.externalApiMode} system property:
 * <ul>
 * <li>{@code LIVE} (default) - call the real API, don't persist anything.</li>
 * <li>{@code RECORD} - call the real API and save the response under
 * {@code src/main/resources/mock-data/}, for later replay.</li>
 * <li>{@code REPLAY} - never touch the network; load a previously recorded
 * response from the classpath, failing loudly if none exists.</li>
 * </ul>
 */
public class MockHttp
{
	private static final Logger log = LoggerFactory.getLogger(MockHttp.class);

	public enum Mode { LIVE, RECORD, REPLAY }

	public static final Mode MODE = Mode.valueOf(
			System.getProperty("sadi.service.externalApiMode", "LIVE").toUpperCase());

	private MockHttp() {}

	/**
	 * Loads a previously recorded response.
	 * @param category a short name for the API/endpoint being mocked (e.g. "kegg-get")
	 * @param key a value that uniquely identifies this particular request within its category
	 * @return the recorded response body
	 * @throws IOException if no recording exists for this category/key
	 */
	public static String replay(String category, String key) throws IOException
	{
		String resourcePath = "/mock-data/" + category + "/" + sanitize(key);
		try (InputStream in = MockHttp.class.getResourceAsStream(resourcePath)) {
			if (in == null)
				throw new IOException(String.format(
						"no recorded response for %s/%s (expected classpath resource %s); " +
						"re-run with -Dsadi.service.externalApiMode=RECORD to capture it",
						category, key, resourcePath));
			return IOUtils.toString(in, StandardCharsets.UTF_8);
		}
	}

	/**
	 * Saves a response for later replay.
	 * @param category a short name for the API/endpoint being mocked (e.g. "kegg-get")
	 * @param key a value that uniquely identifies this particular request within its category
	 * @param response the response body to save
	 */
	public static void record(String category, String key, String response)
	{
		try {
			Path dir = Paths.get("src", "main", "resources", "mock-data", category);
			Files.createDirectories(dir);
			Path file = dir.resolve(sanitize(key));
			Files.writeString(file, response, StandardCharsets.UTF_8);
			log.info(String.format("recorded mock response %s", file));
		} catch (IOException e) {
			log.warn(String.format("failed to record mock response for %s/%s", category, key), e);
		}
	}

	private static String sanitize(String key)
	{
		return key.replaceAll("[^A-Za-z0-9._-]", "_");
	}
}
