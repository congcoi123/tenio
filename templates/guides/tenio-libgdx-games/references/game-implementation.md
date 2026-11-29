# From game idea to playable implementation

## Create a concrete contract

Write a short table of commands, required fields, legal phase, actor, room/entity target, execution mode, rate/burst, transport and result. Name protocol constants; do not scatter opcode numbers through UI or services.

Keep connection/login separate from authenticated gameplay routing. Use named `@ClientCommand` handlers and a matching `ClientCommandPolicy`. Use ROOM for conflicting match actions that need room order, SESSION for connection-specific flows, and INLINE only for short work with explicit shared-state protection. Do not put game simulation behind an unbounded queue of input commands.

Maintain authoritative match state in a domain/service object: participants, phase, revision, deadlines, entities and results. Protect a commit boundary. Schedule timeouts/ticks through an appropriate lifecycle-owned mechanism; `@Scheduled` interval methods are fixed-delay and are not automatically a fixed-step deterministic simulation loop.

## Separate code by responsibility

- Keep rules, protocol constants and serializable domain values in shared code where they can be reused without pulling server dependencies into clients.
- Keep TenIO handlers thin: validate envelope/authentication context and delegate domain work to game services.
- Keep SDK transport and lifecycle adaptation outside LibGDX screens.
- Keep local input, confirmed state, prediction and rendering as distinct concepts; do not mutate the server view to draw an optimistic animation.
- Keep assets, screens, viewports and GPU resource disposal owned by the client lifecycle.

Use composition and small classes for actual responsibilities. Avoid both a monolithic game screen and unnecessary one-line abstraction layers. Match the existing project's style; document public APIs and non-obvious ordering/ownership constraints.

## Complete the playable loop

Build one arena/board and a limited action set. Connect two independent clients, complete a match and leave/rematch cleanly. Add bots, persistence or multiple modes only after this works. Use the official Java SDK for maintained desktop integration; do not revive archived client repositories.

Do not let menus or animations advance authoritative phases on their own. Treat animations as consequences of committed state. Apply snapshots/reconnect state at safe frame boundaries and ignore old callbacks after switching connections or scenes.

## Verify genre-specific risks

| Area | Acceptance scenario |
| --- | --- |
| Authority | Send an impossible action, forged identity/target or action from the wrong player. Confirm rejection without state corruption. |
| Ordering | Retry the same action and deliver two conflicting actions close together. Confirm one defined authoritative order. |
| Start/finish | Disconnect during ready/countdown and near the winning action. Confirm the defined outcome and a usable UI. |
| Real-time movement | Introduce loss, delayed/reordered state and a missing final update. Confirm bounded buffers and correction/recovery. |
| Turns/cards | Retry a committed move, submit a stale revision and reconnect with private information. Confirm no duplicate action or hidden-state leak. |
| Simulation | Run under different render rates, stalls and focus loss. Confirm the server game clock remains authoritative. |
| Resources | Repeat room entry/leave/rematch and close the client. Confirm no duplicate listeners, live timers or disposed-screen callbacks. |

Use real transport checks and relevant rules tests, not just a two-window screenshot. Keep external validation outside delivery if the user has removed tests. Report build, headless, transport and real graphical checks separately. State any unavailable platform checks explicitly.
