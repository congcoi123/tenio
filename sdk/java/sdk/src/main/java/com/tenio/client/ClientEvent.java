/*
The MIT License

Copyright (c) 2016-2026 kong <congcoi123@gmail.com>

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.
*/

package com.tenio.client;

/**
 * Immutable event envelope. No credentials or payload values appear in toString().
 */
public final class ClientEvent {

    private final Type type;
    private final Transport transport;
    private final long connectionId;
    private final Message message;
    private final Throwable error;
    private final String reason;

    /**
     * Creates an immutable event envelope; payload content remains application-owned.
     *
     * @param type      event category to register or remove
     * @param transport transport carrying this event
     * @param id        numeric wire identifier or connection generation
     * @param message   decoded message or application message to encode
     * @param error     failure associated with the event, or null for a successful event
     * @param reason    stable diagnostic reason, or null for a message event
     */
    public ClientEvent(Type type, Transport transport, long id, Message message, Throwable error, String reason) {
        this.type = type;
        this.transport = transport;
        connectionId = id;
        this.message = message;
        this.error = error;
        this.reason = reason;
    }

    /**
     * Returns the event category.
     *
     * @return the event category
     */
    public Type getType() {
        return type;
    }

    /**
     * Returns the transport associated with the event.
     *
     * @return the transport associated with the event
     */
    public Transport getTransport() {
        return transport;
    }

    /**
     * Returns the owning connection generation.
     *
     * @return the owning connection generation
     */
    public long getConnectionId() {
        return connectionId;
    }

    /**
     * Returns the decoded payload, or null for non-message events.
     *
     * @return the decoded payload, or null for non-message events
     */
    public Message getMessage() {
        return message;
    }

    /**
     * Returns the associated failure, or null.
     *
     * @return the associated failure, or null
     */
    public Throwable getError() {
        return error;
    }

    /**
     * Returns the diagnostic reason, or null.
     *
     * @return the diagnostic reason, or null
     */
    public String getReason() {
        return reason;
    }

    /**
     * Returns a summary that does not expose credentials or payload values.
     *
     * @return a summary that does not expose credentials or payload values
     */
    public String toString() {
        return "ClientEvent[type="
                + type
                + ", transport="
                + transport
                + ", connectionId="
                + connectionId
                + ", reason="
                + reason
                + "]";
    }

    /**
     * Lifecycle, payload and diagnostic event categories.
     */
    public enum Type {
        /**
         * The stream handshake completed; application login has not run automatically.
         */
        CONNECTED,
        /**
         * Connection establishment or its TLS/WebSocket handshake failed.
         */
        CONNECT_FAILED,
        /**
         * The stream context closed; queued terminal diagnostics may still be pumped.
         */
        DISCONNECTED,
        /**
         * A complete application message was decoded.
         */
        MESSAGE,
        /**
         * A UDP socket opened; application registration may still be pending.
         */
        UDP_OPENED,
        /**
         * The UDP socket closed independently or with its stream.
         */
        UDP_CLOSED,
        /**
         * A transport, listener, codec or keepalive failure was recorded.
         */
        ERROR
    }

    /**
     * Transport associated with a decoded event.
     */
    public enum Transport {
        /**
         * A TCP or TLS stream.
         */
        TCP,
        /**
         * A WS or WSS binary-message stream.
         */
        WEB_SOCKET,
        /**
         * A peer-filtered datagram socket.
         */
        UDP
    }
}
