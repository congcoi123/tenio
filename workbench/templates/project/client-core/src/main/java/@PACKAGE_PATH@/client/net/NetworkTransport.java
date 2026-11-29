package @PACKAGE@.client.net;

/**
 * Platform transport for login and board updates.
 */
public interface NetworkTransport {

    /**
     * Replaces the current connection with a new asynchronous connection.
     *
     * @param listener callback target on the application thread
     */
    void connect(TransportListener listener);

    /**
     * Sends the demo guest login on the current connection.
     *
     * @return whether the request was accepted locally
     */
    boolean sendLogin();

    /**
     * Sends a request to update one board cell.
     *
     * @param cell zero-based cell index in row order
     * @return whether the request was accepted locally
     */
    boolean sendUpdate(int cell);

    /**
     * Dispatches at most the given number of pending callbacks on the render thread.
     * Browser transports dispatch on the browser event thread and can use the default.
     *
     * @param maximumEvents upper bound for this frame
     */
    default void update(int maximumEvents) {
        // Browser callbacks already run on the application thread.
    }

    /**
     * Closes the connection and retires its callbacks.
     */
    void disconnect();
}
