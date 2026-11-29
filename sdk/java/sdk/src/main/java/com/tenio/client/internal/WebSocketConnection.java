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

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Minimal RFC 6455 binary client. No negotiated extensions or text application frames.
 */
public final class WebSocketConnection {

    private static final String BASE64_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
    private static final String ACCEPT_KEY_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
    private static final int BASE64_INPUT_BLOCK_BYTES = 3;
    private static final int BASE64_LAST_INPUT_OFFSET = BASE64_INPUT_BLOCK_BYTES - 1;
    private static final int BASE64_FIRST_SHIFT = 2;
    private static final int BASE64_SECOND_SHIFT = 4;
    private static final int BASE64_SYMBOL_BITS = 6;
    private static final int BASE64_LOW_TWO_BITS_MASK = 0x03;
    private static final int BASE64_LOW_FOUR_BITS_MASK = 0x0f;
    private static final int BASE64_SYMBOL_MASK = 0x3f;
    private static final int HANDSHAKE_NONCE_BYTES = 16;
    private static final int HANDSHAKE_HEADER_LIMIT_BYTES = 16 * 1024;
    private static final int WEBSOCKET_VERSION = 13;
    private static final int HTTP_SWITCHING_PROTOCOLS = 101;
    private static final int HEADER_START = 0;
    private static final int HEADER_CR = 1;
    private static final int HEADER_CRLF = 2;
    private static final int HEADER_CRLF_CR = 3;
    private static final int HEADER_COMPLETE = 4;
    private static final int OPCODE_CONTINUATION = 0x00;
    private static final int OPCODE_BINARY = 0x02;
    private static final int OPCODE_CLOSE = 0x08;
    private static final int OPCODE_PING = 0x09;
    private static final int OPCODE_PONG = 0x0a;
    private static final int FIN_FLAG = 0x80;
    private static final int MASK_FLAG = 0x80;
    private static final int RESERVED_FLAGS = 0x70;
    private static final int OPCODE_MASK = 0x0f;
    private static final int CONTROL_OPCODE_FLAG = 0x08;
    private static final int PAYLOAD_LENGTH_MASK = 0x7f;
    private static final int SHORT_LENGTH_MARKER = 126;
    private static final int LONG_LENGTH_MARKER = 127;
    private static final int MAX_CONTROL_PAYLOAD_BYTES = 125;
    private static final int LONG_LENGTH_MINIMUM = ProtocolConstants.UNSIGNED_SHORT_MAX + 1;
    private static final int MASK_KEY_BYTES = 4;
    private static final int MASK_KEY_INDEX_MASK = MASK_KEY_BYTES - 1;
    private static final int WRITE_BUFFER_BYTES = 4096;
    private static final int CLOSE_STATUS_BYTES = Short.SIZE / Byte.SIZE;
    private static final int FIRST_CLOSE_STATUS = 1000;
    private static final int CLOSE_STATUS_LIMIT = 5000;
    private static final int RESERVED_CLOSE_STATUS = 1004;
    private static final int NO_CLOSE_STATUS = 1005;
    private static final int ABNORMAL_CLOSE_STATUS = 1006;
    private static final int TLS_FAILURE_CLOSE_STATUS = 1015;
    private static final int RESERVED_CLOSE_STATUS_START = 1016;
    private static final int APPLICATION_CLOSE_STATUS_START = 3000;
    private static final int FRAME_PAYLOAD_BYTES = 64 * 1024;
    private static final int CORE_MESSAGE_BYTES = 1024 * 1024;

    private final InputStream input;
    private final OutputStream output;
    private final int maximum;
    private final SecureRandom random = new SecureRandom();

    /**
     * Creates a bounded WebSocket transport over already connected streams.
     *
     * @param in      input stream
     * @param out     output stream
     * @param maximum maximum encoded/decoded message size in bytes
     */
    public WebSocketConnection(InputStream in, OutputStream out, int maximum) {
        input = in;
        output = out;
        this.maximum = maximum;
    }

