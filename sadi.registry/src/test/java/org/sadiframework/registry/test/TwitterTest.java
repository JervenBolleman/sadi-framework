package org.sadiframework.registry.test;

import org.sadiframework.registry.utils.Twitter;

public class TwitterTest
{
	public static void main(String[] args) throws Exception
	{
		Twitter.getTwitter().v1().directMessages().sendDirectMessage("elmccarthy", "stumbled to the store");
	}
}
