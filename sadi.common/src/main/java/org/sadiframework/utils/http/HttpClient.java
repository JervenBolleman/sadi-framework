package org.sadiframework.utils.http;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.IOUtils;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.auth.Credentials;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.client5.http.protocol.HttpClientContext;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.io.entity.AbstractHttpEntity;
import org.apache.hc.core5.http.io.entity.ByteArrayEntity;
import org.apache.hc.core5.http.io.entity.InputStreamEntity;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.net.WWWFormCodec;
import org.sadiframework.Config;

/**
 * <p>A wrapped Apache HttpClient with two differences:</p>
 *
 * <ol>
 *    <li>additional convenience methods are provided for making GET/POST requests.</li>
 *    <li>the default connection manager is a pooling connection manager, not a single-connection one</li>
 * </ol>
 *
 * <p>It is important to close the HTTP connections that are opened
 * by the GET and POST methods, by calling:</p>
 *
 * {@code response.getEntity().getContent().close()}
 *
 * <p>once you are done with the response. This closes both the InputStream for the
 * response content and also the associated HTTP connection. If you do not properly
 * close your connections and the client hits its internal limits for the number of
 * open connections, the next HTTP request will hang indefinitely.  You may
 * explicitly specify the connection limits in the constructor for
 * this class.</p>
 *
 * @author Ben Vandervalk
 */
public class HttpClient
{
	protected static final String CHUNKED_CONFIG_KEY = "sadi.http.useChunked";

	protected final boolean useChunked;
	protected final CloseableHttpClient delegate;
	protected final BasicCredentialsProvider credentialsProvider;
	protected RequestConfig requestConfig = RequestConfig.DEFAULT;

	public HttpClient()
	{
		this(newConnectionManager(null, null));
	}

	public HttpClient(int maxConnectionsPerRoute, int maxConnectionsTotal)
	{
		this(newConnectionManager(maxConnectionsPerRoute, maxConnectionsTotal));
	}

	protected HttpClient(HttpClientConnectionManager connectionManager)
	{
		useChunked = Config.getConfiguration().getBoolean(CHUNKED_CONFIG_KEY, false);
		credentialsProvider = new BasicCredentialsProvider();
		delegate = HttpClients.custom()
				.setConnectionManager(connectionManager)
				.setDefaultCredentialsProvider(credentialsProvider)
				.build();
	}

	protected static PoolingHttpClientConnectionManager newConnectionManager(Integer maxConnectionsPerRoute, Integer maxConnectionsTotal)
	{
		PoolingHttpClientConnectionManagerBuilder builder = PoolingHttpClientConnectionManagerBuilder.create();
		if (maxConnectionsPerRoute != null)
			builder.setMaxConnPerRoute(maxConnectionsPerRoute);
		if (maxConnectionsTotal != null)
			builder.setMaxConnTotal(maxConnectionsTotal);
		return builder.build();
	}

	public CloseableHttpResponse GET(URL url) throws IOException
	{
		HttpGet get = new HttpGet(urlToUri(url));
		return execute(get);
	}

	public CloseableHttpResponse GET(URL url, Map<String,String> params) throws IOException
	{
		return GET(url, params, null);
	}

	public CloseableHttpResponse GET(URL url, Map<String,String> params, Map<String,String> headers) throws IOException
	{
		URI uri;
		try {

			// merge the query string in the url argument (if any) with the query string
			// parameters provided in the params argument (if any)
			URI inputUri = urlToUri(url);
			List<NameValuePair> mergedParams = new ArrayList<NameValuePair>();
			if (inputUri.getRawQuery() != null)
				mergedParams.addAll(WWWFormCodec.parse(inputUri.getRawQuery(), StandardCharsets.UTF_8));
			if (params != null)
				mergedParams.addAll(mapToNameValuePairs(params));

			String queryString = mergedParams.isEmpty() ? null : WWWFormCodec.format(mergedParams, StandardCharsets.UTF_8);

			// queryString is already percent-encoded by WWWFormCodec; the multi-arg
			// URI constructor would re-escape its '%' characters (e.g. "%2C" ->
			// "%252C"), so assemble the URI as a string instead, like urlToUri() does.
			StringBuilder uriString = new StringBuilder();
			uriString.append(inputUri.getScheme()).append("://").append(inputUri.getRawAuthority()).append(inputUri.getRawPath());
			if (queryString != null)
				uriString.append('?').append(queryString);
			if (inputUri.getRawFragment() != null)
				uriString.append('#').append(inputUri.getRawFragment());
			uri = new URI(uriString.toString());

		} catch(URISyntaxException e) {
			throw new IOException(e);
		}
		HttpGet get = new HttpGet(uri);
		if (headers != null) {
			for (String header : headers.keySet())
				get.setHeader(header, headers.get(header));
		}
		return execute(get);
	}

