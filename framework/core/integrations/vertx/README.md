# TenIO Vert.x integration

Deploy `TenioVerticle` to start an embedded TenIO server. Deploy and undeploy complete asynchronously. The adapter runs TenIO startup and shutdown on the Vert.x worker pool, while TenIO processes network traffic using its own runtime.

| Adapter | TenIO Core | Vert.x verified | JDK verified |
| --- | --- | --- | --- |
| `1.2.0` | `1.2.0` | `5.0.12` | `21` |

## Install

When building the release from source, run these commands from the TenIO Core repository root.

```sh
mvn -Dgpg.skip=true install
mvn -f integrations/vertx/pom.xml -Dgpg.skip=true install
```

Add the adapter to your app.

```xml
<dependency>
    <groupId>io.github.congcoi123</groupId>
    <artifactId>tenio-vertx</artifactId>
    <version>1.2.0</version>
</dependency>
```

## Deploy

Pass the XML path and concrete application instances carrying the original TenIO annotations.

```java
var deployment = vertx.deployVerticle(new TenioVerticle(
        "./config/game-server.xml",
        List.of(new GameCommandPolicy(), new ReadyCommand(gameService), new LoginHandler())
));
```

The returned future completes when startup finishes. The adapter shuts TenIO down on undeploy or when Vert.x closes. Each JVM supports one TenIO server lifetime. A null XML path selects the bundled Core configuration.

TenIO XML profiles control which components register. See [TenIO profiles and host-managed beans](../../README.md#tenio-profiles-and-host-managed-beans). A component that uses a Vert.x service can compose a future and send its TenIO response from the callback. Keep event-loop callbacks short.

[Example 18](https://github.com/congcoi123/tenio-examples/blob/master/docs/example18.md) uses the Vert.x event bus to compute the reply to a TenIO TCP command.
