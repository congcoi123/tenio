package @PACKAGE@.desktop;

import @PACKAGE@.client.BoardGame;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/**
 * Opens the desktop client.
 */
public final class DesktopLauncher {

    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 720;
    private static final String DEFAULT_ENDPOINT = "tcp://127.0.0.1:8032";

    private DesktopLauncher() {
    }

    /**
     * Starts the desktop client.
     *
     * @param args optional TCP endpoint
     */
    public static void main(String[] args) {
        var configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("@TITLE@");
        configuration.setWindowedMode(WINDOW_WIDTH, WINDOW_HEIGHT);
        configuration.useVsync(true);
        String endpoint = args.length == 0 ? DEFAULT_ENDPOINT : args[0];
        new Lwjgl3Application(new BoardGame(new DesktopNetworkTransport(endpoint)), configuration);
    }
}
