---
name: tenio-libgdx-applications
description: Propose, design, and create interactive graphical applications with LibGDX and TenIO, inspired by TenIO Draw. Use for collaborative whiteboards, pixel-art or map editors, graph editors, virtual tabletops, visual simulation sandboxes, shared exhibits, or live spatial tools. Focus on animated/spatial interaction and synchronized shared state; exclude ERP, CMS, CRUD dashboards and form-heavy business software.
---

# Create interactive TenIO + LibGDX applications

## Establish the experience

1. Read the user's current project and constraints. Identify what people manipulate visually, what is shared, who owns it, and what must survive disconnect/restart.
2. Keep the application in the TenIO Draw family: a graphical interactive surface or world with tools, live feedback and shared state. Do not redirect a broad request into ERP, CMS, administrative forms, authentication portals or generic CRUD dashboards.
3. Use [application recipes](references/application-recipes.md) to choose a concrete starting point. Offer different interaction models when asked for ideas rather than repeating whiteboard variants.
4. Separate application rules, permission policies, storage and domain integrations from Core's mechanisms. Treat TenIO as networking, rooms, events, commands and state/recovery infrastructure; keep LibGDX responsible for input, rendering and presentation.

## Design before expanding

Record the following in a compact application specification:

- Primary interaction, participant roles, shared objects and workspace boundaries.
- Server-authoritative commands and legal state transitions.
- Which edits need room ordering, which inputs are independent, and which updates are lossy/replaceable.
- Whether prediction, interpolation, ownership leases, undo/redo or snapshots are actually needed.
- Persistence scope, reconnect behavior, finite queue/history bounds and supported client platforms.
- A first runnable slice and observable two-client acceptance criteria.

Do not force a database, continuous simulation, UDP, prediction, mobile builds or an undo system onto every application. Include desktop and web by default unless the user explicitly requests a narrower scope. Do not claim LibGDX has native document/forms widgets or that a graphical app automatically works in a browser.

## Prioritize desktop and web

Treat polished **desktop and web** clients as the default deliverable. Keep Android and iOS optional, adding mobile modules or platform-specific work only when requested. A desktop-first vertical slice is acceptable during implementation; do not call the full application complete before the required web client works unless the user explicitly narrows scope.

- Use **WebSocket with MessagePack** in the web client, using WSS for HTTPS deployments. Do not silently substitute Zero on the web to avoid codec/build problems.
- Use the official Java SDK on desktop. Support the application's chosen Zero representation, including native SDK Zero containers or SDK `DataMap`/`DataArray`; distinguish container APIs from the actual wire format. Verify the chosen root and command envelope against server support.
- Keep one domain/protocol contract across platforms. Make server routing and responses work for both desktop Zero and web MessagePack, including numeric-width differences and mixed-format participants in the same room.
- Polish resizing, high-DPI rendering, keyboard/mouse input, focus changes, dialogs, connection/error feedback, loading/reconnect flows and shutdown. For web, also verify asset loading, browser input, tab visibility/throttling, browser sizing and page reload behavior.
- Prove interoperability with a real desktop client and web client in one room. Test commands, shared state, snapshots, recovery and rejection feedback across both formats; two desktop clients alone do not verify web support.

## Enforce Java code quality

Use descriptive enterprise-style Java naming, explicit individual imports (including named static imports), private fields, named constants and complete public/protected JavaDocs. Use four-space indentation and braces for all control flow in new projects. Apply the shared development skill's coding-conventions reference and bundled Checkstyle configuration; include build-time enforcement in generated code rather than only describing a style. Inspect and preserve existing project checks, avoiding unrelated formatting changes or new `package-info.java` files.

## Build a first useful application

1. Use the shared `tenio-libgdx-development` skill for implementation and verification when available. If unavailable, inspect Core, SDK and Draw source and apply the same explicit ownership, bounded networking and render-thread rules.
2. Implement connection/authentication, one workspace, one meaningful tool/action and two synchronized clients.
3. Keep reusable domain values and protocol constants separate from server services and client screens. Follow existing TenIO/Draw naming, explicit braces, constants and JavaDocs.
4. Define acknowledgements, revisions, idempotency and recovery for shared edits. Resolve conflicts on the server; never let the UI alone enforce ownership or permissions.
5. Add tools, persistence and richer presentation incrementally after the shared-state slice works.
6. Exercise actual UI actions and real client/server traffic. Verify feedback for validation failure and local send rejection, not only the success path.

## Deliver appropriate scope

Prefer a polished, limited tool over an empty platform supporting many future domains. Preserve the user's project style and delivery constraints. When recommending ideas, describe the interaction and the mechanisms needed; do not claim an unimplemented application is a built-in framework feature.
