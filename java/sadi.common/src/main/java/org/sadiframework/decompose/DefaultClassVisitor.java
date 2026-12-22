package org.sadiframework.decompose;

import org.apache.jena.ontology.OntClass;
import org.apache.jena.vocabulary.OWL;

/**
 * @author Luke McCarthy
 */
public class DefaultClassVisitor implements ClassVisitor
{
	public DefaultClassVisitor()
	{	
	}
	
	/* (non-Javadoc)
	 * @see org.sadiframework.decompose.ClassVisitor#ignore(org.apache.jena.ontology.OntClass)
	 */
	@Override
	public boolean ignore(OntClass c)
	{
		/* bottom out explicitly at owl:Thing, or we'll have problems when
		 * we enumerate equivalent classes...
		 */
		return c.equals( OWL.Thing );
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.decompose.ClassVisitor#visitPreDecompose(org.apache.jena.ontology.OntClass)
	 */
	@Override
	public void visitPreDecompose(OntClass c)
	{
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.decompose.ClassVisitor#visitPostDecompose(org.apache.jena.ontology.OntClass)
	 */
	@Override
	public void visitPostDecompose(OntClass c)
	{
	}
}
