package org.sadiframework.registry.test;

import org.sadiframework.beans.ServiceBean;
import org.sadiframework.registry.Registry;

public class GetRegisteredDescription
{
	public static void main(String[] args) throws Exception
	{
		Registry registry = Registry.getRegistry();
		for (String uri: args) {
			ServiceBean service = registry.getServiceBean(uri);
			System.out.println(service);
		}
	}
}