	public CloseableHttpResponse POST(URL url, InputStream postData, String contentType) throws IOException
	{
		return POST(url, postData, contentType, null);
	}

	public CloseableHttpResponse POST(URL url, InputStream postData, String contentType, Map<String,String> headers) throws IOException
	{
		AbstractHttpEntity entity;
		ContentType parsedContentType = ContentType.parse(contentType);
		if (useChunked)
			entity = new InputStreamEntity(postData, -1, parsedContentType);
		else
			entity = new ByteArrayEntity(IOUtils.toByteArray(postData), parsedContentType);

		HttpPost post = new HttpPost(urlToUri(url));
		post.setEntity(entity);
		if (headers != null) {
			for (String header : headers.keySet())
				post.setHeader(header, headers.get(header));
		}
		return execute(post);
	}

	public CloseableHttpResponse POST(URL url, Map<String,String> params) throws IOException
	{
		return POST(url, params, null);
	}

	public CloseableHttpResponse POST(URL url, Map<String,String> params, Map<String,String> headers) throws IOException
	{
		UrlEncodedFormEntity entity = new UrlEncodedFormEntity(mapToNameValuePairs(params));
		HttpPost post = new HttpPost(urlToUri(url));
		post.setEntity(entity);
		if (headers != null) {
			for (String header : headers.keySet())
				post.setHeader(header, headers.get(header));
		}
		return execute(post);
	}

	public void setAuthCredentials(String hostname, int port, String realm, String username, String password)
	{
		AuthScope authScope = new AuthScope(null, hostname, port, realm, null);
		Credentials credentials = new UsernamePasswordCredentials(username, password.toCharArray());
		credentialsProvider.setCredentials(authScope, credentials);
	}

	/**
	 * Controls whether this client automatically follows HTTP redirects.
	 * @param followRedirects if false, redirect responses are returned as-is
	 *                        instead of being followed
	 */
	public void setFollowRedirects(boolean followRedirects)
	{
		requestConfig = RequestConfig.copy(requestConfig).setRedirectsEnabled(followRedirects).build();
	}

	protected CloseableHttpResponse execute(org.apache.hc.core5.http.ClassicHttpRequest request) throws IOException
	{
		HttpClientContext context = HttpClientContext.create();
		context.setRequestConfig(requestConfig);
		return delegate.execute(request, context);
	}

	static protected List<NameValuePair> mapToNameValuePairs(Map<String,String> map)
	{
		List<NameValuePair> pairs = new ArrayList<NameValuePair>();
		for(String key : map.keySet()) {
			pairs.add(new BasicNameValuePair(key, map.get(key)));
		}
		return pairs;
	}

	protected static URI urlToUri(URL url) throws IOException
	{
		URI uri;
		try {
			// The Java URI class allows Unicode chars,
			// whereas the URI spec only allows ASCII chars.
			// URI.toASCIIString() does the conversion by %-encoding
			// any Unicode chars.
			uri = new URI(url.toURI().toASCIIString());
		} catch (URISyntaxException e) {
			// This exception should be rare; it happens when there
			// are illegal chars in an URL (e.g. a space).
			// Wrap it in an IOException so users don't have to deal with
			// it separately everywhere.
			throw new IOException(e);
		}
		return uri;
	}


}
