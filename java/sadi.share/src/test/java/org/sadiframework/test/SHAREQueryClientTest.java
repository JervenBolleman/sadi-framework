package org.sadiframework.test;

import org.sadiframework.client.QueryClient;
import org.sadiframework.share.SHAREQueryClient;

public class SHAREQueryClientTest extends QueryClientTest
{
	@Override
	public QueryClient getClient()
	{
		return new SHAREQueryClient();
	}
}
