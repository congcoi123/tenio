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

package com.tenio.client.internal;

/**
 * Shared SDK wire limits and framing sizes. These constants describe the protocol rather than
 * application configuration. Primitive widths use Java 7 APIs.
 */
public final class ProtocolConstants {

    /**
     * Smallest configured payload bound supported by the SDK codecs.
     */
    public static final int MIN_PAYLOAD_BYTES = 3;

    /**
     * Largest configurable encoded or decoded payload, in bytes.
     */
    public static final int MAX_PAYLOAD_BYTES = 16 * 1024 * 1024;

    /**
     * Largest TCP or UDP port number.
     */
    public static final int MAX_PORT = 65535;

    /**
     * Port returned by URI when no explicit port was supplied.
     */
    public static final int UNSPECIFIED_PORT = -1;

    /**
     * Default clear-text HTTP and WebSocket port.
     */
    public static final int DEFAULT_HTTP_PORT = 80;

    /**
     * Default HTTPS and secure WebSocket port.
     */
    public static final int DEFAULT_HTTPS_PORT = 443;

    /**
     * Mask for reading a signed byte as an unsigned wire value.
     */
    public static final int UNSIGNED_BYTE_MASK = 0xff;

    /**
     * Largest unsigned 16-bit wire length.
     */
    public static final int UNSIGNED_SHORT_MAX = 0xffff;

    /**
     * Size of the TenIO packet flags/type header.
     */
    public static final int PACKET_HEADER_BYTES = 1;

    /**
     * Largest TenIO stream header, including an extended length prefix.
     */
    public static final int MAX_PACKET_HEADER_BYTES = PACKET_HEADER_BYTES + Integer.SIZE / Byte.SIZE;

    /**
     * Maximum supported IPv4 UDP payload size, in bytes.
     */
    public static final int MAX_UDP_DATAGRAM_BYTES = 65507;

    /**
     * Extra receive byte used to detect an oversized datagram before decoding.
     */
    public static final int OVERSIZE_PROBE_BYTES = 1;

    private ProtocolConstants() {
    }
}
