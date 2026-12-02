# Commands and events in @TITLE@

The launcher, policy, event handler, command handler and board service share the
`@PACKAGE@.server` package. This project uses **@SERVER_RUNTIME@**. @SERVER_OWNERSHIP@
The XML sets the active profile to `default`. The starter annotations have unrestricted TenIO profiles. Add a profile restriction only when the feature should be conditional.

| Purpose | Server setup | Client setup |
| --- | --- | --- |
| Establish a session | `@EventHandler` implements `EventConnectionEstablishedResult<DataCollection>`. Check the connection result and the application login envelope before associating a player. | Desktop registers a `CONNECTED` listener before calling `connect()`. Browser uses the WebSocket `open` event. Both send `{action: "login"}`. |
| Route authenticated requests | Register exactly one active `@Component` implementing `ClientCommandPolicy`. Normalize the supported integral `op` widths and return a `CommandRequest` with the original payload. | Send an `op` and its required fields. Desktop sends a Zero map with a short opcode. Web sends a MessagePack map with an integral opcode. |
| Apply a workspace action | `@ClientCommand(value = Protocol.UPDATE, name = "Update workspace")` extends `AbstractClientCommandHandler<Player, DataCollection>`. Read `cell` from the actual decoded format, validate it, and delegate to the service. | Handle committed snapshots through the desktop `MESSAGE` listener or browser `message` event. Apply only snapshots whose revision is current or newer. |
| Report failures and disconnection | Use Core lifecycle event interfaces for server notifications if the application needs them. Use command results for application rejections. | Register desktop `CONNECT_FAILED`, `DISCONNECTED` and `ERROR` listeners explicitly. Pump the SDK with bounded `pollEvents()` on the LibGDX render thread. Browser handles WebSocket close and packet errors. |

At startup, check that **Update workspace** appears in the client command listing and that Core
selects command routing with this project's policy. Use `@ClientCommand` for new authenticated
gameplay or workspace commands. Keep connection and lifecycle callbacks in event handlers.
Core command mode does not fall back to `EventReceivedMessageFromPlayer` for invalid commands.

When adding a command, define a unique short opcode in `Protocol`, extend the policy allowlist,
declare and register the handler following the selected server mode, and document the payload and response for both formats. Validate the actor,
target, permissions and legal state on the server before committing. The starter uses the default
INLINE mode for a short synchronized mutation. Consider SESSION for ordered connection-specific
work and ROOM for shared mutations once the application has Core room membership. Avoid blocking
I/O in these handlers. For real deployments, replace the loopback demo guest login with your
application's authentication and authorization.

Test the new command from both clients. Verify the correct handler runs, malformed and unknown
opcodes cannot mutate state, and the server produces a Zero reply for desktop and MessagePack for web.

`client-core` receives format-independent transport callbacks and renders the board in LibGDX.
`client-desktop` owns the manual SDK listener registration, while `client-web` adapts browser
WebSocket events and MessagePack frames. Both launchers use the same `BoardGame`.
