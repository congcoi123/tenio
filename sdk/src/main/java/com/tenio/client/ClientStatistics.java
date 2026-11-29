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
 * Immutable totals for this client's lifetime; local sends do not imply server acknowledgement.
 */
public final class ClientStatistics {

    private final long receivedPackets,
            sentPackets,
            receivedBytes,
            sentBytes,
            rejectedSends,
            eventOverflows;

    /**
     * Captures immutable cumulative counters for one client instance.
     *
     * @param rp        total decoded application packets received
     * @param sp        total packets handed to socket writes
     * @param rb        total TenIO-framed bytes received, excluding WebSocket/TLS framing
     * @param sb        total TenIO-framed bytes written, excluding WebSocket/TLS framing
     * @param rejected  outbound queue rejections; callers retain responsibility for retries
     * @param overflows event queue overflows that aborted a connection
     */
    public ClientStatistics(long rp, long sp, long rb, long sb, long rejected, long overflows) {
        receivedPackets = rp;
        sentPackets = sp;
        receivedBytes = rb;
        sentBytes = sb;
        rejectedSends = rejected;
        eventOverflows = overflows;
    }

    /**
     * Returns total successfully decoded packets received.
     *
     * @return total successfully decoded packets received
     */
    public long getReceivedPackets() {
        return receivedPackets;
    }

    /**
     * Returns total packets written to the local sockets.
     *
     * @return total packets written to the local sockets
     */
    public long getSentPackets() {
        return sentPackets;
    }

    /**
     * Returns TenIO-framed bytes received, excluding TLS/WebSocket framing.
     *
     * @return TenIO-framed bytes received, excluding TLS/WebSocket framing
     */
    public long getReceivedBytes() {
        return receivedBytes;
    }

    /**
     * Returns TenIO-framed bytes written, excluding TLS/WebSocket framing.
     *
     * @return TenIO-framed bytes written, excluding TLS/WebSocket framing
     */
    public long getSentBytes() {
        return sentBytes;
    }

    /**
     * Returns local outbound queue rejections.
     *
     * @return local outbound queue rejections
     */
    public long getRejectedSends() {
        return rejectedSends;
    }

    /**
     * Returns event queue overflows that aborted a connection.
     *
     * @return event queue overflows that aborted a connection
     */
    public long getEventOverflows() {
        return eventOverflows;
    }
}