    private static byte[] ascii(String text) throws IOException {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    private static String base64(byte[] bytes) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < bytes.length; i += BASE64_INPUT_BLOCK_BYTES) {
            int a = bytes[i] & ProtocolConstants.UNSIGNED_BYTE_MASK,
                    b = i + 1 < bytes.length ? bytes[i + 1] & ProtocolConstants.UNSIGNED_BYTE_MASK : 0,
                    c = i + BASE64_LAST_INPUT_OFFSET < bytes.length ? bytes[i + BASE64_LAST_INPUT_OFFSET] & ProtocolConstants.UNSIGNED_BYTE_MASK : 0;
            out.append(BASE64_ALPHABET.charAt(a >> BASE64_FIRST_SHIFT))
                    .append(BASE64_ALPHABET.charAt(((a & BASE64_LOW_TWO_BITS_MASK) << BASE64_SECOND_SHIFT) | (b >> BASE64_SECOND_SHIFT)))
                    .append(i + 1 < bytes.length ? BASE64_ALPHABET.charAt(((b & BASE64_LOW_FOUR_BITS_MASK) << BASE64_FIRST_SHIFT) | (c >> BASE64_SYMBOL_BITS)) : '=')
                    .append(i + BASE64_LAST_INPUT_OFFSET < bytes.length ? BASE64_ALPHABET.charAt(c & BASE64_SYMBOL_MASK) : '=');
        }
        return out.toString();
    }

    private static boolean tokens(String header, String token) {
        if (header == null) {
            return false;
        }
        for (String part : header.split(",")) {
            if (token.equalsIgnoreCase(part.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Performs an RFC 6455 HTTP upgrade with bounded headers and strict status, upgrade-token and
     * SHA-1 accept validation. No extensions or subprotocols are requested.
     *
     * @param uri target URI; must use the scheme supported by this operation
     * @throws IOException if encoding, protocol validation, size bounds or network I/O fails
     */
    public void handshake(URI uri) throws IOException {
        byte[] nonce = new byte[HANDSHAKE_NONCE_BYTES];
        random.nextBytes(nonce);
        String key = base64(nonce);
        String path = uri.getRawPath();
        if (path == null || path.isEmpty()) {
            path = "/";
        }
        if (uri.getRawQuery() != null) {
            path += "?" + uri.getRawQuery();
        }
        String host = uri.getHost();
        if (host.indexOf(':') >= 0 && !host.startsWith("[")) {
            host = "[" + host + "]";
        }
        if (uri.getPort() != ProtocolConstants.UNSPECIFIED_PORT) {
            host += ":" + uri.getPort();
        }
        output.write(ascii("GET "
                                + path
                                + " HTTP/1.1\r\nHost: "
                                + host
                                + "\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Key: "
                                + key
                                + "\r\nSec-WebSocket-Version: " + WEBSOCKET_VERSION + "\r\n\r\n"));
        output.flush();
        ByteArrayOutputStream header = new ByteArrayOutputStream();
        int state = HEADER_START;
        while (state < HEADER_COMPLETE) {
            int b = input.read();
            if (b < 0) {
                throw new EOFException("Incomplete WebSocket handshake");
            }
            header.write(b);
            if (header.size() > HANDSHAKE_HEADER_LIMIT_BYTES) {
                throw new IOException("Handshake header limit exceeded");
            }
            state = (state == HEADER_START && b == '\r')
                            ? HEADER_CR
                            : (state == HEADER_CR && b == '\n')
                            ? HEADER_CRLF
                            : (state == HEADER_CRLF && b == '\r')
                            ? HEADER_CRLF_CR
                            : (state == HEADER_CRLF_CR && b == '\n')
                            ? HEADER_COMPLETE : b == '\r' ? HEADER_CR : HEADER_START;
        }
        String[] lines = header.toString(StandardCharsets.US_ASCII.name()).split("\r\n");
        if (!lines[0].matches("HTTP/1[.][01] " + HTTP_SWITCHING_PROTOCOLS + "(?: .*|$)")) {
            throw new IOException("WebSocket upgrade was rejected");
        }
        Map<String, String> fields = new HashMap<String, String>();
        for (int i = 1; i < lines.length; i++) {
            int colon = lines[i].indexOf(':');
            if (colon <= 0) {
                throw new IOException("Malformed handshake");
            }
            String name = lines[i].substring(0, colon).trim().toLowerCase(Locale.ROOT);
            if (fields.containsKey(name)) {
                throw new IOException("Duplicate handshake header");
            }
            fields.put(name, lines[i].substring(colon + 1).trim());
        }
        String expected;
        try {
            expected = base64(MessageDigest.getInstance("SHA-1").digest(ascii(key + ACCEPT_KEY_GUID)));
        } catch (NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
        if (!expected.equals(fields.get("sec-websocket-accept"))
                || !"websocket".equalsIgnoreCase(fields.get("upgrade"))
                || !tokens(fields.get("connection"), "upgrade")
                || fields.containsKey("sec-websocket-extensions")
                || fields.containsKey("sec-websocket-protocol")) {
            throw new IOException("Invalid WebSocket handshake response");
        }
    }

    /**
     * Writes one client-masked binary message in frames of at most 64 KiB. Messages are bounded
     * by the configured maximum and Core 1.1.0's 1 MiB message limit, including the TenIO header.
     * Calls are serialized so control and data frames
     * cannot interleave. Socket writes can block; the owning transport uses a dedicated writer.
     *
     * @param bytes encoded bytes to read or write
     * @throws IOException if encoding, protocol validation, size bounds or network I/O fails
     */
    public synchronized void writeBinary(byte[] bytes) throws IOException {
        if (bytes.length > maximum || bytes.length > CORE_MESSAGE_BYTES) {
            throw new IOException("WebSocket message limit exceeded");
        }
        int offset = 0;
        do {
            int length = Math.min(FRAME_PAYLOAD_BYTES, bytes.length - offset);
            boolean last = offset + length == bytes.length;
            writeFrame(offset == 0 ? OPCODE_BINARY : OPCODE_CONTINUATION, bytes, offset, length, last);
            offset += length;
        } while (offset < bytes.length);
    }

    private void writeFrame(int opcode, byte[] bytes) throws IOException {
        writeFrame(opcode, bytes, 0, bytes.length, true);
    }

    private void writeFrame(int opcode, byte[] bytes, int offset, int n, boolean last) throws IOException {
        DataOutputStream out = new DataOutputStream(output);
        out.writeByte((last ? FIN_FLAG : 0) | opcode);
        if (n <= MAX_CONTROL_PAYLOAD_BYTES) {
            out.writeByte(MASK_FLAG | n);
        } else if (n <= ProtocolConstants.UNSIGNED_SHORT_MAX) {
            out.writeByte(MASK_FLAG | SHORT_LENGTH_MARKER);
            out.writeShort(n);
        } else {
            out.writeByte(MASK_FLAG | LONG_LENGTH_MARKER);
            out.writeLong(n);
        }
        byte[] mask = new byte[MASK_KEY_BYTES];
        random.nextBytes(mask);
        out.write(mask);
        byte[] block = new byte[Math.min(WRITE_BUFFER_BYTES, n)];
        for (int i = 0; i < n; ) {
            int count = Math.min(block.length, n - i);
            for (int j = 0; j < count; j++) {
                block[j] = (byte) (bytes[offset + i + j] ^ mask[(i + j) & MASK_KEY_INDEX_MASK]);
            }
            out.write(block, 0, count);
            i += count;
        }
        out.flush();
    }

    /**
     * Reads an unmasked server binary message, assembling bounded fragments and servicing
     * ping/pong/close control frames. Text frames, invalid lengths, status codes and reserved flags
     * are rejected.
     *
     * @return one binary message, or null after a close frame or clean EOF
     * @throws IOException if encoding, protocol validation, size bounds or network I/O fails
     */
    public byte[] readBinary() throws IOException {
        ByteArrayOutputStream message = null;
        DataInputStream in = new DataInputStream(input);
        while (true) {
            int first = in.read();
            if (first < 0) {
                if (message != null) {
                    throw new EOFException("Incomplete fragmented WebSocket message");
                }
                return null;
            }
            int second = in.readUnsignedByte();
            boolean fin = (first & FIN_FLAG) != 0;
            int opcode = first & OPCODE_MASK;
            if ((first & RESERVED_FLAGS) != 0 || (second & MASK_FLAG) != 0) {
                throw new IOException("Unsupported WebSocket frame flags");
            }
            int marker = second & PAYLOAD_LENGTH_MASK;
            long size = marker;
            if (marker == SHORT_LENGTH_MARKER) {
                size = in.readUnsignedShort();
                if (size < SHORT_LENGTH_MARKER) {
                    throw new IOException("Non-canonical frame length");
                }
            } else if (marker == LONG_LENGTH_MARKER) {
                size = in.readLong();
                if (size < LONG_LENGTH_MINIMUM) {
                    throw new IOException("Invalid frame length");
                }
            }
            boolean control = (opcode & CONTROL_OPCODE_FLAG) != 0;
            if (size > maximum || size < 0 || (control && (!fin || size > MAX_CONTROL_PAYLOAD_BYTES))) {
                throw new IOException("WebSocket frame limit exceeded");
            }
            if (!control && message != null && size > maximum - message.size()) {
                throw new IOException("Fragmented message limit exceeded");
            }
            byte[] data = new byte[(int) size];
            in.readFully(data);
            if (opcode == OPCODE_PING) {
                synchronized (this) {
                    writeFrame(OPCODE_PONG, data);
                }
                continue;
            }
            if (opcode == OPCODE_PONG) {
                continue;
            }
            if (opcode == OPCODE_CLOSE) {
                if (data.length > 0 && data.length < CLOSE_STATUS_BYTES) {
                    throw new IOException("Invalid close frame");
                }
                if (data.length >= CLOSE_STATUS_BYTES) {
                    int code = ((data[0] & ProtocolConstants.UNSIGNED_BYTE_MASK) << Byte.SIZE) | (data[1] & ProtocolConstants.UNSIGNED_BYTE_MASK);
                    if (code < FIRST_CLOSE_STATUS
                            || code >= CLOSE_STATUS_LIMIT
                            || code == RESERVED_CLOSE_STATUS
                            || code == NO_CLOSE_STATUS
                            || code == ABNORMAL_CLOSE_STATUS
                            || code == TLS_FAILURE_CLOSE_STATUS
                            || (code >= RESERVED_CLOSE_STATUS_START && code < APPLICATION_CLOSE_STATUS_START)) {
                        throw new IOException("Invalid close status");
                    }
                    try {
                        StandardCharsets.UTF_8
                                .newDecoder()
                                .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                                .decode(java.nio.ByteBuffer.wrap(data, CLOSE_STATUS_BYTES, data.length - CLOSE_STATUS_BYTES));
                    } catch (java.nio.charset.CharacterCodingException failure) {
                        throw new IOException("Invalid close reason", failure);
                    }
                }
                synchronized (this) {
                    writeFrame(OPCODE_CLOSE, data);
                }
                return null;
            }
            if (opcode == OPCODE_BINARY) {
                if (message != null) {
                    throw new IOException("Unexpected new binary frame");
                }
                if (fin) {
                    return data;
                }
                message = new ByteArrayOutputStream();
            } else if (opcode != OPCODE_CONTINUATION || message == null) {
                throw new IOException("Expected binary/continuation frame");
            }
            message.write(data);
            if (fin) {
                return message.toByteArray();
            }
        }
    }
}
