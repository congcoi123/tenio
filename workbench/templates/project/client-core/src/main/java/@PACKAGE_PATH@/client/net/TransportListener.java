package @PACKAGE@.client.net;

/**
 * Receives format-independent events from a desktop or browser connection.
 */
public interface TransportListener {

    /**
     * Signals that the transport is ready to send the login message.
     */
    void onConnected();

    /**
     * Receives an authoritative board snapshot.
     *
     * @param revision committed server revision
     * @param cells board cells in row order
     * @param error server rejection text, or an empty string
     */
    void onSnapshot(long revision, byte[] cells, String error);

    /**
     * Reports a connection that could not open or has already closed.
     *
     * @param reason user-facing connection status
     */
    void onDisconnected(String reason);

    /**
     * Reports a transport or packet error.
     *
     * @param message user-facing error message
     */
    void onError(String message);
}
