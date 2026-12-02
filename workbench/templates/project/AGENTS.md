# Project guidance

Read [the selected skill](SKILL.md) before expanding this starter.
Follow [the shared TenIO implementation references](guides/architecture.md) and
[Java coding conventions](guides/coding-conventions.md). Run Maven validation before delivery.
Use [commands and events](docs/COMMANDS-AND-EVENTS.md) when adding client commands, login flow or event handlers.

Keep server rules authoritative and preserve one shared protocol across the SDK's desktop Zero path and browser
WebSocket/MessagePack. Verify changes with both clients in the same workspace. Follow the TenIO Draw formatting reference in the guide, including explicit imports, braces,
four-space indentation, naming and JavaDocs. Android and iOS are optional. Keep application services outside TenIO Core.

Follow the TenIO Draw module structure. Put screens, input, shared client state and the transport contract in
`client-core`. Keep the official SDK and LWJGL3 in `client-desktop`, and keep TeaVM, browser APIs and MessagePack
in `client-web`. The `shared` module contains the protocol. Use the generated README to build and serve the TeaVM
bundle and verify it against the same TenIO server as desktop.

The selected server mode is **@SERVER_RUNTIME@**. @SERVER_OWNERSHIP@
Keep this lifecycle when extending the starter.
