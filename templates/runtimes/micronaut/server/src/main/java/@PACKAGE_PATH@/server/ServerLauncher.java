package @PACKAGE@.server;

import io.micronaut.context.ApplicationContext;

import java.util.Map;

/** Starts the server in a Micronaut application context. */
public final class ServerLauncher {

    private ServerLauncher() {
    }

    /**
     * Starts Micronaut and closes its context at JVM shutdown.
     *
     * @param args optional TenIO XML path as the first argument
     */
    public static void main(String[] args) {
        var config = args.length == 0 ? "config/server.xml" : args[0];
        var context = ApplicationContext.run(Map.of("tenio.enabled", true, "tenio.config", config));
        Runtime.getRuntime().addShutdownHook(new Thread(context::close, "micronaut-shutdown"));
    }
}
