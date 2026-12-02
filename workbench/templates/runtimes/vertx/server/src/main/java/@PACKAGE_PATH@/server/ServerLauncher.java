package @PACKAGE@.server;

import com.tenio.vertx.TenioVerticle;
import io.vertx.core.Vertx;

import java.util.List;

/** Deploys the TenIO server as a Vert.x verticle. */
public final class ServerLauncher {

    private ServerLauncher() {
    }

    /**
     * Deploys TenIO and closes Vert.x at JVM shutdown.
     *
     * @param args optional TenIO XML path as the first argument
     */
    public static void main(String[] args) {
        var config = args.length == 0 ? "config/server.xml" : args[0];
        var vertx = Vertx.vertx();
        try {
            var server = new TenioVerticle(config, List.of(
                    new BoardService(), new CommandPolicy(), new ConnectionHandler(), new UpdateCommand()));
            vertx.deployVerticle(server).toCompletionStage().toCompletableFuture().join();
            Runtime.getRuntime().addShutdownHook(new Thread(
                    () -> vertx.close().toCompletionStage().toCompletableFuture().join(), "vertx-shutdown"));
        } catch (RuntimeException exception) {
            vertx.close().toCompletionStage().toCompletableFuture().join();
            throw exception;
        }
    }
}
