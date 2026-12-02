<p align="center">
  <img src="assets/tenio-github-logo.png" alt="TenIO">
</p>

<p align="center">
  <strong>Build multiplayer games with Java.</strong><br>
  Event-driven servers · TCP, UDP, WebSocket & HTTP · Java 21+
</p>

<p align="center">
  <a href="https://central.sonatype.com/artifact/io.github.congcoi123/tenio-core"><img src="https://img.shields.io/maven-central/v/io.github.congcoi123/tenio-core.svg" alt="Maven Central"></a>
  <a href="https://central.sonatype.com/artifact/io.github.congcoi123/tenio-client"><img src="https://img.shields.io/maven-central/v/io.github.congcoi123/tenio-client.svg?label=Java%20SDK" alt="Java Client SDK on Maven Central"></a>
  <a href="https://javadoc.io/doc/io.github.congcoi123/tenio-core"><img src="https://javadoc.io/badge2/io.github.congcoi123/tenio-core/javadoc.svg" alt="Javadoc"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue.svg" alt="MIT license"></a>
  <a href="CONTRIBUTING.md"><img src="https://img.shields.io/badge/PRs-welcome-brightgreen.svg" alt="Contributions welcome"></a>
  <a href="https://discord.gg/ybkNU87Psy"><img src="https://img.shields.io/discord/1146091189456613407?logo=discord&logoColor=white" alt="Discord community"></a>
</p>

<p align="center">
  <a href="#quick-start">Quick start</a> ·
  <a href="#framework-integrations">Framework integrations</a> ·
  <a href="#tenio-workbench">Workbench</a> ·
  <a href="#official-java-client-sdk">Java Client SDK</a> ·
  <a href="https://github.com/congcoi123/tenio-examples">Examples</a> ·
  <a href="https://github.com/congcoi123/tenio-core#readme">Core guide</a> ·
  <a href="https://github.com/congcoi123/tenio/wiki">Wiki</a>
</p>

# TenIO

TenIO is an open-source Java NIO framework for multiplayer game servers. Handle player connections, rooms, messages, and game logic through Java classes and annotations. Choose the transports your game needs, then add monitoring and diagnostics through startup profiles. Run TenIO standalone or embed it in a Spring Boot, Micronaut, Quarkus, or Vert.x application.

Use **TenIO Core 1.2.0** for the server and the official **TenIO Java Client SDK 1.0.0** for Java applications. The SDK supports Java 7+ and integrates with LibGDX, console applications, Swing and other Java frameworks. Explore the runnable examples to learn the networking flow.

## What you can build with

| Area | What TenIO provides |
| --- | --- |
| Networking | TCP, UDP, WebSocket, and HTTP support for game traffic and service endpoints. |
| Game server lifecycle | Player sessions, rooms, channels, and event handlers for connection and gameplay flows. |
| Application structure | Components, dependency injection, bean factories, and startup profiles. |
| Framework integrations | Host-managed startup and shutdown, with game handlers that can use application services. |
| Commands | Annotated client commands with optional names, descriptions, and per-player rate limits; extensible system commands. |
| Scheduling | `@Scheduled` methods with intervals or cron expressions, optional thread names, and profile selection. |
| Operations | A local desktop monitor, live statistics, player charts, session and room inspection, and queue diagnostics. |
| Investigation | Optional operational history for disconnects, reconnect outcomes, and outbound queue pressure transitions. |
| Game logic | Engine utilities, finite state machines, entity/component/system examples, and movement simulations. |
| Extension points | Custom connection filters, request and packet policies, compression, and encryption implementations. |

## See it in action

### Games built with TenIO

