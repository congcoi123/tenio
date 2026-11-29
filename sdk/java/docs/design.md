# SDK design

The SDK reuses Common data serialization through its Java 7 source port. Its standalone artifact does not depend on Core, Guava, Netty, Jetty, a separately installed MessagePack JAR, LibGDX or annotation scanning. Server examples retain the server's Java 21 requirement while all SDK and tool production classes target Java 7.

## Connection ownership

Each connection owns a generation, raw socket, reader, bounded stream writer and optional heartbeat. UDP owns separate socket/read/write workers and a separate generation. Shutdown closes the socket to interrupt blocked I/O and cancels owned tasks. A worker or keepalive factory from an old generation cannot send through a new connection.

Readers decode into a bounded event queue. Only the application event pump invokes listeners. Late events from superseded connections are discarded; messages already decoded before EOF on the current generation remain ordered before disconnect. Event overflow aborts the affected connection and retains terminal diagnostics instead of allowing unbounded memory growth.

Encoding occurs on the caller before queue admission so later mutation of the original container does not change an admitted packet. Writes occur on dedicated daemon workers. Queue rejection is distinct from server acknowledgement and UDP delivery. The SDK never silently retries an application mutation.

## Protocol compatibility

TCP uses the Core header plus unsigned-short or integer length prefix. UDP and WebSocket carry a header and payload without the TCP length prefix. Header flags and payload bounds are validated before decoding. Zero retains all Core type identifiers and primitive/string array encodings. MessagePack supports the Core map/scalar/array/binary subset, with explicit rejection of unsupported extension values and unsigned integers beyond Java's signed long range.

Transforms are selected explicitly to match the application server. Packet encryption is applied before compression, then reversed during decoding. TLS remains independent and uses hostname verification. WS/WSS validate the RFC 6455 upgrade, mask client frames, fragment outgoing messages at 64 KiB, reassemble bounded server binary fragments and handle control frames. No WebSocket extensions are negotiated.

## Application boundary

Authentication, command codes, event names, heartbeat bodies, room requests and recovery payloads are application-owned. The `op`, `u` and `d` helpers are convenience adapters for the supplied server policies; raw payload APIs remain available. Recovery credentials stay in memory and debug output redacts credential-like fields. The scalar state mirror detects revision gaps but never authorizes writes or replaces server visibility rules.

The example-14 protocol intentionally exercises framework capabilities through public SDK methods. Server scheduling and monitoring remain server-owned features. The local SDK window is a client test tool, not a remote administration service.

WebSocket writes enforce Core 1.1.0's 1 MiB message limit before emitting any frame. The TenIO header counts toward that limit. Each fragment has its own mask and continuation framing, and a message write remains serialized with other data/control writes.

The codec facade delegates to the source port described in [Common data reuse](common-data-port.md). DataMap/DataArray are convenience adapters; wire serialization is owned by the reused Common utilities.
