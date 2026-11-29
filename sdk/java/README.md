# TenIO Java Client SDK

A standalone Java client for TenIO Core 1.1.0. The SDK runs on Java 7 and newer, registers events explicitly, and lets the application choose the thread that receives callbacks. Use it in a console application, Swing tool, LibGDX game or another Java framework.

| Module | Purpose | Runtime |
| --- | --- | --- |
| `sdk` → `tenio-client` | TCP, TLS, WebSocket, UDP, Zero/MessagePack, HTTP, state and recovery helpers | Java 7+, bundled MessagePack |
| `tools` → `tenio-client-tools` | Console, native-style Swing window and executable example-14 walkthrough | Java 7+, SDK |
| `compatibility-tests` | Core serializer interoperability and real server walkthroughs | Java 21 server; selectable client JVM |

## TenIO repositories

The SDK connects Java applications to TenIO servers. These repositories provide the framework, server modules, examples and a complete application using the SDK:

| Repository | Purpose |
| --- | --- |
| [TenIO](https://github.com/congcoi123/tenio) | Main framework repository and entry point for the TenIO ecosystem. |
| [TenIO Core](https://github.com/congcoi123/tenio-core) | Multiplayer server runtime: networking, players, rooms, events, client commands, scheduling and profiles. This SDK targets Core **1.1.0**. |
| [TenIO Common](https://github.com/congcoi123/tenio-common) | Shared utilities and Zero/MessagePack data serialization. The SDK includes a Java 7 port of its data layer. |
| [TenIO Engine](https://github.com/congcoi123/tenio-engine) | Game development utilities, including entity/component systems, state machines and steering behaviors. |
| [TenIO Java Client SDK](https://github.com/congcoi123/tenio-java-client-sdk) | This repository: the standalone Java 7+ SDK and its console/Swing client tools. |
| [TenIO Examples](https://github.com/congcoi123/tenio-examples) | Runnable server examples. Example 14 demonstrates SDK integration, commands, rooms, discovery, state and recovery. |
| [TenIO Draw](https://github.com/tengames/tenio-draw) | Collaborative drawing application with a TenIO server, a LibGDX desktop client using the SDK, and a TeaVM browser client using the SDK Zero codec over WebSocket. |

Server modules are separate from the client SDK; Java client applications do not need to depend on Core or Engine.

## Build and install

Build the SDK with JDK 17 and Maven 3.9+. `--release 7` checks both Java syntax and standard-library API compatibility. Applications running the resulting JARs need Java 7+, not the build JDK. The separate server examples and compatibility-test module require Java 21. Switch JAVA_HOME when moving between the SDK build and server verification.

```sh
mvn -f sdk/pom.xml -Dgpg.skip=true clean install
mvn -f tools/pom.xml -Dgpg.skip=true clean install
```

This creates the SDK binary, source and JavaDoc JARs under `sdk/target/`. There is no root POM. `sdk/pom.xml` and `tools/pom.xml` are independent Maven projects. Build the SDK first because tools depend on it. Tools artifacts, including the executable `jar-with-dependencies`, are created under `tools/target/`. The SDK JAR bundles and relocates its Java 7-compatible MessagePack library. No extra runtime JAR
is needed alongside `tenio-client-1.0.0.jar`. The source build resolves that library through Maven.

After installing locally, add:

```xml
<dependency>
  <groupId>io.github.congcoi123</groupId>
  <artifactId>tenio-client</artifactId>
  <version>1.0.0</version>
</dependency>
```

To publish using the same `central` credentials and GPG setup as TenIO Core, run with JDK 17:

```sh
mvn -f sdk/pom.xml clean deploy
mvn -f tools/pom.xml clean deploy
```

Both artifacts publish self-contained POMs without a parent. In IntelliJ, link `sdk/pom.xml` and `tools/pom.xml` as Maven projects; remove the old root Maven project if it was previously linked.

## Shared Common data layer

Zero and MessagePack serialization now reuse the supplied TenIO Common data sources, ported to
Java 7 under SDK packages. The SDK no longer maintains independent wire codecs. Existing
`DataMap`/`DataArray` calls remain supported, and native `ZeroMap`, `ZeroArray` and `MsgPackMap`
roots can be sent directly. Events are still registered manually.

See the [Common data port guide](docs/common-data-port.md) for native-container examples, package
mapping, source provenance, bounds and Java 7 adaptations. Third-party licensing is described in
[notices](THIRD-PARTY-NOTICES.md).

## Connect and register events

The SDK does not scan classes or use event annotations. Register each listener explicitly, then pump events from one application thread. A successful transport connection does not automatically log a player in: login is an application protocol.

```java
final TenioClient client = new TenioClient();

client.addEventListener(ClientEvent.Type.CONNECTED, new ClientListener() {
  @Override
  public void onEvent(ClientEvent event) {
    try {
      // The example-14 server accepts this demonstration login field.
      client.send(new DataMap().putString("name", "Alice"));
    } catch (IOException exception) {
      exception.printStackTrace();
    }
  }
});

Subscription messages = client.addEventListener(ClientEvent.Type.MESSAGE,
    new ClientListener() {
      @Override
      public void onEvent(ClientEvent event) {
        System.out.println(DebugText.format(event.getMessage().getData()));
      }
    });

client.addEventListener(ClientEvent.Type.ERROR, new ClientListener() {
  @Override
  public void onEvent(ClientEvent event) {
    // Decide whether to reconnect or show an error; there is no automatic retry.
    System.err.println(event.getReason());
  }
});

client.connect(ClientOptions.Builder.newInstance("tcp://localhost:8032")
    .setWireFormat(WireFormat.ZERO)
    .build());

// Call repeatedly from the application loop, Swing timer or game render thread.
client.pollEvents(100);

// Later, during application teardown:
messages.remove();
client.close();
```

Imports are in `com.tenio.client`, `com.tenio.client.data`, `com.tenio.client.codec` and `com.tenio.client.util`, with `java.io.IOException`. The last two statements belong in teardown, not immediately after the first pump in a running application.

Callbacks run only inside `pollEvents`; keep them short. `disconnect()` closes the current connection and permits another `connect()`. `close()` permanently disposes the client. Neither method waits for a server acknowledgement. Workers are daemon threads; console applications must keep their own event loop alive.

## LibGDX integration

Keep the SDK in the shared game module; the Swing tools are a separate optional artifact. Register listeners in `create()`, call `client.pollEvents(100)` from `render()`, and call `client.close()` from `dispose()`. This keeps Scene2D and game state changes on the render thread without an SDK dependency on LibGDX. If another thread owns event pumping, marshal game changes through the framework dispatcher yourself. Android/iOS packaging and TLS providers remain the responsibility of that platform's build; JVM compatibility tests do not replace device testing.

## Payloads and commands

```java
DataMap request = new DataMap()
    .putString("text", "Hello TenIO")
    .putInteger("score", 42);
boolean queued = client.sendCommand((short) 1, request);
```

`queued` means admitted to the local writer queue. It is not a delivery acknowledgement. A false result means local backpressure; the application decides whether to retry, replace or discard the request.

`sendCommand` copies the top-level fields and adds short `op`. This matches the example policy. A server using another `ClientCommandPolicy` should use `send()` with its own envelope. Command codes, login fields, heartbeat operations and recovery credentials belong to the application, not the transport protocol.

`DataMap` and `DataArray` support null, booleans, byte/short/int/long, float/double, strings, nested maps/arrays and typed primitive/string arrays. Zero preserves explicit numeric widths; MessagePack may normalize integer widths. Integral getters check range and reject floating-point truncation. MessagePack requests require a map root to match Core. Collections are mutable and should not be changed concurrently with serialization. Treat received payloads as read-only when several listeners share them.

## Default behavior and extension points

| API / behavior | Default | How to change it |
| --- | --- | --- |
| `ClientOptions.Builder` | Zero format | `setWireFormat(WireFormat.MESSAGE_PACK)` |
| Stream endpoint | Explicit URI | `tcp://host:port`, `tls://host:port`, `ws://host/path`, `wss://host/path` |
| TCP/TLS port | Required | Supply the port in the URI |
| WS/WSS port | 80/443 | Supply a different URI port |
| Connect and handshake timeout | 5,000 ms | `setConnectTimeoutMillis()`; OS DNS and socket writes have separate lifecycle behavior |
| Packet bound | 1 MiB; maximum configurable 16 MiB; nesting depth 64 | `setMaximumPacketBytes()` |
| Outbound admission | 128 queued messages and 4 MiB per transport; byte bound includes the active write | `setOutboundLimits()`; byte limit must accommodate the packet bound plus framing |
| Callback queue | 512 events; no worker dispatches callbacks | `new TenioClient(capacity)` and regular `pollEvents(maximum)` |
| Event overflow | Closes the affected connection; preserves bounded terminal diagnostics | Pump more often or increase the queue; inspect statistics |
| Reconnect | Explicit, after disconnect/failure | Application retry policy using a fresh `connect()` |
| Subscription | Explicit registration; duplicate listener registration is idempotent | `Subscription.remove()` or `removeEventListener()` |
| Listener failure | Isolated; retained by `getLastError()` and queued once as `ERROR` | Handle diagnostics and keep callbacks short |
| Login, room, chat and application command schema | No automatic requests | Application-owned messages and command handlers |
| Stream heartbeat | Disabled | `startHeartbeat(intervalMillis, payloadFactory)` after login |
| UDP NAT keepalive | Disabled | `startUdpKeepAlive(intervalMillis, payloadFactory)` after registration |
| UDP registration | Default Core `d` body; subsequent packets contain integer `u` plus `d` | `sendUdpRaw()` for an application-specific datagram policy |
| UDP delivery | Unreliable, unordered, peer-filtered socket | Add application sequence/acknowledgement logic where required |
| UDP with WebSocket | Rejected: current Core associates UDP with TCP/TLS sessions | Use TCP/TLS for a UDP-capable player session |
| Compression | No automatic outgoing compression | `setCompression(new ZlibCompression(), thresholdBytes)` matching the server; threshold 0 disables outgoing compression |
| Packet encryption | No built-in algorithm or keys | `setEncryption(PayloadTransform)` matching the server |
| TLS/WSS | Platform trust store, hostname checks, TLS 1.2+ | `setSslSocketFactory()` with the intended trust store |
| WebSocket | Binary messages; masked frames up to 64 KiB; outbound messages up to 1 MiB including the TenIO header; bounded inbound fragments/control frames | No negotiated extensions/subprotocols; close/disconnect tears down the socket |
| HTTP | Explicit synchronous GET/POST, bounded body, no redirect following | `HttpClient.request()` with timeout and size bounds; run off UI/render thread |
| State mirror | Explicit snapshot, consecutive deltas, gap/reset requests snapshot | Application routes responses to `ReplicatedStateView` |
| Recovery | In-memory credentials and applied cursor; no automatic login/replay/persistence | Application adapter through `RecoveryState.Protocol` |
| Debug formatting | Credential-like fields redacted; strings, depth and output bounded | `DebugText.format()`; custom displays must preserve credential privacy |

## Core 1.1.0 compatibility

The SDK retains its independent `1.0.0` artifact version. Server-side compatibility checks use
`tenio-core:1.1.0` and `tenio-examples:1.1.0`; applications do not depend on those server artifacts.
Existing listener registration and event pumping remain explicit, with no annotation scanning.

| Core rule | Client behavior |
| --- | --- |
| Automatic commands require an application `ClientCommandPolicy` | Send the envelope expected by that policy. Example 14 uses a short `op` field; the SDK does not reserve application command fields. |
| WebSocket frames are limited to 64 KiB and messages to 1 MiB | The SDK splits outgoing binary messages into masked binary/continuation frames. The message bound includes the TenIO header; increasing the local packet option does not raise Core's limit. |
| UDP may be rejected at 75% outbound occupancy | UDP responses can be lost under congestion. Use application sequence/retry logic or TCP when appropriate. |
| Delivery modes control server queue admission, replacement and expiry | No extra SDK wire field or end-to-end acknowledgement is implied. The showcase exercises the three modes. |
| Main-connection keepalive uses reliable reads | Configure TCP heartbeats independently of UDP NAT keepalives. Neither timer starts until requested by the application. |
| Recovery, directory and state payloads are application-defined | Example 14 supplies adapters and serialization; the SDK does not assume a universal server application protocol. |

## TCP heartbeat and UDP keepalive

These are independent clocks. A TCP heartbeat keeps the primary reliable connection active; UDP keepalive refreshes the NAT mapping. UDP traffic and server writes do not refresh the Core primary TCP read deadline.

Start stream heartbeats **after successful application login**, and UDP keepalive **after authenticated registration**:

```java
client.startHeartbeat(5000, new KeepAlivePayload() {
  @Override
  public Object create() {
    return new DataMap().putShort("op", (short) 12);
  }
});

// After opening UDP, validating the registration reply and setting its convey ID:
client.startUdpKeepAlive(10000, new KeepAlivePayload() {
  @Override
  public Object create() {
    return new DataMap().putShort("op", (short) 12);
  }
});
```

Operation 12 is specific to example 14. The SDK never assumes a server heartbeat opcode. Factories run on daemon scheduler threads and must be fast and thread-safe. A null result skips one attempt. Stream attempts start after one interval; UDP attempts start immediately. Closing/replacing a connection cancels its tasks, and late factory results cannot be sent into a replacement connection. A stream factory failure closes that stream; a UDP factory failure reports an error and allows later UDP attempts. Restart stream heartbeat after successful recovery and re-register UDP with its fresh token/convey ID.

The example uses GameBox's separate 5-second stream and 10-second UDP cadence with a 30-second server primary-read timeout. The core scan is scheduler-owned, not implemented by an SDK server-side executor.

## Test clients

```sh
# Native operating-system look and feel, statistics table, command input and output.
java -jar tools/target/tenio-client-tools-1.0.0-jar-with-dependencies.jar

# Console client; enter help for commands.
java -jar tools/target/tenio-client-tools-1.0.0-jar-with-dependencies.jar --console
```

The window supports Up/Down command recall and `clear`. Connection and HTTP actions run away from Swing's event thread. Diagnostic output is bounded; credential-bearing commands are excluded from window history. The generic tools do not assume an application's login/heartbeat schema.

```text
connect tcp://localhost:8032 zero
login Alice
command 1 text:string="Hello SDK"
command 6
command 7
command 8
stats
http http://localhost:9999/ping
clear
```

Typed fields use `key:type=value`; supported types are `string`, `boolean`, `byte`, `short`, `int`, `long`, `float`, `double`, `null`, and `hex`. `help` lists UDP setup and raw send commands. The finite walkthrough below handles credential-based registration and recovery programmatically without printing tokens.

## Example 14: one end-to-end application

Apply the accompanying changed files to the updated `tenio-examples` repository. Install TenIO Core 1.1.0 locally, then build the examples with Java 21:

```sh
mvn clean install
java -Dlog4j.configurationFile=log4j2.sdk-showcase.xml -cp target/tenio-examples-1.1.0-jar-with-dependencies.jar com.tenio.examples.example14.TestServerSdkShowcase configuration.example14.xml
```

Run these commands from the examples directory. The dedicated INFO logger avoids dumping the demonstration's authentication payloads. Start the SDK walkthrough in another terminal; this client can run under Java 7:

```sh
java -jar tools/target/tenio-client-tools-1.0.0-jar-with-dependencies.jar --showcase tcp://localhost:8032 http://localhost:9999/ping zero
java -jar tools/target/tenio-client-tools-1.0.0-jar-with-dependencies.jar --showcase tcp://localhost:8032 http://localhost:9999/ping msgpack
java -jar tools/target/tenio-client-tools-1.0.0-jar-with-dependencies.jar --showcase ws://localhost:8033/websocket http://localhost:9999/ping zero
```

| Example capability | What the walkthrough checks |
| --- | --- |
| Explicit events and login | Two independently registered SDK clients connect and log in |
| Client commands and execution | Application policy, named commands, session/room/inline/concurrent handlers |
| Rooms and channels | Create/join/leave, room chat and channel chat |
| Command protection | Burst rejection and accepted/rejected counters |
| Discovery | Bounded public room directory and short-lived subscription lifecycle |
| Replicated state | Snapshot, owner-writable ready flag, revision delta and stale-write handling |
| Delivery | Important, replaceable and best-effort response paths; not a congestion benchmark |
| Recovery | Disconnect, credential-based reconnect, rotated token and restored state |
| TCP and UDP | Token-authenticated UDP registration, convey ID, UDP-only echo, fresh registration after recovery |
| HTTP | Core `/ping` endpoint |
| Scheduler | Counter advanced by an annotated server job |
| Server diagnostics | Configuration enables metrics, monitor, history and performance profiles; monitor opens only on graphical desktops |

The server accepts a local demonstration name rather than real account authentication. Its room/channel/ready protocol is an example, not a mandatory SDK command vocabulary. Recovery snapshots are application-defined; this demo does not claim durable replay or automatic recovery of arbitrary game state.

## License

[MIT](LICENSE).
