# Changelog

## 1.0.0

- Reuse TenIO Common Zero/MessagePack data sources through a Java 7 port; remove independent SDK serializers.
- Bundle and relocate Java 7-compatible MessagePack, retaining standalone deployment.
- Support native Common-derived containers alongside existing SDK maps and arrays.
- Target Core/examples 1.1.0 while retaining the standalone Java 7 API and manual events.
- Fragment WebSocket requests into frames up to 64 KiB and enforce Core's 1 MiB outgoing message bound.
- Extend the showcase and WebSocket regression coverage for large requests and framing boundaries.
- Add a standalone pure-Java 7 SDK with explicit listener registration and application-thread event pumping.
- Add bounded TCP/TLS, WS/WSS binary transports and peer-filtered UDP with explicit registration/convey handling.
- Reuse Common Zero and MessagePack serialization, Core framing and configurable bounded transforms.
- Add independent, connection-owned TCP heartbeat and UDP NAT keepalive tasks with generation-safe cancellation.
- Add synchronous bounded HTTP, scalar replicated-state mirrors and application-defined recovery helpers.
- Add console/native-style Swing tools, typed command input, redacted diagnostics and command recall.
- Verify the desktop tool on Java 7; improve initial pane proportions, wrap long output and focus command input.
- Synchronize the event-overflow test fixture so the expected disconnect cannot race its send burst.
- Add a complete example-14 client walkthrough and matching Core server integration.
- Document all public SDK/tool APIs; attach source/JavaDoc artifacts and fail builds on JavaDoc warnings.
- Add protocol, concurrency, lifecycle, TLS, WebSocket, keepalive, command grammar and real-Core compatibility tests.
