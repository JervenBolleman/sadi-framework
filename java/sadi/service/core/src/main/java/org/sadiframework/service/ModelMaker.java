package org.sadiframework.service;

import org.apache.jena.rdf.model.Model;

/**
 * Replaces Jena's own ModelMaker abstraction, removed years ago; this
 * package only ever used it for one thing (a hook for servlets to supply
 * a differently-backed Model), so that's all this interface provides.
 */
@FunctionalInterface
public interface ModelMaker
{
	Model createFreshModel();
}
