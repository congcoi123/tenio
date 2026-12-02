# TenIO Quarkus integration

The Quarkus adapter starts TenIO from its startup event and shuts it down from its shutdown event. Arc creates application handlers and injects their services. The adapter passes the same instances to Core.

| Adapter | TenIO Core | Quarkus verified | JDK verified |
| --- | --- | --- | --- |
| `1.2.0` | `1.2.0` | `3.33.5` in JVM mode | `21` |

## Install

When building the release from source, run these commands from the TenIO Core repository root.

```sh
mvn -Dgpg.skip=true install
mvn -f integrations/quarkus/pom.xml -Dgpg.skip=true install
```

Add the adapter to a Quarkus Maven app.

```xml
<dependency>
    <groupId>io.github.congcoi123</groupId>
    <artifactId>tenio-quarkus</artifactId>
    <version>1.2.0</version>
</dependency>
```

Set `tenio.enabled=true` to start TenIO. Set `tenio.config=./config/game-server.xml` to use an external XML file. Relative paths resolve from the working directory. Omitting `tenio.config` uses Core's bundled XML.

## Register handlers

Declare handlers with Jakarta `@Singleton` and the original TenIO annotations, such as `@ClientCommand` or `@EventHandler`. Supply them through a CDI producer so registration uses the same instances Arc created.

```java
import com.tenio.quarkus.TenioComponents;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;
import java.util.List;

@Singleton
class GameComponents {

    @Produces
    @Singleton
    TenioComponents components(GameCommandPolicy policy, ReadyCommand ready, LoginHandler login) {
        return new TenioComponents(List.of(policy, ready, login));
    }
}
```

Use concrete singleton handlers. Keep CDI interceptors on services injected into those handlers. TenIO XML profiles control TenIO registration. See [TenIO profiles and host-managed beans](../../README.md#tenio-profiles-and-host-managed-beans). Each JVM supports one TenIO server lifetime, so restart the application process after shutting down TenIO.

This integration was verified with the Quarkus Arc extension and a packaged JVM application. Native images, live reload, and additional Quarkus extensions have separate compatibility requirements. In an application using Quarkus networking extensions, check the resolved Netty versions against the TenIO Core version.

[Example 17](https://github.com/congcoi123/tenio-examples/blob/master/docs/example17.md) contains a runnable JVM application and a TCP walkthrough.
