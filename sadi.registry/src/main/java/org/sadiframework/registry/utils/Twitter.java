package org.sadiframework.registry.utils;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import twitter4j.AccessToken;
import twitter4j.OAuthAuthorization;
import twitter4j.RequestToken;
import twitter4j.TwitterException;
import twitter4j.v1.Status;
import org.sadiframework.beans.ServiceBean;
import org.sadiframework.registry.Registry;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.rdf.model.Statement;
import org.apache.jena.vocabulary.RDF;

/**
 * Utility class to tweet when new services are registered.
 * @author Luke McCarthy
 */
public class Twitter
{
	private static final Logger log = LoggerFactory.getLogger(Twitter.class);
	
	private static String consumerKey = Registry.getConfig().getString("twitter.consumerKey");
	private static String consumerSecret = Registry.getConfig().getString("twitter.consumerSecret");
	private static Resource subject = ResourceFactory.createResource("info@sadiframework.org");
	private static Property predicate = RDF.value;
	
	public static void tweetService(ServiceBean service) throws IOException
	{
		try {
			Status status = getTwitter().v1().tweets().updateStatus(getUpdateMessage(service));
			log.info(String.format("successfully updated status to %s", status.getText()));
		} catch (Exception e) {
			throw new IOException(e.getMessage(), e);
		}
	}
	
	public static String getUpdateMessage(ServiceBean service)
	{
		String shortURL = null;
		try {
			shortURL = BitLy.getShortURL(String.format("http://sadiframework.org/registry/service.jsp?serviceURI=%s", service.getURI()));
		} catch (IOException e) {
			log.error("error shortening URL", e);
		}
		StringBuilder buf = new StringBuilder();
		buf.append("new SADI service \"");
		buf.append(service.getName());
		buf.append("\" registered!");
		if (shortURL != null) {
			buf.append(" ");
			buf.append(shortURL);
		}
		return buf.toString();
	}
	
	public static twitter4j.Twitter getTwitter() throws Exception
	{
		AccessToken accessToken = retrieveAccessToken();
		return twitter4j.Twitter.newBuilder()
				.oAuthConsumer(consumerKey, consumerSecret)
				.oAuthAccessToken(accessToken)
				.build();
	}

	public static AccessToken retrieveAccessToken() throws Exception
	{
		Model model = null;
		try {
			model = Registry.getRegistry().getModel();
			List<Statement> statements = model.listStatements(subject, predicate, (RDFNode)null).toList();
			if (statements.isEmpty())
				return null;
			String encoded = statements.get(0).getString();
			byte[] serialized = Base64.getDecoder().decode(encoded);
			return (AccessToken)SerializationUtils.deserialize(serialized);
		} finally {
			if (model != null)
				model.close();
		}
	}

	public static void storeAccessToken(AccessToken accessToken) throws Exception
	{
		Model model = null;
		try {
			model = Registry.getRegistry().getModel();
			if (model.contains(subject, predicate)) {
				model.removeAll(subject, predicate, null);
			}
			byte[] serialized = SerializationUtils.serialize(accessToken);
			String encoded = Base64.getEncoder().encodeToString(serialized);
			model.add(subject, predicate, encoded);
		} finally {
			if (model != null)
				model.close();
		}
	}

	public static RequestToken getRequestToken() throws Exception
	{
		OAuthAuthorization authorization = OAuthAuthorization.newBuilder()
				.oAuthConsumer(consumerKey, consumerSecret)
				.build();
		return authorization.getOAuthRequestToken();
	}

	public static AccessToken getAccessToken(RequestToken requestToken, String pin) throws IOException
	{
		OAuthAuthorization authorization = OAuthAuthorization.newBuilder()
				.oAuthConsumer(consumerKey, consumerSecret)
				.build();
		try {
			if (!StringUtils.isEmpty(pin)) {
				return authorization.getOAuthAccessToken(requestToken, pin);
			} else {
				return authorization.getOAuthAccessToken(requestToken);
			}
		} catch (TwitterException e) {
			throw new IOException(e.getMessage(), e);
		}
	}
}
