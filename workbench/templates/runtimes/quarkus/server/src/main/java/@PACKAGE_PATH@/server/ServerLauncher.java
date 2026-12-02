package @PACKAGE@.server;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

/** Starts the packaged Quarkus server. */
@QuarkusMain
public final class ServerLauncher {

    private ServerLauncher() {
    }

    /**
     * Starts Quarkus and its TenIO lifecycle adapter.
     *
     * @param args Quarkus application arguments
     */
    public static void main(String[] args) {
        Quarkus.run(args);
    }
}
