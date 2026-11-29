package @PACKAGE@.web;

import @PACKAGE@.client.BoardGame;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplication;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/**
 * TeaVM entry point for the browser version of the shared LibGDX app.
 */
public final class WebLauncher {

    private WebLauncher() {
    }

    /**
     * Starts the shared client inside the browser canvas.
     *
     * @param args unused browser entry-point arguments
     */
    public static void main(String[] args) {
        var configuration = new WebApplicationConfiguration("canvas");
        configuration.width = 0;
        configuration.height = 0;
        configuration.padVertical = toolbarHeight();
        configuration.usePhysicalPixels = true;
        configuration.showDownloadLogs = false;
        var game = new BoardGame(new WebNetworkTransport());
        registerReconnect(game::requestReconnect);
        new WebApplication(game, configuration);
    }

    @JSBody(script = "return document.querySelector('form').offsetHeight;")
    private static native int toolbarHeight();

    @JSBody(params = "reconnect", script = "window.registerWorkbenchReconnect(reconnect);")
    private static native void registerReconnect(Reconnect reconnect);

    @JSFunctor
    private interface Reconnect extends JSObject {
        void run();
    }
}
