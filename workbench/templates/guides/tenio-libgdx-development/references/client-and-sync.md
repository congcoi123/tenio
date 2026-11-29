# SDK lifecycle, graphics and synchronization

## Own one client lifecycle

For desktop, create a `TenioClient`, register listeners explicitly before connecting, and call `pollEvents(maximum)` from the LibGDX render thread. Keep callbacks short. A CONNECTED transport event does not mean application login succeeded. Send the application's login and enter its authenticated state only after a successful response.

Treat `send`/`sendCommand` true as local admission, not a server acknowledgement. Treat false as backpressure; show bounded feedback and do not predict an action that was not admitted. Separate transient transport errors from actual connection state transitions. In particular, never refresh the lobby on every status callback: a rejected refresh can report CONNECTED with an error and recursively trigger another rejected refresh.

Handle CONNECT_FAILED as a completed failed attempt so controls can be reused. Distinguish SDK `disconnect()` (reusable client) from `close()` (permanent disposal). If an adapter creates a new SDK client on reconnect, close its old instance and ignore its late callbacks. Stamp queued callbacks with a connection generation and recheck on dispatch.

For retained-player recovery, preserve credentials only for the same trusted endpoint and authenticated identity. Bind them to scheme/transport, host and port as applicable. Keep client operation IDs monotonic while resuming the same authoritative identity. A different endpoint/name must not receive the previous token. If the server returns an explicit expired/invalid-token result, permit one fresh-login fallback; do not loop over duplicate-name or authentication failures. Never seize an existing player based on its name alone. Persist credentials only when explicitly required and appropriately secured.

Document whether Disconnect means a temporary transport pause or application logout. For true logout, define a reliable application command/acknowledgement and server cleanup; merely closing a socket may retain the logical player by server policy. Do not send logout then immediately close and assume it was processed. Test process restart/browser reload separately from in-memory recovery.

Start heartbeats after successful login and UDP keepalive after authenticated registration. Use named intervals appropriate to the actual server timeout. Stop owned timers/listeners with their connection. Avoid sleeping, DNS, synchronous HTTP or heavy encoding on the render thread.

For web, use a browser-native WebSocket adapter with MessagePack and feed the shared client/domain event path on the render thread. Keep serialization/transport details out of scenes. Preserve domain semantics when desktop Zero retains numeric widths but MessagePack normalizes them. Verify equal authoritative state across actual desktop and browser participants rather than assuming platform-independent shared Java source guarantees it.

## Synchronize authoritative state

1. Assign server revisions/sequences to committed operations. Validate actor, target, ownership, current room and legal phase before committing.
2. Give retryable requests stable operation IDs; deduplicate before mutation. Choose identity/epoch scope explicitly. Avoid a single watermark that discards legitimately older work arriving through another execution lane.
3. Apply incoming operations in authoritative order. Bound reorder and replay windows and request a snapshot beyond retained history.
4. Add local prediction only where it improves an interaction; keep confirmed state and pending inputs separate. Reconcile against authoritative acknowledgements and explicitly retire rejected predictions.
5. Handle a lost final UDP update without waiting forever for a later packet: use a bounded periodic reliable revision check or another explicit confirmation design.
6. Transfer large snapshots in bounded chunks. Validate transfer ID, lengths, counts, sequence, checksum and complete decoding in temporary state before atomically replacing a valid state. Preserve/replay newer committed operations according to the protocol.
7. Treat interpolation as presentation; do not let intermediate visuals overwrite authoritative state or alter deterministic rules.

Use Core replication/recovery mechanisms when their actual contracts fit; do not build a parallel framework by default. Keep payload adapters, domain snapshots and authentication application-owned. Do not promise generic rollback, exactly-once delivery, durable replay or automatic scene restoration.

## Keep the UI responsive and correctly owned

Keep rendering and Scene2D changes on the render thread. Put expensive fill, compression, persistence and snapshot preparation behind bounded work with safe commit points. LibGDX/Box2D worlds and GPU objects have thread-affinity/lifecycle constraints; do not mutate them concurrently to hide stalls.

Keep gameplay rendering below Scene2D UI and modal dialogs. For a custom canvas, render the canvas before `stage.draw()`. Preserve modal input blocking while keeping the dialog visible. Validate Cancel, Escape and confirm separately.

Dispose each screen and owned GPU resource exactly once. Detach network listeners before final teardown so disconnect notifications cannot open new screens during disposal. Check for screen changes during event dispatch before continuing to render disposed screen objects. Use screen hide/dispose ownership rather than global static references.

Use private static constants for dimensions, limits and timing; follow the existing asset and UI styling conventions. Test resize, pointer-to-world conversion, touch versus mouse, focus loss and repeated screen transitions.
