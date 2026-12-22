package org.sadiframework.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;

import org.sadiframework.utils.http.HttpUtils;

public class UniProtIdMapperClient {

	private static final Logger log = LoggerFactory.getLogger(UniProtIdMapperClient.class);

	private static final String RUN_URL = "https://rest.uniprot.org/idmapping/run";
	private static final String STATUS_URL = "https://rest.uniprot.org/idmapping/status/%s";
	private static final String RESULTS_URL = "https://rest.uniprot.org/idmapping/results/%s?format=tsv";

	private static final Pattern JOB_ID = Pattern.compile("\"jobId\"\\s*:\\s*\"([^\"]+)\"");
	private static final Pattern JOB_STATUS = Pattern.compile("\"jobStatus\"\\s*:\\s*\"([^\"]+)\"");

	private static final int POLL_INTERVAL_MS = 1000;
	private static final int MAX_POLLS = 120;

	static public Map<String,String> invoke(String inputUniprotNamespace, String outputUniprotNamespace, Collection<String> inputIds) throws IOException
	{
		/*
		 * Note: The protocol for interacting with the UniProt ID mapping service is as follows
		 * (the old POST-and-302-redirect protocol this client originally used was retired; this
		 * is UniProt's current, asynchronous, REST ID mapping API):
		 *
		 * 1) HTTP POST 'ids' (comma-separated), 'from' and 'to' to
		 *    https://rest.uniprot.org/idmapping/run, receiving back a job id
		 * 2) poll https://rest.uniprot.org/idmapping/status/{jobId} until its
		 *    jobStatus is FINISHED
		 * 3) HTTP GET https://rest.uniprot.org/idmapping/results/{jobId}?format=tsv,
		 *    a tab-separated "From\tTo" table
		 */

		Map<String,String> params = new HashMap<String,String>();
		params.put("from", inputUniprotNamespace);
		params.put("to", outputUniprotNamespace);
		params.put("ids", StringUtils.join(inputIds, ','));
		log.info(String.format("posting %d input %s IDs to %s", inputIds.size(), inputUniprotNamespace, RUN_URL));
		String body = readStream(HttpUtils.POST(new URL(RUN_URL), params));
		String jobId = match(body, JOB_ID);
		if (StringUtils.isEmpty(jobId))
			throw new RuntimeException(String.format("unexpected response from UniProt ID mapping service: %s", body));

		log.info(String.format("polling for completion of job %s", jobId));
		boolean finished = false;
		for (int i = 0; i < MAX_POLLS && !finished; ++i) {
			try {
				Thread.sleep(POLL_INTERVAL_MS);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new RuntimeException("interrupted while waiting for UniProt ID mapping job", e);
			}
			body = readStream(HttpUtils.GET(new URL(String.format(STATUS_URL, jobId))));
			String status = match(body, JOB_STATUS);
			if (status == null)
				// no "jobStatus" field at all means the status endpoint has
				// already redirected us to the (now-ready) results payload
				finished = true;
			else if ("FINISHED".equals(status))
				finished = true;
			else if (!"RUNNING".equals(status) && !"NEW".equals(status))
				throw new RuntimeException(String.format("UniProt ID mapping job %s failed: %s", jobId, body));
		}
		if (!finished)
			throw new RuntimeException(String.format("UniProt ID mapping job %s did not finish in time", jobId));

		// parse result document (tab-separated table with 2 cols)

		log.info("parsing response");
		CloseableHttpResponse response = HttpUtils.GET(new URL(String.format(RESULTS_URL, jobId)));
		if (HttpUtils.isHttpError(response.getCode()))
			throw new RuntimeException(String.format("unexpected response from UniProt ID mapping service: %s", response.getReasonPhrase()));
		String encoding = response.getEntity().getContentEncoding();
		if (encoding == null)
			encoding = "UTF-8";
		Map<String,String> mappings = new HashMap<String,String>();
		BufferedReader mapping = new BufferedReader(new InputStreamReader(response.getEntity().getContent(), encoding));
		String line;
		boolean seenHeaderLine = false;
		while ((line = mapping.readLine()) != null) {
			line = line.trim();
			if (line.isEmpty()) // skip blank lines
				continue;
			String cols[] = StringUtils.split(line, "\t");
			if (cols.length != 2)
				throw new RuntimeException(String.format("error parsing output from UniProt ID mapping service, line does not have 2 columns!: %s", line));
			if (!seenHeaderLine) {
				seenHeaderLine = true;
				continue;
			}
			mappings.put(cols[0], cols[1]);
		}

		return mappings;
	}

	private static String readStream(CloseableHttpResponse response) throws IOException
	{
		try {
			return IOUtils.toString(response.getEntity().getContent(), "UTF-8");
		} finally {
			response.close();
		}
	}

	private static String match(String s, Pattern regex)
	{
		Matcher matcher = regex.matcher(s);
		return matcher.find() ? matcher.group(1) : null;
	}

}
