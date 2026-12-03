# @TITLE@

@DESCRIPTION@

This starter shares one in-memory board among local demo guests. The TenIO server owns edits and publishes
revisioned snapshots. Desktop and web run the same LibGDX client with platform-specific networking.

**Server mode:** @SERVER_RUNTIME@. @SERVER_OWNERSHIP@

| Maven module | Responsibility |
| --- | --- |
| `shared` | Protocol fields, command codes and board dimensions |
| `server` | Server launcher, connection events, command routing and authoritative board |
| `client-core` | LibGDX board, input, state display and transport contract |
| `client-desktop` | LWJGL3 launcher and official TenIO Java Client SDK using TCP/Zero |
| `client-web` | TeaVM launcher and browser WebSocket transport using MessagePack |

## Run locally

Install JDK 21, Maven 3.9 or newer, and Python 3. Open the directory containing the root `pom.xml`.
From that directory, build the Maven modules and start the server:

```sh
mvn clean install
@SERVER_RUN_COMMAND@
```

Open two more terminals in the project root:

```sh
# Terminal 2 · desktop
mvn -pl client-desktop exec:java

# Terminal 3 · build and serve the browser client
mvn -pl client-web exec:java
python -m http.server 8080 --directory client-web/target/webapp
```

On macOS, set `MAVEN_OPTS="-XstartOnFirstThread"` for the desktop command. Open
[localhost:8080](http://localhost:8080). The browser connects to `ws://127.0.0.1:8033/` by default. Both clients
should show revision 0 on a new server. @ACTION@. Verify both clients update. Press **R** on desktop or click
**Connect** in the browser to rejoin and get a fresh snapshot.

### Run in IntelliJ IDEA

Import the root `pom.xml` as a Maven project. In **Run → Edit Configurations**, set **Working directory** to the absolute path of the generated project root. The default `config/server.xml` path resolves from this directory.

| Run configuration | Main class | Use classpath of module |
| --- | --- | --- |
@SERVER_IDE_ROW@
| Desktop | `@PACKAGE@.desktop.DesktopLauncher` | `@SLUG@-client-desktop` |

@SERVER_IDE_NOTE@

Enable **Allow multiple instances** on the desktop configuration to test multiple guests. Keep one server instance
per port. To build for the browser, run the Maven command above. `WebLauncher` is an entry point for compiled
JavaScript and must run in the browser. After client code changes, run `mvn install` and rebuild the browser bundle.

The Maven build uses TenIO Core 1.2.1, Java SDK 1.0.0 and LibGDX 1.14.2. If the TenIO artifacts cannot be resolved,
check their publication status. To build from source, install the matching release of
[TenIO Core](https://github.com/congcoi123/tenio-core) first with `mvn -Dgpg.skip=true install`. If you selected
an integration, run the same goal with `-f` pointing to its POM under Core's `integrations/` directory.
Reload the generated Maven project in IntelliJ after the install. The
[TenIO Java Client SDK](https://github.com/congcoi123/tenio-java-client-sdk) has its own `sdk/pom.xml`.

## Build further

See [Commands and events](docs/COMMANDS-AND-EVENTS.md) for component registration, routing policy and manual SDK listeners.
Read [AGENTS.md](AGENTS.md) and the included **@SKILL@** skill. Start by implementing one additional interaction and
trying it in both clients. Maven `validate` runs Checkstyle.

The server binds to loopback by default. Before hosting remotely, add application authentication and authorization,
choose durable persistence and recovery semantics, and configure TLS/WSS. GitHub Pages can serve the contents of
`client-web/target/webapp` over HTTPS. Enter the reachable WSS endpoint in the browser's connection field. Host the
Java server separately.
