package @PACKAGE@.desktop;

import @PACKAGE@.client.net.NetworkTransport;
import @PACKAGE@.client.net.TransportListener;
import @PACKAGE@.shared.Protocol;
import com.tenio.client.ClientEvent;
import com.tenio.client.ClientOptions;
import com.tenio.client.TenioClient;
import com.tenio.client.data.DataMap;

import java.io.IOException;

/**
 * Desktop TCP transport backed by the official TenIO Java Client SDK.
 */
final class DesktopNetworkTransport implements NetworkTransport {

    private final String endpoint;
    private TenioClient client;

    DesktopNetworkTransport(String endpoint) {
        this.endpoint = endpoint;
    }

    @Override
    public void connect(TransportListener listener) {
        disconnect();
        client = new TenioClient();
        client.addEventListener(ClientEvent.Type.CONNECTED, event -> listener.onConnected());
        client.addEventListener(ClientEvent.Type.MESSAGE, event -> {
            if (event.getMessage().getData() instanceof DataMap message) {
                listener.onSnapshot(message.getLong(Protocol.REVISION), message.getByteArray(Protocol.CELLS),
                        message.getString(Protocol.ERROR));
            }
        });
        client.addEventListener(ClientEvent.Type.CONNECT_FAILED,
                event -> listener.onDisconnected("Connection failed. Press R."));
        client.addEventListener(ClientEvent.Type.DISCONNECTED,
                event -> listener.onDisconnected("Disconnected. Press R."));
        client.addEventListener(ClientEvent.Type.ERROR,
                event -> listener.onError("Transport error. Press R to retry."));
        client.connect(ClientOptions.Builder.newInstance(endpoint).build());
    }

    @Override
    public boolean sendLogin() {
        return send(new DataMap().putString(Protocol.ACTION, Protocol.LOGIN));
    }

    @Override
    public boolean sendUpdate(int cell) {
        return send(new DataMap().putShort(Protocol.OPERATION, Protocol.UPDATE).putInteger(Protocol.CELL, cell));
    }

    private boolean send(DataMap message) {
        try {
            return client != null && client.send(message);
        } catch (IOException | IllegalStateException exception) {
            return false;
        }
    }

    @Override
    public void update(int maximumEvents) {
        client.pollEvents(maximumEvents);
    }

    @Override
    public void disconnect() {
        if (client != null) {
            client.close();
            client = null;
        }
    }
}
