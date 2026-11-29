# Browser builds and verification

## Keep platform contracts separate

Use the official Java SDK transport on JVM clients. Build the web client with **native browser WebSocket and MessagePack**. Do not call JVM socket transports from TeaVM/browser code. Reuse official SDK containers and a browser-compatible MessagePack codec path; keep transport adaptation thin rather than recreating generic wire containers or a handwritten serializer.

Treat MessagePack/TeaVM compatibility as an early integration requirement. The Draw reference previously used Zero because general SDK `PacketCodec` could pull MessagePack internals using `sun.misc.Unsafe` into the TeaVM build. That is a known historical limitation, not permission to keep the web protocol on Zero. Inspect the current SDK's MessagePack codec and dependencies, isolate or adapt its portable serialization path where needed, and execute the compiled JavaScript against Core before building out the full UI. Preserve Java 7 compatibility if changing SDK source. If blocked, report the precise unsupported API and remaining work; do not declare web complete or silently downgrade the format.

Use the actual TenIO MessagePack packet header/framing, not the previous Zero header. Verify outgoing and incoming flags, format identifiers, message/fragment bounds and configured transforms. Bound payloads before allocation/copying. Test integer normalization, nested maps/arrays, Unicode, large IDs, booleans and binary snapshots against Common's server decoder and encoder. Do not assume symmetric client codec loopback proves server interoperability. Observe Core's supported MessagePack root types; use a map root unless the actual server explicitly supports another root.

Serve HTTPS pages with WSS and matching server/proxy TLS. Keep the static HTTP host separate from the game WebSocket endpoint. Do not disable certificate validation or assume a browser can use TCP/UDP sockets.

Run `WebBuildTool` on the JVM to compile the browser launcher. Run `WebLauncher` only in the browser; native `Window.current()` bindings fail on the JVM. Read the actual builder/backend configuration rather than guessing output directories.

With gdx-teavm 1.6.2 and LibGDX's default `new BitmapFont()`, register both classpath assets:

```java
.addAssets(new AssetFileHandle("com/badlogic/gdx/utils/lsans-15.fnt", FileType.Classpath))
.addAssets(new AssetFileHandle("com/badlogic/gdx/utils/lsans-15.png", FileType.Classpath))
```

Import backend-shared `AssetFileHandle` and `com.badlogic.gdx.Files.FileType`. Include resources through the backend asset machinery; copying only the PNG or bypassing its classpath index is insufficient. Verify a rendered login screen after a clean build. Compilation and codec loopback alone do not catch missing fonts.

For the Draw reference project, use its root as working directory:

```sh
mvn clean install
mvn -pl client-web compile exec:java -Dexec.mainClass=com.tenio.draw.web.WebBuildTool
python -m http.server 8080 --directory client-web/target/webapp/webapp
```

Open the served page and connect to the independently started server's WebSocket endpoint. HTTP static hosting is not the game server. Rebuild after source changes and refresh cached JavaScript. Keep launcher classes/output paths project-specific.

## Run and verify

Identify server and desktop main classes from source. In IntelliJ, select each module's classpath and the project root working directory. Enable multiple instances only for client configurations when testing multiple players; one server per configured port/database unless isolated configurations are supplied. Use unique test identities. Allow default server configuration to load explicitly from the intended bundled resource when no arguments are provided.

| Changed area | Exercise |
| --- | --- |
| Protocol/codec | Desktop Zero and browser MessagePack against the same server, in both directions; required/optional fields, numeric widths, Unicode, binary chunks, malformed input and limits. |
| Commands | Startup registration/policy selection, invalid envelopes, missing membership, authorization, rates, mailbox bounds and ordering across selected modes. |
| Lobby | Actual Create/Join/Leave UI actions, two-player shared room, refresh, public/private rooms and rejected sends without recursive callbacks. |
| Recovery | Abrupt loss, immediate manual disconnect/reconnect, invalid/expired token, duplicate-name protection, stale callbacks and a lost final UDP update. |
| Synchronization | Duplicate/out-of-order operations, rejected predictions, gaps, corrupt/partial snapshots and reconnect at a state transition. |
| UI | Modal visibility and input, Cancel/Escape, repeated transitions, resize, responsiveness and disposal. |
| Browser | TeaVM MessagePack build, real generated-JavaScript interoperability, indexed/served assets, responsive graphical startup, input, focus/tab changes and reload/reconnect. Report unavailable browser checks explicitly. |
| Shutdown | No timers/sockets leaking, no expected selector-close error flood, no callbacks reviving disposed screens. |

Complete a desktop/web polish pass covering resizing, high-DPI output, keyboard/mouse and browser event handling, modal dialogs, visible errors, loading state and reconnect. Treat Android/iOS as separate optional work. Use meaningful tests with actual transports for network claims. Reuse existing tests and run the appropriate Maven checks. Keep temporary/private harnesses out of delivery when the user requests no tests. Do not fabricate test counts, browser verification or a reproduced cause. State a concrete blocker if a runtime check cannot be completed.

For publishing/resolution issues, distinguish local `install`, upload, VALIDATED and PUBLISHED. Maven upload success is not proof of public availability; do not silently replace a missing published dependency with a local artifact and claim a clean public build.
