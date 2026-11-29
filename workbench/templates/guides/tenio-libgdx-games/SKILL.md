---
name: tenio-libgdx-games
description: Design and build different multiplayer game genres with TenIO and LibGDX using the official Java Client SDK. Use for arcade, racing, action, cooperative, turn-based, board/card, party, platformer, strategy, tower-defense or small shared-world games, including authoritative rules, rooms, simulation, prediction, interpolation, reconciliation and reconnect behavior.
---

# Create TenIO + LibGDX games

## Select the game and its authority model

1. Read current source and the requested mechanics, platforms, player count and online/offline expectations. Make reasonable assumptions when unspecified and state them without blocking routine progress.
2. Read [genre recipes](references/genre-recipes.md) and select the closest interaction model. Support both real-time and turn-based games; do not apply shooter networking to chess or turn-based rules to a racing game.
3. Keep matchmaking, friends, invitations, accounts, progression economies and purchases in application services if requested. Do not require new Core features for these business rules.
4. Define a smallest playable loop: join, ready/start, input/action, outcome, finish, rematch or leave. Include only application phases the chosen game needs.
5. Use [game implementation](references/game-implementation.md) to translate mechanics into commands, state, presentation and acceptance scenarios.

## Create a compact game specification

Record player roles, input vocabulary, authoritative state, rules, win/loss/draw conditions, timing, disconnect policy and any hidden information. Define whether randomness is authoritative and how offline/bot modes reuse rules. Decide whether a deterministic pure rules module is feasible before sharing physics/simulation code across platforms.

Specify synchronization from mechanics: reliable turn actions, input streams for real-time control, interpolated remote state, bounded local prediction only where useful, and explicit recovery snapshots. Treat rollback, lockstep, area-of-interest and lag compensation as application engineering choices requiring implementation and tests, not automatic TenIO guarantees.

## Prioritize desktop and web

Treat polished **desktop and web** clients as the default deliverable. Keep Android and iOS optional, adding mobile modules or platform-specific work only when requested. A desktop-first vertical slice is acceptable during implementation; do not call the full application complete before the required web client works unless the user explicitly narrows scope.

- Use **WebSocket with MessagePack** in the web client, using WSS for HTTPS deployments. Do not silently substitute Zero on the web to avoid codec/build problems.
- Use the official Java SDK on desktop. Support the application's chosen Zero representation, including native SDK Zero containers or SDK `DataMap`/`DataArray`; distinguish container APIs from the actual wire format. Verify the chosen root and command envelope against server support.
- Keep one domain/protocol contract across platforms. Make server routing and responses work for both desktop Zero and web MessagePack, including numeric-width differences and mixed-format participants in the same room.
- Polish resizing, high-DPI rendering, keyboard/mouse input, focus changes, dialogs, connection/error feedback, loading/reconnect flows and shutdown. For web, also verify asset loading, browser input, tab visibility/throttling, browser sizing and page reload behavior.
- Prove interoperability with a real desktop client and web client in one room. Test commands, shared state, snapshots, recovery and rejection feedback across both formats; two desktop clients alone do not verify web support.

## Enforce Java code quality

Use descriptive enterprise-style Java naming, explicit individual imports (including named static imports), private fields, named constants and complete public/protected JavaDocs. Use four-space indentation and braces for all control flow in new projects. Apply the shared development skill's coding-conventions reference and bundled Checkstyle configuration; include build-time enforcement in generated code rather than only describing a style. Inspect and preserve existing project checks, avoiding unrelated formatting changes or new `package-info.java` files.

## Build and verify

1. Apply `tenio-libgdx-development` for shared networking, SDK lifecycle, module boundaries and verification when available; otherwise inspect current Core/SDK source directly.
2. Implement a small offline rules/simulation slice first when useful, then one authoritative server room and two clients. Keep core game rules out of rendering/input code.
3. Reject illegal moves and unauthorized actors on the server. Order shared mutations explicitly and acknowledge/reconcile accepted versus rejected intent.
4. Implement the actual LibGDX game loop, input, interpolation/prediction and resource lifecycle. Keep network callbacks on the chosen event-pump thread.
5. Complete start/end/rematch and disconnect behavior before adding content, menus or optional social systems. Use current project conventions, explicit braces, constants and complete public JavaDocs.
6. Test mechanics with two independent clients, including boundary conditions and a disconnect near a phase change. Respect requests to exclude test files while still validating externally.

## Preserve honest scope

Choose one genre and playable loop per implementation request unless asked for a collection. Reuse existing GameBox or Draw patterns when their current source is available, but do not assume their business protocol is Core's default. Distinguish server authority from responsiveness: an authoritative game still needs a designed client presentation strategy.
