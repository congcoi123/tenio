# Example 17 · Quarkus and TenIO

Quarkus CDI creates the TenIO login handler, routing policy, and greeting command. The command gets its service through constructor injection. A CDI producer gives the adapter those same instances. The server listens on `127.0.0.1:8034`.

## Build and run

Use Java 21. If you are building TenIO from source, install Core and the Quarkus adapter from the Core repository:

```sh
mvn -Dgpg.skip=true install
mvn -f integrations/quarkus/pom.xml -Dgpg.skip=true install
```

From [`integrations/example17`](../integrations/example17), package and run the JVM application.

```sh
mvn clean package
java -jar target/quarkus-app/quarkus-run.jar
```

In IntelliJ, import `integrations/example17/pom.xml` and run the Maven `package` goal. In **Run → Edit Configurations**, create a **JAR Application** configuration for `integrations/example17/target/quarkus-app/quarkus-run.jar`. Set **Working directory** to the absolute path of `tenio-examples/integrations/example17`.

The `tenio.config=configuration.example17.xml` setting in `src/main/resources/application.properties` resolves relative to that working directory.

## Send a command

From a second terminal at the example directory, run the dedicated Example 17 SDK client. It defaults to `tcp://127.0.0.1:8034`.

```sh
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=com.tenio.examples.example17.GreetingClient" "-Dexec.args=Bob"
```

In IntelliJ, run `com.tenio.examples.example17.GreetingClient` with the `tenio-example17` module classpath and program argument `Bob`. To connect to a different address, pass the TCP URL as the second argument.

The client logs in and sends command `1`. Its reply is `Hello from Quarkus, Bob`. The greeting comes from the Quarkus application's `example17.greeting` property. Press Ctrl+C in the server terminal to shut down Quarkus and TenIO.
