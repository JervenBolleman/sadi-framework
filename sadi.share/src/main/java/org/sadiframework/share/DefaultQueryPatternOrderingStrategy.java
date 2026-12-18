package org.sadiframework.share;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.apache.jena.graph.Node;
import org.apache.jena.graph.Triple;

/**
 * This class attempts to order the patterns of a SPARQL query so that when
 * each pattern is encountered, it contains at most one new variable; i.e.: 
 * one variable that has not occurred in a previous pattern.
 * 
 * @author Ben Vandervalk
 */
public class DefaultQueryPatternOrderingStrategy implements QueryPatternOrderingStrategy
{
	private static final Logger log = LoggerFactory.getLogger( DefaultQueryPatternOrderingStrategy.class );
	
	/* (non-Javadoc)
	 * @see org.sadiframework.share.QueryPatternOrderingStrategy#orderPatterns(java.util.List)
	 */
	public List<Triple> orderPatterns(List<Triple> patterns) throws UnresolvableQueryException
	{
		List<Triple> patternsRemaining = new ArrayList<Triple>(patterns);
		List<Triple> patternsOrdered = new ArrayList<Triple>(patterns.size());
		Set<Node> boundVars = new HashSet<Node>();
		
		while (!patternsRemaining.isEmpty()) {
   			boolean bFoundNextPattern = false;
			for (Iterator<Triple> i = patternsRemaining.iterator(); i.hasNext(); ) {
				Triple pattern = i.next();
				Node s = pattern.getSubject();
				Node o = pattern.getObject();
				boolean bSubjIsUnboundVar = s.isVariable() && !boundVars.contains(s); 
        		boolean bObjIsUnboundVar = o.isVariable() && !boundVars.contains(o);
        		if (!bSubjIsUnboundVar || !bObjIsUnboundVar) {
        			if (bSubjIsUnboundVar)
        				boundVars.add(s);
        			if (bObjIsUnboundVar)
        				boundVars.add(o);
        			i.remove();
        			patternsOrdered.add(pattern);
        			bFoundNextPattern = true;
        			break;
        		}
			}
			if (!bFoundNextPattern) {
				log.warn("query cannot be ordered so that there is never more than one free variable in each pattern");
				patternsOrdered.addAll(patternsRemaining);
				patternsRemaining.clear();
			}
		}
		
		return patternsOrdered;
	}
}
