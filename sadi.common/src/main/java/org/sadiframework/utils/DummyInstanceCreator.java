package org.sadiframework.utils;

import java.util.Iterator;

import org.sadiframework.decompose.ClassVisitor;
import org.sadiframework.decompose.RestrictionAdapter;
import org.sadiframework.decompose.VisitingDecomposer;


import org.apache.jena.ontology.OntClass;
import org.apache.jena.ontology.OntProperty;
import org.apache.jena.ontology.OntResource;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.Statement;
import org.apache.jena.vocabulary.OWL;
import org.apache.jena.vocabulary.RDF;

public class DummyInstanceCreator extends RestrictionAdapter implements ClassVisitor
{
	private Model model;
	private Resource individual;
	
	public DummyInstanceCreator(Model model)
	{
		this(model, model.createResource());
	}
	
	public DummyInstanceCreator(Model model, Resource individual)
	{
		this.model = model;
		this.individual = individual;
	}
	
	public Resource getInstance()
	{
		return individual;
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
		if (c.isURIResource())
			model.add(individual, RDF.type, c);
	}
	
	/* (non-Javadoc)
	 * @see org.sadiframework.decompose.ClassVisitor#visitPostDecompose(org.apache.jena.ontology.OntClass)
	 */
	public void visitPostDecompose(OntClass c)
	{
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.decompose.RestrictionAdapter#onProperty(org.apache.jena.ontology.OntProperty)
	 */
	@Override
	public void onProperty(OntProperty onProperty)
	{
		if (individual.hasProperty(onProperty))
			return;
		else if (onProperty.isDatatypeProperty())
			model.add(individual, onProperty, "");
		else
			model.add(individual, onProperty, model.createResource());
	}
	
	/* (non-Javadoc)
	 * @see org.sadiframework.decompose.RestrictionAdapter#minCardinality(org.apache.jena.ontology.OntProperty, int)
	 */
	@Override
	public void minCardinality(OntProperty onProperty, int minCardinality)
	{
		cardinality(onProperty, minCardinality);
	}
	
	/* (non-Javadoc)
	 * @see org.sadiframework.decompose.RestrictionAdapter#cardinality(org.apache.jena.ontology.OntProperty, int)
	 */
	@Override
	public void cardinality(OntProperty onProperty, int cardinality)
	{
		for (int currentCardinality = individual.listProperties(onProperty).toList().size(); currentCardinality<cardinality; ++currentCardinality)
			onProperty(onProperty);
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.decompose.RestrictionAdapter#hasValue(org.apache.jena.ontology.OntProperty, org.apache.jena.rdf.model.RDFNode)
	 */
	@Override
	public void hasValue(OntProperty onProperty, RDFNode hasValue)
	{
		if (individual.hasProperty(onProperty, hasValue))
			return;
		else
			model.add(individual, onProperty, hasValue);
	}

	/* (non-Javadoc)
	 * @see org.sadiframework.decompose.RestrictionAdapter#valuesFrom(org.apache.jena.ontology.OntProperty, org.apache.jena.ontology.OntResource)
	 */
	public void valuesFrom(OntProperty onProperty, OntResource valuesFrom)
	{
		if (valuesFrom.isClass()) {
			/* check if there are any values of onProperty that are already
			 * instances of valuesFrom; this prevents us from recursing
			 * infinitely in most cases...
			 */
			for (Iterator<Statement> i = individual.listProperties(onProperty); i.hasNext(); ) {
				Statement statement = i.next();
				RDFNode oNode = statement.getObject();
				if (oNode.isURIResource()) {
					Resource o = oNode.asResource();
					if (o.hasProperty(RDF.type, valuesFrom))
						return;
				}
			}
			Resource object = model.createResource();
			model.add(individual, onProperty, object);
			OntClass clazz = valuesFrom.asClass();
			DummyInstanceCreator creator = new DummyInstanceCreator(model, object);
			new VisitingDecomposer(creator).decompose(clazz);
		}
	}
}