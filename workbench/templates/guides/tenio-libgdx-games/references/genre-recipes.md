# Game genre recipes

| Genre | First playable slice | Server responsibility | Client presentation/networking |
| --- | --- | --- | --- |
| Pong/arena arcade | Two paddles, one ball, scoring and a short match. | Ball/rule simulation, legal paddle input, goals and match phases. | Predict local control if needed; interpolate remote paddle/ball; correct from authoritative state. |
| Top-down action/co-op | Two players move, attack one enemy and finish a small encounter. | Movement constraints, damage, entity lifecycle and rewards/outcome. | Sequence inputs, interpolate remote entities and reconcile local movement; define hit processing explicitly. |
| Racing | Two vehicles finish a short circuit. | Legal inputs, vehicle state, checkpoints, lap order and finish. | Predict local steering only with a correction design; interpolate opponents; verify collisions/drift tolerance. |
| Platformer co-op | Two players traverse a small room and activate a shared goal. | World state, switches, hazards and success/failure. | Responsive local movement, corrections and remote interpolation; test moving platforms and collision divergence. |
| Board/turn-based tactics | One legal move, turn advancement and a complete win/draw path. | Rules, active actor, clocks, revisions and outcomes. | Reliable revisioned actions; optional move preview; no continuous UDP state stream by default. |
| Card/table game | Deal, perform one turn action and finish a short hand. | Deck/randomness, hidden state, legal actions and scoring. | Reliable action/result protocol; recipient-specific snapshots that never expose other hands. |
| Party/round collection | One short mini-game with ready, countdown, round result and rematch. | Room phases, server deadlines, score and transition barriers. | Shared timer presentation corrected by server state; per-game input models. |
| Strategy/tower defense | Place a unit/tower and defend against one wave. | Resource spending, placement, units, waves and victory/defeat. | Reliable decisions, bounded entity deltas and interpolation; avoid assuming deterministic lockstep. |
| Small shared world | Move in a small world and interact with one object. | Entity ownership, interaction validation and world state. | Snapshot/delta state and movement updates; add spatial interest filtering only when scale justifies it. |

Keep physics and rules authority explicit. LibGDX Box2D on server and client is not proof of cross-platform determinism. Do not promise networked physics by forwarding raw transforms alone. Use bounded corrections and choose which objects require authoritative contact outcomes.

## Arcade/action recipe

Define server simulation time, input rate, snapshot cadence and timeout constants from actual gameplay needs. Send intent rather than client-approved positions/scores. Track input sequence and include processed-input acknowledgement in authoritative state. Keep a bounded pending-input buffer on the local client if re-simulation is used.

Interpolate remote entities over an explicit time buffer. Decide how to handle late updates, teleport/respawn and entity deletion. Provide reliable spawn/despawn/phase outcomes even if movement snapshots use UDP. Recover loss of the final state without waiting for an update that never arrives.

For shooting, choose server-time hit testing or a deliberately bounded historical rewind policy; do not label ordinary prediction as lag compensation. Store only the necessary bounded history and reject unreasonable client timestamps.

## Turn-based/card recipe

Use a match revision or turn number on requests. Validate active player, legal phase, payload and expected revision atomically, then commit once and return the new revision. Treat retries with the same action ID as retries, not extra moves.

Keep random outcomes on the server. Separate public and per-player private views, including recovery snapshots and debugging output. Model move timeouts and disconnect grace as server deadlines; render remaining time client-side without making the client authoritative. Define draw, surrender and reconnect rules in the game service.

Reuse pure rules for offline/bot modes when practical. Keep bot search bounded/off the critical room lane, then revalidate its decision against the current revision before committing.

## Party/round recipe

Model phase transitions explicitly: waiting, countdown, playing, round result and finished, adjusted to the game's needs. Include a phase/round identifier on input and reject stale actions. Keep ready, start eligibility and rematch as application state machines rather than UI booleans.

Use server deadlines so clients can render a synchronized countdown. Prevent input before start and scoring after finish. Reset round-local state without losing match-level scores or reconnect identity. Define what happens if a participant leaves during countdown, active play or results.

## Strategy/world recipe

Keep high-value decisions reliable: building, spending resources, ownership and final outcomes. Coalesce replaceable visual/entity updates only with an explicit revision/sequence contract. Keep authoritative unit/world state independent of Scene2D actors and map rendering.

For larger worlds, define subscriptions and per-recipient snapshots before adding application-level spatial indexing. Do not describe this as an existing Core MMO/AoI service unless the actual project provides one. Bound per-tick work and avoid broadcasting unchanged state to every client by default.
