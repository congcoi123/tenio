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

package com.tenio.client.state;

import com.tenio.client.data.DataMap;

/**
 * In-memory credential/cursor holder. No automatic login, retries, logging or disk persistence.
 */
public final class RecoveryState {

    private final String identity;
    private String token;
    private long acknowledged;
    /**
     * Creates an in-memory holder for application-issued recovery credentials.
     *
     * @param identity authenticated application identity associated with the recovery credential
     * @param token    opaque recovery token delivered privately; never logged or persisted by this class
     */
    public RecoveryState(String identity, String token) {
        if (identity == null || token == null || identity.isEmpty() || token.isEmpty()) {
            throw new IllegalArgumentException("credentials");
        }
        this.identity = identity;
        this.token = token;
    }

    /**
     * Advances the cursor only after the application has completely applied the corresponding replay
     * updates. Backwards movement is rejected.
     *
     * @param sequence last replay sequence completely applied by the application
     * @throws IllegalArgumentException if sequence moves backwards
     */
    public synchronized void acknowledge(long sequence) {
        if (sequence < acknowledged) {
            throw new IllegalArgumentException("Sequence moved backwards");
        }
        acknowledged = sequence;
    }

    /**
     * Stores the rotated recovery credential and its applied cursor after a successful recovery
     * response. Tokens stay only in memory and are never logged by this class.
     *
     * @param value           non-empty opaque credential from the successful recovery response
     * @param appliedSequence last replay sequence represented by the applied recovery result
     * @throws IllegalArgumentException if the token is empty or the cursor moves backwards
     */
    public synchronized void rotate(String value, long appliedSequence) {
        if (value == null || value.isEmpty() || appliedSequence < acknowledged) {
            throw new IllegalArgumentException("Invalid recovery result");
        }
        token = value;
        acknowledged = appliedSequence;
    }

    /**
     * Builds a recovery handshake through the application adapter; this class reserves no wire keys
     * or operation codes.
     *
     * @param protocol application adapter defining the recovery handshake fields
     * @return the application-defined handshake map
     */
    public synchronized DataMap createRequest(Protocol protocol) {
        return protocol.createRequest(identity, token, acknowledged);
    }

    /**
     * Returns the last fully applied replay cursor.
     *
     * @return the acknowledged replay sequence
     */
    public synchronized long getAcknowledgedSequence() {
        return acknowledged;
    }

    /**
     * Returns a summary that does not expose credentials or payload values.
     *
     * @return a summary that does not expose credentials or payload values
     */
    public String toString() {
        return "RecoveryState[redacted]";
    }

    /**
     * Application adapter for constructing a recovery handshake.
     */
    public interface Protocol {
        /**
         * Builds a recovery handshake through the application adapter; this class reserves no wire keys
         * or operation codes.
         *
         * @param identity             authenticated application identity associated with the recovery credential
         * @param token                opaque recovery token delivered privately; never logged or persisted by this
         *                             class
         * @param acknowledgedSequence last sequence completely applied by the application
         * @return the application-defined handshake map
         */
        DataMap createRequest(String identity, String token, long acknowledgedSequence);
    }
}
