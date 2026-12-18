package org.sadiframework.registry.utils;

import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.riot.RDFDataMgr;
import org.apache.jena.riot.RDFFormat;

import org.sadiframework.SADIException;
import org.sadiframework.registry.Registry;

/**
 * Update all service definitions in the registry.
 * @author Luke McCarthy
 */
public class Update
{
	private static Logger log = LoggerFactory.getLogger(Update.class);
	private static String BACKUP_PREFIX = "/tmp/registry-backup";

	public static void main(String[] args)
	{
		Registry registry = null;
		try {
			registry = Registry.getRegistry();

			String filename = String.format("%s.%s.rdf", BACKUP_PREFIX, new SimpleDateFormat("yyyyMMdd.hhmmss").format(Calendar.getInstance().getTime()));
			Model model = registry.getModel();
			try (FileOutputStream out = new FileOutputStream(filename)) {
				RDFDataMgr.write(out, model, RDFFormat.RDFXML_PRETTY);
			} catch (IOException e) {
				String message = String.format("error writing registry backup to %s: %s", filename, e.getMessage());
				log.error(message, e);
				System.err.println(message);
				System.exit(1);
			}

			List<Resource> services = registry.getRegisteredServiceNodes().toList();
			for (Resource service: services) {
				try {
					log.info(String.format("updating service %s", service));
					registry.registerService(service.getURI());
				} catch (SADIException e) {
					log.error(String.format("error updating service %s: %s", service, e.getMessage()), e);
				}
			}
		} catch (SADIException e) {
			String message = String.format("error contacting registry: %s", e.getMessage());
			log.error(message, e);
			System.err.println(message);
			System.exit(1);
		} finally {
			if (registry != null)
				registry.getModel().close();
		}
	}
}
