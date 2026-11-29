# Architecture and source map

## Inspect these sources

| Source | Use |
| --- | --- |
| https://github.com/congcoi123/tenio | Framework overview and repository structure; an aggregate checkout may contain `framework/`, `examples/`, and `sdk/java/`. |
| https://github.com/congcoi123/tenio-core | Core annotations, extension points, lifecycle and networking contracts. |
| https://github.com/congcoi123/tenio-common | Server Zero/MessagePack types and utilities. |
| https://github.com/congcoi123/tenio-engine | Optional game utilities; inspect available APIs before introducing a dependency. |
| https://github.com/congcoi123/tenio-java-client-sdk | Official SDK, Java 7 data port, manual listeners and console/Swing tools. |
| https://github.com/congcoi123/tenio-examples | Example 14 for SDK integration, example 13 for framework services, example 12 for profiles and example 7 for WebSocket. |
| https://github.com/tengames/tenio-draw | Reference application for graphical collaboration, modules, commands and synchronization. |
| https://libgdx.com/wiki/ | Official LibGDX documentation. |
| https://github.com/xpenatan/gdx-teavm | Browser backend and build configuration; inspect the version used by the project. |

Do not use archived TenIO Unity, Cocos2d-x, Phaser or LibGDX companion clients as the maintained integration path. Use the Java SDK. Browser networking still requires browser-native transport adaptation.

## Suggested module boundaries

| Module | Own |
| --- | --- |
| `shared` | Protocol constants, pure domain values, deterministic rules and codecs only when the domain needs a format such as canvas RLE. |
| `server` | Core handlers, authoritative state, validation, authorization, lifecycle, application persistence and migrations. |
| `client-core` | LibGDX screens, input, presentation, a transport facade, prediction and reconciliation. |
| `client-desktop` | Desktop launcher and official SDK transport implementation. |
| `client-web` | Required-by-default TeaVM launcher, web build tool and native WebSocket adapter using MessagePack. |

Follow existing module names when extending a project. Include and polish desktop and web by default; create Android/iOS modules only when requested. Respect an explicit user request for desktop-only scope. Keep server dependencies out of client and shared modules. Do not move LibGDX or SDK types into a domain module unless it intentionally owns that dependency.

## Design each interaction

Record the command's payload, authenticated actor, target entity/room, authorization, validation, execution mode, transport, idempotency and response. Record how the client handles rejected admission, delayed response and disconnect. Define finite state transitions rather than inferring state from which screen is visible.

Keep inputs as intent. Validate legal actions, bounds, membership and ownership on the server. Broadcast committed results with revisions/sequences. Treat local prediction as provisional presentation.

Keep persistence behind application services/repositories. Avoid JDBC, compression and expensive processing in the render thread, INLINE handlers or a room's mutation lock. Use a bounded lifecycle-owned worker if asynchronous work is necessary; marshal commits back into the appropriate ordering boundary.

Use Core-managed `@Scheduled` for recurring application jobs. Do not assume a fixed-delay scheduler is a deterministic game simulation clock. Define simulation time and tick behavior explicitly where needed.

## Deliver the smallest useful application

Implement connection, one room, one interaction and reconnect first. Verify a desktop Zero client and a web WebSocket/MessagePack client share the same authoritative state. Then add the chosen game's mechanics or the application's tools. Keep domain features in the application even if they use Core rooms, commands and state underneath. Do not expand Core to accommodate one application's UI or business policy.
