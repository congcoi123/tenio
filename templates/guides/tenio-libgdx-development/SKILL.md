---
name: tenio-libgdx-development
description: Build, debug, and verify TenIO Core servers and LibGDX clients using the official TenIO Java Client SDK. Use for command routing, execution ordering, TCP/UDP/WebSocket, shared state, prediction, reconciliation, reconnects, Scene2D, TeaVM web builds, Maven setup, or implementation work selected by the TenIO game and application skills.
---

# Build TenIO + LibGDX software

## Establish the actual project contract

1. Read current user-supplied sources, project instructions, POMs, protocol definitions and relevant implementation before editing. Treat current source as authoritative over these versioned notes.
2. Locate modules by their POMs; do not assume fixed filesystem paths. Use repositories listed in [architecture](references/architecture.md) when source is missing.
3. Use Core **1.2.0**, Java SDK **1.0.0**, and LibGDX **1.14.2** as the known reference stack. Preserve the versions already selected by the project. Use the generated project's server mode. Standalone uses `io.github.congcoi123:tenio-core`; hosted modes use their matching TenIO integration. Use `io.github.congcoi123:tenio-client` on Java clients. Verify actual release availability if resolution fails.
4. Separate server JDK requirements from SDK runtime compatibility. Use Java 21+ for Core applications. Build SDK source for Java 7 using a compiler/API toolchain that supports it, such as JDK 17 with `--release 7`; do not assume JDK 21/25 supports that target. A client application consuming the SDK can use its own supported Java target.
5. Apply the concrete Java standard in [coding conventions](references/coding-conventions.md): explicit imports, descriptive enterprise Java names, braces, constants and complete public JavaDocs. Include the bundled Checkstyle configuration and Maven enforcement in newly generated projects. For existing projects, inspect their checks first and avoid unrelated reformatting; migrate conflicting conventions only within the requested scope. Do not add `package-info.java`.

## Prioritize desktop and web

Treat polished **desktop and web** clients as the default deliverable. Keep Android and iOS optional, adding mobile modules or platform-specific work only when requested. A desktop-first vertical slice is acceptable during implementation; do not call the full application complete before the required web client works unless the user explicitly narrows scope.

- Use **WebSocket with MessagePack** in the web client, using WSS for HTTPS deployments. Do not silently substitute Zero on the web to avoid codec/build problems.
- Use the official Java SDK on desktop. Support the application's chosen Zero representation, including native SDK Zero containers or SDK `DataMap`/`DataArray`; distinguish container APIs from the actual wire format. Verify the chosen root and command envelope against server support.
- Keep one domain/protocol contract across platforms. Make server routing and responses work for both desktop Zero and web MessagePack, including numeric-width differences and mixed-format participants in the same room.
- Polish resizing, high-DPI rendering, keyboard/mouse input, focus changes, dialogs, connection/error feedback, loading/reconnect flows and shutdown. For web, also verify asset loading, browser input, tab visibility/throttling, browser sizing and page reload behavior.
- Prove interoperability with a real desktop client and web client in one room. Test commands, shared state, snapshots, recovery and rejection feedback across both formats; two desktop clients alone do not verify web support.

## Select references by task

- Read [coding conventions](references/coding-conventions.md) before generating Java or build files.
- Read [architecture](references/architecture.md) for modules, scope, ownership and a vertical-slice workflow.
- Read [server and protocol](references/server-and-protocol.md) before creating handlers, scheduling, policy beans or transport envelopes.
- Read [client and synchronization](references/client-and-sync.md) before changing SDK lifecycle, rendering, prediction or recovery.
- Read [web and verification](references/web-and-verification.md) for TeaVM, asset packaging, launch configurations, regression scenarios and evidence requirements.

## Implement a complete vertical slice

1. Define an application-owned protocol and server-authoritative state transition.
2. Establish connection authentication and one named command with explicit execution, validation and authorization.
3. Register SDK listeners manually and pump a bounded number of events on the LibGDX render thread.
4. Demonstrate the transition between two real clients before expanding screens or tools.
5. Add bounded synchronization, reconnect handling, disposal and persistence only where the application requires them.
6. Test the behavior that changed. Respect requests to keep tests outside delivered source; still run external validation. Do not restore removed tests or test dependencies against the user's instructions.
7. Report files changed, checks actually run and unresolved limitations. Do not equate a successful build with working graphics, networking or browser startup.

## Keep responsibilities explicit

- Keep framework mechanisms separate from accounts, matchmaking, friends, invitations, payments and other application services. Do not propose these as mandatory Core features.
- Prefer existing framework APIs over duplicate SDK serializers, thread pools and custom schedulers.
- Keep disabled diagnostics lazy and cheap. Preserve required queue bounds and lifecycle checks; do not promise literally zero runtime overhead without measurement.
- Retain tokens for same-endpoint recovery only when the application intentionally resumes retained players. Never allow a duplicate display name to replace a player without valid authentication or recovery proof.
- Verify a suspected cause with a failing scenario before calling it fixed. Keep proven adjacent fixes distinct from symptoms that remain unreproduced.
