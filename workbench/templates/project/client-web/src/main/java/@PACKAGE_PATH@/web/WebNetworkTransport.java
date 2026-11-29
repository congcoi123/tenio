package @PACKAGE@.web;

import @PACKAGE@.client.net.NetworkTransport;
import @PACKAGE@.client.net.TransportListener;
import @PACKAGE@.shared.Protocol;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;
import org.teavm.jso.typedarrays.Int8Array;
import org.teavm.jso.websocket.WebSocket;

/**
 * Browser-native WebSocket transport using TenIO's uncompressed MessagePack framing.
 */
final class WebNetworkTransport implements NetworkTransport {

    private static final int OPEN_STATE = 1;
    private static final int MESSAGE_PACK = 1;
    private static final int MAX_FRAME_BYTES = 64 * 1024;
    private static final int MAX_BUFFERED_BYTES = 128 * 1024;

    private WebSocket socket;

    @Override
    public void connect(TransportListener listener) {
        disconnect();
        String address = endpoint();
        if (address == null) {
            listener.onDisconnected("Enter a valid WebSocket URL. HTTPS pages require wss://.");
            return;
        }
        WebSocket connection;
        try {
            connection = new WebSocket(address);
        } catch (RuntimeException exception) {
            listener.onDisconnected("Invalid WebSocket URL. Check the address above.");
            return;
        }
        socket = connection;
        connection.setBinaryType("arraybuffer");
        connection.onOpen(event -> {
            if (socket == connection) {
                listener.onConnected();
            }
        });
        connection.onMessage(event -> {
            if (socket == connection) {
                receive(Int8Array.create(event.getDataAsArray()), listener);
            }
        });
        connection.onClose(event -> {
            if (socket == connection) {
                socket = null;
                listener.onDisconnected("Disconnected. Click Connect to rejoin.");
            }
        });
        connection.onError(event -> {
            if (socket == connection) {
                listener.onError("WebSocket error. Check the address and server.");
            }
        });
    }

    private void receive(Int8Array frame, TransportListener listener) {
        if (frame.getLength() <= 1 || frame.getLength() > MAX_FRAME_BYTES || frame.get(0) != MESSAGE_PACK) {
            listener.onError("Expected an uncompressed TenIO MessagePack frame.");
            return;
        }
        Snapshot snapshot = decode(frame, Protocol.REVISION, Protocol.CELLS, Protocol.ERROR, Protocol.CELL_COUNT);
        if (snapshot == null) {
            listener.onError("Invalid board snapshot.");
            return;
        }
        Int8Array bytes = snapshot.getCells();
        byte[] cells = new byte[bytes.getLength()];
        for (int index = 0; index < cells.length; index++) {
            cells[index] = bytes.get(index);
        }
        listener.onSnapshot((long) snapshot.getRevision(), cells, snapshot.getError());
    }

    @Override
    public boolean sendLogin() {
        return send(encodeLogin(MESSAGE_PACK, Protocol.ACTION, Protocol.LOGIN));
    }

    @Override
    public boolean sendUpdate(int cell) {
        return send(encodeUpdate(MESSAGE_PACK, Protocol.OPERATION, Protocol.UPDATE, Protocol.CELL, cell));
    }

    private boolean send(Int8Array frame) {
        if (socket == null || socket.getReadyState() != OPEN_STATE
                || socket.getBufferedAmount() > MAX_BUFFERED_BYTES) {
            return false;
        }
        socket.send(frame.getBuffer());
        return true;
    }

    @Override
    public void disconnect() {
        WebSocket connection = socket;
        socket = null;
        if (connection != null) {
            connection.close();
        }
    }

    @JSBody(script = "return window.workbenchEndpoint();")
    private static native String endpoint();

    @JSBody(params = {"format", "action", "login"},
            script = "return window.tenioMessagePack.login(format, action, login);")
    private static native Int8Array encodeLogin(int format, String action, String login);

    @JSBody(params = {"format", "op", "code", "cellKey", "cell"},
            script = "return window.tenioMessagePack.update(format, op, code, cellKey, cell);")
    private static native Int8Array encodeUpdate(int format, String op, int code, String cellKey, int cell);

    @JSBody(params = {"frame", "revision", "cells", "error", "size"},
            script = "return window.tenioMessagePack.snapshot(frame, revision, cells, error, size);")
    private static native Snapshot decode(Int8Array frame, String revision, String cells, String error, int size);

    private interface Snapshot extends JSObject {
        @JSProperty
        double getRevision();

        @JSProperty
        Int8Array getCells();

        @JSProperty
        String getError();
    }
}
