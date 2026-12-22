package org.sadiframework.client.virtual.sparql;

import java.net.MalformedURLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.sadiframework.client.virtual.sparql.SPARQLEndpoint.EndpointType;

/**
 * 
 * @author Ben Vandervalk
 */
public class SPARQLEndpointFactory 
{
	public final static Logger log = LoggerFactory.getLogger(SPARQLEndpoint.class);
	
	public static SPARQLEndpoint createEndpoint(String endpointURI, EndpointType type) throws MalformedURLException
	{
		switch(type) {
		case VIRTUOSO:
			return new VirtuosoSPARQLEndpoint(endpointURI);
		case D2R:
		default:
			return new SPARQLEndpoint(endpointURI, type);
		}
	}
	
	public static SPARQLEndpoint createEndpoint(String endpointURI) {
		return new SPARQLEndpoint(endpointURI);
	}
}
