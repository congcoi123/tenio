# TenIO Micronaut integration

Micronaut creates application beans and injects their services. TenIO registers those same instances and handles the network, events and commands. Closing the Micronaut application context shuts down the TenIO server before Micronaut destroys its beans.

| TenIO Micronaut integration | TenIO Core dependency | Micronaut verified | JDK verified |
| --- | --- | --- | --- |
| `1.2.1` | `1.2.1` | `4.9.4` | `21` |

## Install

When building the release from source, run these commands from the TenIO Core repository root.

```sh
mvn -Dgpg.skip=true install
mvn -f integrations/micronaut/pom.xml -Dgpg.skip=true install
```

Add the integration to your Micronaut application. Keep Micronaut Java annotation processing (`micronaut-inject-java`) enabled in the application's build.

```xml
<dependency>
    <groupId>io.github.congcoi123</groupId>
    <artifactId>tenio-micronaut</artifactId>
    <version>1.2.1</version>
</dependency>
```

## Enable TenIO

Set these properties in your Micronaut application configuration.

```properties
tenio.enabled=true
tenio.config=./config/game-server.xml
```

The starter is opt-in. The XML path is relative to the application working directory unless absolute. If the property is omitted, TenIO loads its bundled classpath XML. To configure a local server, start from the [bundled XML](../../src/main/resources/configuration.tenio.xml) and set its server address to `127.0.0.1`.

Run the application on a JVM with the application and dependency classes on its classpath. The integration uses Core's package discovery for built-in components and Micronaut's bean definitions for application components. Each JVM supports one TenIO server lifetime.

## Register a handler

Declare a concrete Micronaut singleton and use the original TenIO class annotation. Put Micronaut AOP advice such as transactions on services injected into the handler. TenIO XML profiles control TenIO registration. Micronaut `@Requires` controls bean availability. See [TenIO profiles and host-managed beans](../../README.md#tenio-profiles-and-host-managed-beans).

```java
import com.tenio.common.data.DataCollection;
import com.tenio.core.bootstrap.annotation.ClientCommand;
import com.tenio.core.command.client.AbstractClientCommandHandler;
import com.tenio.core.entity.Player;
import jakarta.inject.Singleton;

@Singleton
@ClientCommand(value = 42, name = "Ready")
public final class ReadyCommand extends AbstractClientCommandHandler<Player, DataCollection> {

    private final GameService games;

    public ReadyCommand(GameService games) {
        this.games = games;
    }

    @Override
    public void execute(Player player, DataCollection message) {
        games.ready(player);
    }
}
```

Add a `ClientCommandPolicy` singleton annotated with TenIO's `@Component` to route incoming messages to the command. The standalone SDK client in [Example 16](https://github.com/congcoi123/tenio-examples/blob/master/docs/example16.md) demonstrates login, routing and a reply produced by an injected Micronaut service.
