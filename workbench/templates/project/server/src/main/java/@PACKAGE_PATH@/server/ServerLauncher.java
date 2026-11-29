package @PACKAGE@.server;

import com.tenio.core.ApplicationLauncher;
import com.tenio.core.bootstrap.annotation.Bootstrap;

/**
 * Starts the local multiplayer starter server.
 */
@Bootstrap
public final class ServerLauncher {

    private ServerLauncher() {
    }

    /**
     * Starts Core with the selected server configuration.
     *
     * @param args optional configuration path
     */
    public static void main(String[] args) {
        ApplicationLauncher.run(ServerLauncher.class, args.length == 0
                ? new String[] {"config/server.xml"} : args);
    }
}
