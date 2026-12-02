# Example 17 · Quarkus and TenIO

Quarkus CDI creates the TenIO login handler, routing policy, and greeting command. The command gets its service through constructor injection. A CDI producer gives the adapter those same instances. The server listens on `127.0.0.1:8034`.

## Build and run

Use Java 21. If you are building TenIO from source, install Core and the Quarkus adapter from the Core repository:

```sh
mvn -Dgpg.skip=true install
mvn -f integrations/quarkus/pom.xml install
```

From the Examples repository root, package and run the JVM application.

```sh
mvn -f integrations/example17/pom.xml clean package
java -jar integrations/example17/target/quarkus-app/quarkus-run.jar
```

Example 17 has its own Maven project for Quarkus build-time augmentation. Keep the Examples root as the server's working directory so it finds `configuration.example17.xml`. For IntelliJ, add `integrations/example17/pom.xml` as a Maven project and use the Maven `package` goal, then launch the packaged JAR from the repository root.

## Send a command

From a second terminal at the repository root, run the dedicated Example 17 SDK client. It defaults to `tcp://127.0.0.1:8034`.

```sh
mvn -f integrations/example17/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=com.tenio.examples.example17.GreetingClient" "-Dexec.args=Bob"
```

In IntelliJ, run `com.tenio.examples.example17.GreetingClient` with the `tenio-example17` module classpath and program argument `Bob`. To connect to a different address, pass the TCP URL as the second argument.

The client logs in and sends command `1`. Its reply is `Hello from Quarkus, Bob`. The greeting comes from the Quarkus application's `example17.greeting` property. Press Ctrl+C in the server terminal to shut down Quarkus and TenIO.
