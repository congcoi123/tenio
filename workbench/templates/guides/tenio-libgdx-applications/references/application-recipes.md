# Interactive application recipes

## Choose by interaction

| Type | Build first | Authoritative model | Synchronization |
| --- | --- | --- | --- |
| Collaborative whiteboard | Draw one stroke and move one shape between two participants. | Workspace objects, stroke operations, ownership and revisions. | Reliable committed edits; optional lossy pointers; bounded snapshots. |
| Pixel-art/sprite editor | Paint tiles with a shared palette, then add frames/layers. | Indexed pixels, layers, frame order and operation IDs. | Region/pixel deltas; reliable fill/clear; snapshots and shared undo semantics. |
| Tile-map/level editor | Place/remove terrain and entities in one map chunk. | Tile chunks, entity IDs, layers, collision metadata and revisions. | Chunk subscriptions/snapshots; ordered bulk edits; optional pointer updates. |
| Graph/state-machine editor | Add nodes, connect valid edges, move nodes and inspect a shared graph. | Typed nodes/edges and graph constraints. | Reliable structural commands; coalesced movement; revision-conflict responses. |
| Virtual tabletop | Move tokens, roll dice and reveal one region of a map. | Board, token permissions, server-generated outcomes and per-player visibility. | Reliable actions; recipient-filtered state; snapshots that omit hidden information. |
| Simulation sandbox | Change a parameter and observe a small shared simulation. | Explicit simulation clock, entities and authorized controls. | Input commands, state snapshots and interpolated display. |
| Shared virtual exhibit | Walk through one exhibit and activate an interactive object. | Participants, object state and access rules. | Movement updates plus reliable interactions; optional spatial subscriptions. |
| Live spatial/robot tool | Show simulated telemetry, then integrate one external source. | Device/entity identity, telemetry age and authorized command outcomes. | Replaceable telemetry, reliable commands and stale-data indicators. |
| Interactive classroom scene | Manipulate a physics or geometry experiment with presenter control. | Shared scene, roles, constraints and experiment state. | Reliable configuration, bounded simulation updates and reconnect snapshots. |
| Storyboard/presentation space | Arrange frames/cards and synchronize presenter navigation. | Scene objects, ordering and presenter ownership. | Reliable edits/navigation; optional live cursors. |

Treat these as application recipes. Do not add friends, matchmaking, accounts, permissions databases, billing or device protocols to TenIO Core. Keep a robot demo simulated until actual device integration and safety constraints are explicitly scoped; do not issue real-world control commands by default.

## Recipe: shared tile-map editor

Use a canvas-like LibGDX screen with viewport, layers, palette, brush preview and object inspector. Model map dimensions, tile coordinates, layer IDs, chunk coordinates and revision numbers in shared domain code. Send PlaceTile, EraseTile, PlaceEntity and BulkFill intent with explicit map/room IDs and operation IDs.

Serialize conflicting map edits at a room/chunk commit boundary. Validate bounds, allowed tile/entity types and edit permissions. Keep large bulk work bounded and rate limited; prepare data off the critical lane only when the final commit rechecks the expected revision. Avoid starving normal edits behind unbounded fills.

Predict individual brush previews locally if needed. Confirm committed edits with revisioned deltas. Define undo as a new server-authorized operation: never silently rewind edits made by someone else. Request affected chunks when a revision gap exceeds retained history. Persist dirty chunks asynchronously and flush on lifecycle transitions.

Verify two users editing the same chunk, a stale revision, a rejected fill, reconnect during transfer, and an erased/placed entity arriving out of order.

## Recipe: graph editor

Model graph semantics outside Scene2D actors. Keep stable node/edge IDs and validate permitted connections on the server. Separate object drag preview from committed graph position. Use reliable structural edits; coalesce or rate-limit intermediate movement only if the protocol distinguishes it from final placement.

Define conflict rules for deleting a node while another participant connects or moves it. Send explicit rejection/correction instead of recreating a deleted object. Rebuild the scene from a verified snapshot after recovery. Add domain execution/validation only after shared editing is correct.

## Recipe: virtual tabletop

Separate public board state from each participant's private hand, notes and fog visibility. Filter snapshots as well as deltas on the server; hiding an actor on the client is not confidentiality. Generate authoritative dice outcomes on the server. Keep token movement, reveals and turn changes as domain commands with authorization and stable IDs.

Choose whether token dragging is preview-only, committed continuously or confirmed at release. Keep optional cursor/preview traffic replaceable, but deliver final state reliably. Verify unauthorized token movement, reconnect with private state, duplicate dice requests and room isolation.

## Follow the Draw interaction standard

Keep a readable tool palette, connection status, actionable errors and an unobstructed work area. Keep modals above the scene. Provide visible feedback for admitted/pending/committed/rejected actions without flooding the UI. Keep clear/fill and other destructive bulk actions deliberate, server-authorized and bounded.

Reuse appropriate architectural lessons from https://github.com/tengames/tenio-draw; do not copy drawing-specific cooldowns, canvas dimensions or rate limits into unrelated applications.
