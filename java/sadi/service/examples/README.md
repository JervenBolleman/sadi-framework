# Running the "Hello, World" SADI example service

This shows the fastest way to get a real SADI service up and running
locally, using the simplest example in this module:
[`HelloWorldServiceServlet`](src/main/java/org/sadiframework/service/example/HelloWorldServiceServlet.java).
It reads a `foaf:name` off the input and attaches a `hello:greeting` to the
output — nothing more.

## Prerequisites

- Java 21
- Maven
- The following modules installed to your local `~/.m2` repository (one-time
  setup, in this order, from the repo root):

  ```
  cd sadi.parent        && mvn install -DskipTests -DskipITs
  cd ../sadi.common      && mvn install -DskipTests -DskipITs
  cd ../sadi.client      && mvn install -DskipTests -DskipITs
  cd ../sadi.service.tester && mvn install -DskipTests -DskipITs
  cd ../sadi.service     && mvn install -DskipTests -DskipITs
  cd ../sadi.webapp      && mvn install -DskipTests -DskipITs
  ```

## 1. Start the service

From this directory (`sadi.service.examples`):

```
mvn jetty:run
```

This runs in the foreground on <http://localhost:8180/>, with the Hello
World service mapped to:

```
http://localhost:8180/hello
```

Press `Ctrl+C` to stop it, or run `mvn jetty:stop` from another terminal.

## 2. Look at the service description

A plain `GET` returns the service's self-description (inputs, outputs, and
an example test case) as RDF:

```
curl http://localhost:8180/hello
```

## 3. Call it

SADI services are invoked by `POST`ing RDF/XML input and reading back
RDF/XML output. This module ships the input fixture the service's own test
suite uses, so you can call it immediately:

```
curl -X POST -H "Content-Type: application/rdf+xml" \
  --data-binary @src/main/webapp/t/hello.input.1.rdf \
  http://localhost:8180/hello
```

Expected output:

```xml
<rdf:RDF
    xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
    xmlns:hello="http://sadiframework.org/examples/hello.owl#">
  <hello:GreetedIndividual rdf:about="http://sadiframework.org/examples/hello-input.rdf#1">
    <hello:greeting>Hello, Guy Incognito!</hello:greeting>
  </hello:GreetedIndividual>
</rdf:RDF>
```

That's it — you have a running SADI service that accepts arbitrary RDF
input describing a named individual, and returns RDF asserting a greeting
for it. The same pattern (`mvn jetty:run`, then `POST` RDF/XML, get RDF/XML
back) applies to every other service in this module.
