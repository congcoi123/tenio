# Example 18 · Vert.x and TenIO

Deploying `TenioVerticle` starts the TCP server on `127.0.0.1:8035`. The greeting command sends a request to a Vert.x event bus consumer and forwards its reply to the TenIO client. The TenIO deployment runs startup and shutdown on a worker thread.

Use Java 21. When building TenIO from source, follow the [local installation steps](../README.md#framework-integration-examples). Run both commands from [`integrations/example18`](../integrations/example18), in separate terminals.

```sh
mvn compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.tenio.examples.example18.VertxGameApplication
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.tenio.examples.example18.GreetingClient "-Dexec.args=Bob"
```

The client prints `Hello from Vert.x, Bob`. Press Ctrl+C in the server terminal to close Vert.x and stop TenIO.

In IntelliJ, import `integrations/example18/pom.xml` and run `VertxGameApplication` with JDK 21 and the `tenio-example18` module. In **Run → Edit Configurations**, set **Working directory** to the absolute path of `tenio-examples/integrations/example18`. Leave **Program arguments** empty to use the launcher's default `configuration.example18.xml`, which resolves relative to that working directory.

To connect from the IDE, run `com.tenio.examples.example18.GreetingClient` with program argument `Bob`. The client defaults to `tcp://127.0.0.1:8035`. Pass a TCP URL as the second argument to override it.