| Game Box Online | Gold Miner Online | Brick Game Online |
| :---: | :---: | :---: |
| [<img src="assets/game-box-online-logo.png" width="100" alt="Game Box Online">](https://www.youtube.com/watch?v=yLo2TRYd7Yw) | [<img src="assets/gold-miner-online-logo.png" width="100" alt="Gold Miner Online">](https://www.youtube.com/watch?v=BBv5IQFHLjc) | [<img src="assets/retro-brick-online-logo.png" width="100" alt="Brick Game Online">](https://www.youtube.com/watch?v=nojkJMAfG6Y) |

### Movement simulation

![TenIO movement simulation from example 4](assets/movement-simulation-example-4.gif)

## TenIO Workbench

Generate a TenIO and LibGDX starter for a multiplayer game or collaborative app. Choose a template and server mode, set the project name and Java package, and download a Maven project with a TenIO server, a shared LibGDX client, desktop and web launchers, and a guide for continuing with a coding agent.

[Open TenIO Workbench](https://congcoi123.dev/tenio-workbench) · [View the GitHub repository](https://github.com/congcoi123/tenio-workbench)

## Quick start

Install **JDK 21+** and **Maven**. To run an example server:

```sh
git clone https://github.com/congcoi123/tenio-examples.git
cd tenio-examples
mvn test package
java -jar target/tenio-examples-1.2.0-jar-with-dependencies.jar configuration.example1.xml
```

The assembled JAR starts example 1's login server. For the official SDK walkthrough, follow [example 14](https://github.com/congcoi123/tenio-examples#example-14-standalone-java-client-sdk), which provides a matching application protocol and server entry point.

TCP uses port **8032** unless the example configuration says otherwise. Start the server before connecting the SDK and run separate examples in separate JVMs. See the [examples README](https://github.com/congcoi123/tenio-examples#readme) for entry points and configuration files.

If Maven cannot resolve the TenIO artifacts, install the matching releases locally before building the examples. Install `tenio-common:1.0.0`, `tenio-core:1.2.0`, and `tenio-engine:1.0.0` in that order with `mvn -Dgpg.skip=true install`. If needed, install the [Java Client SDK 1.0.0](#official-java-client-sdk) from its `sdk/pom.xml`.

The examples build also uses the Spring Boot, Micronaut, and Vert.x integrations. If Maven cannot resolve them, install them from the `tenio-core` repository root:

```sh
mvn -f integrations/spring-boot/pom.xml -Dgpg.skip=true install
mvn -f integrations/micronaut/pom.xml -Dgpg.skip=true install
mvn -f integrations/vertx/pom.xml -Dgpg.skip=true install
```

For the separate Quarkus example, follow the [Example 17 walkthrough](https://github.com/congcoi123/tenio-examples/blob/master/docs/example17.md).

### Run TenIO standalone

```xml
<dependency>
    <groupId>io.github.congcoi123</groupId>
    <artifactId>tenio-core</artifactId>
    <version>1.2.0</version>
</dependency>
```

The application entry point is a regular Java class:

```java
import com.tenio.core.ApplicationLauncher;
import com.tenio.core.bootstrap.annotation.Bootstrap;

@Bootstrap
public final class SimpleServer {
  public static void main(String[] args) {
    ApplicationLauncher.run(SimpleServer.class);
  }
}
```

Add `@EventHandler` classes that implement the events your application needs. For example, receive login events and send a greeting:

```java
import com.tenio.core.bootstrap.annotation.EventHandler;
import com.tenio.core.entity.Player;
import com.tenio.core.handler.AbstractHandler;
import com.tenio.core.handler.event.EventPlayerLogin;

@EventHandler
public final class WelcomeHandler extends AbstractHandler implements EventPlayerLogin<Player> {
  @Override
  public void onPlayerLogin(Player player) {
    var message = map().putString("welcome", "Welcome, " + player.getIdentity());
    response().setContent(message).setRecipientPlayer(player).write();
  }
}
```

Place the handler in the bootstrap's scanned package. This handler responds after login; [example 1](https://github.com/congcoi123/tenio-examples/tree/master/src/main/java/com/tenio/examples/example1) shows the connection and login flow. The [core guide](https://github.com/congcoi123/tenio-core#all-supported-events) lists supported event interfaces.

## Framework integrations

Embed TenIO in the same JVM as your application. The host starts and stops TenIO with its own lifecycle. TenIO handles game networking, sessions, events, and client commands. Game handlers can call services from the host application, such as a Spring-managed leaderboard backed by a database.

All integration artifacts use the Maven group ID `io.github.congcoi123` and version **1.2.0**. Each brings in TenIO Core **1.2.0** transitively. The combinations below were verified with **JDK 21**.

| Framework | Verified version | Maven artifact | How it connects to TenIO | Runnable example |
| --- | --- | --- | --- | --- |
| [Spring Boot](https://github.com/congcoi123/tenio-core/tree/master/integrations/spring-boot) | 4.2.0 | `tenio-spring-boot-starter` | Spring discovers handlers through the starter's composed annotations and injects application services. | [15 · Leaderboard with TCP, HTTP, JPA, and H2](https://github.com/congcoi123/tenio-examples/blob/master/docs/example15.md) |
| [Micronaut](https://github.com/congcoi123/tenio-core/tree/master/integrations/micronaut) | 4.9.4 | `tenio-micronaut` | The Micronaut context supplies its managed handlers and services. | [16 · Greeting command with an injected service](https://github.com/congcoi123/tenio-examples/blob/master/docs/example16.md) |
| [Quarkus](https://github.com/congcoi123/tenio-core/tree/master/integrations/quarkus) | 3.33.5 (JVM mode) | `tenio-quarkus` | Quarkus creates CDI beans and supplies them to TenIO through `TenioComponents`. | [17 · Greeting command with CDI](https://github.com/congcoi123/tenio-examples/blob/master/docs/example17.md) |
| [Vert.x](https://github.com/congcoi123/tenio-core/tree/master/integrations/vertx) | 5.0.12 | `tenio-vertx` | `TenioVerticle` manages TenIO startup and shutdown on Vert.x worker threads. | [18 · Greeting command using the Vert.x event bus](https://github.com/congcoi123/tenio-examples/blob/master/docs/example18.md) |

For a Spring Boot application, add the starter to your existing Maven project:

```xml
<dependency>
    <groupId>io.github.congcoi123</groupId>
    <artifactId>tenio-spring-boot-starter</artifactId>
    <version>1.2.0</version>
</dependency>
```

Choose the artifact that matches your host framework and follow its setup guide in the table. Use `tenio-core` directly for a standalone server.

## Inspect your server while you develop

Enable optional features through `profile` in the XML configuration's top-level `Server/Properties` section:

```xml
<Property name="profile">default,monitor,metrics,history</Property>
```

| Profile | What it enables |
| --- | --- |
| `default` | A conventional application profile name used by the bundled examples. Unrestricted components and baseline maintenance also run with other profile names. |
| `monitor` | Built-in system commands and the local admin window on a graphical desktop. |
| `metrics` | Scheduled player-count, bandwidth, and JVM metric events, plus a JVM deadlock scan. |
| `history` | Operational events for investigating disconnects, reconnects, and outbound queue pressure. |

Combine these with your own names, such as `world,metrics` or `development,monitor,history`. Profiles are case-sensitive and selected at startup. An annotation's profile names are OR alternatives; unrestricted annotations participate in every profile. Keep the XML `profile` property present. See the [core profile reference](https://github.com/congcoi123/tenio-core#built-in-profiles) for selection and storage details.

![TenIO local monitor with server statistics and command output](https://raw.githubusercontent.com/congcoi123/tenio-core/master/assets/tenio-core-admin-console-1.png)

The **Statistics** tab shows uptime, players, rooms, sessions, traffic, and packet-drop counters. The **Players** tab charts recent connected-player samples. Enter commands at the bottom; use **Up/Down** to recall them and `clear` to clear the output.

| Try this | Inspect |
| --- | --- |
| `help` | Available inspection and registered system commands. |
| `stats` | Refresh the statistics table. |
| `session 1` | Connection details, queue depth, and recorded drop or rejection counters. |
| `room 42` | Room details and members. |
| `network pressure` | Inbound and outbound queues at least 80% full. |
| `limits` | Accepted and rejected requests for rate-limited client commands. |
| `history 1` | Recent operational events for session 1, when `history` is enabled. |

Long lists show a preview. Add `all`, such as `network pressure all` or `history 1 all`, to open the full scrollable snapshot. Closing the monitor window leaves the server running.

Without a graphical monitor window, the `history` profile writes investigation records under `logs/history/`. The monitor is local; it does not open a remote administration endpoint. The old `enable-terminal-command` setting is replaced by the `monitor` profile.

[Example 11](https://github.com/congcoi123/tenio-examples#example-11-desktop-monitoring-and-custom-commands) demonstrates custom system commands, monitoring, history, and client command limits.

## Learn by example

| Start here | Explore |
| --- | --- |
| Examples 0–1 | Minimal servers, login, message handling, and codec extension points. |
| Examples 3 and 10 | TCP login with UDP registration and ZeroMap or MsgPack messages. |
| Examples 2, 4, and 5 | Finite state machines, movement simulation, and entity/component/system patterns. |
| Examples 6–8 | TCP echo load generation, WebSocket rooms, and HTTP requests. |
| Example 11 | Desktop monitoring and custom commands. |
| Example 12 | Profile-selected components, bean factories, field injection, and event handlers. |
| Example 13 | Command execution, recovery, room discovery, replicated state and response delivery. |
| Example 14 | Official Java SDK integration, manual listeners, transports, rooms and recovery. |
| [Examples 15–18](#framework-integrations) | Spring Boot, Micronaut, Quarkus, and Vert.x integrations. |

The [examples repository](https://github.com/congcoi123/tenio-examples) includes runnable servers, configurations and an official SDK walkthrough. Its sample compression and encryption classes are pass-through teaching placeholders. Add suitable implementations for your application.

For a Kotlin showcase, visit [Lonely Dragon](https://github.com/congcoi123/lonely-dragon).

## Official Java Client SDK

The [TenIO Java Client SDK](https://github.com/congcoi123/tenio-java-client-sdk) is the official Java client for TenIO. It runs on **Java 7+**, uses explicitly registered event listeners instead of annotation scanning, and lets the application choose the thread that dispatches callbacks.

| Capability | SDK support |
| --- | --- |
| Transports | TCP, TLS, WebSocket, UDP and an HTTP helper. |
| Payloads | Zero and MessagePack data containers and serialization. |
| Integration | Standalone Java, LibGDX, console applications and Swing; no dependency on a game framework. |
| Event dispatch | Register listeners manually and call `pollEvents()` from the application loop or render thread. |
| Connection lifecycle | Explicit connect/disconnect, configurable stream heartbeat and UDP keepalive, and application-driven recovery helpers. |
| Development tools | Console and native-style Swing tools in the SDK repository. |

Add the SDK to your **Java application's** `pom.xml` using its [Maven Central coordinates](https://central.sonatype.com/artifact/io.github.congcoi123/tenio-client/1.0.0):

```xml
<dependency>
    <groupId>io.github.congcoi123</groupId>
    <artifactId>tenio-client</artifactId>
    <version>1.0.0</version>
</dependency>
```

Maven resolves the dependency from Central without a custom repository. Client applications do not need Core or Engine as runtime dependencies. **Core 1.2.0 requires Java 21+; SDK 1.0.0 supports Java 7+.** Their release versions are independent.

Login fields, command envelopes and room messages belong to the application's protocol. The SDK does not automatically log in a player or choose gameplay commands. See the [SDK README](https://github.com/congcoi123/tenio-java-client-sdk#readme) for setup and listener examples, [example 14](https://github.com/congcoi123/tenio-examples#example-14-standalone-java-client-sdk) for an end-to-end walkthrough, and [TenIO Draw](https://github.com/tengames/tenio-draw) for a complete collaborative drawing application using the SDK on desktop.

## Project map

| Repository | Purpose |
| --- | --- |
| [tenio](https://github.com/congcoi123/tenio) | Project overview, showcases, and documentation. |
| [tenio-common](https://github.com/congcoi123/tenio-common) | Shared framework utilities. |
| [tenio-core](https://github.com/congcoi123/tenio-core) | Networking, sessions, rooms, events, configuration, scheduling, operations, and framework integrations. |
| [tenio-engine](https://github.com/congcoi123/tenio-engine) | Game-related handlers and engine utilities. |
| [tenio-examples](https://github.com/congcoi123/tenio-examples) | Runnable servers, configurations and feature demonstrations. |
| [tenio-java-client-sdk](https://github.com/congcoi123/tenio-java-client-sdk) | Official standalone Java 7+ SDK and console/Swing tools. |
| [tenio-workbench](https://github.com/congcoi123/tenio-workbench) | Browser-based project generator for TenIO and LibGDX. [Open the website](https://congcoi123.dev/tenio-workbench). |
| [tenio-draw](https://github.com/tengames/tenio-draw) | Collaborative drawing showcase with a TenIO server and SDK integration. |

## Documentation and community

- [Core guide](https://github.com/congcoi123/tenio-core#readme) and [API reference](https://javadoc.io/doc/io.github.congcoi123/tenio-core).
- [Java Client SDK guide](https://github.com/congcoi123/tenio-java-client-sdk#readme).
- [Wiki](https://github.com/congcoi123/tenio/wiki) and [documentation directory](documentations).
- [Report an issue](https://github.com/congcoi123/tenio/issues), read the [contributing guide](CONTRIBUTING.md), or join [Discord](https://discord.gg/ybkNU87Psy).

TenIO is available under the [MIT License](LICENSE).
