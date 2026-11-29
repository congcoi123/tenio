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

import com.tenio.client.codec.PacketCodec;
import com.tenio.client.codec.PayloadTransform;
import com.tenio.client.codec.WireFormat;
import com.tenio.client.internal.ProtocolConstants;

import javax.net.ssl.SSLSocketFactory;
import java.net.URI;

/**
 * Immutable per-connection settings. TLS uses the platform trust store and hostname verification.
 */
public final class ClientOptions {

    private static final int DEFAULT_CONNECT_TIMEOUT_MILLIS = 5000;
    private static final int DEFAULT_MAXIMUM_PACKET_BYTES = 1024 * 1024;
    private static final int DEFAULT_QUEUE_CAPACITY = 128;
    private static final int DEFAULT_MAXIMUM_QUEUED_BYTES = 4 * 1024 * 1024;


    final URI address;
    final WireFormat format;
    final int connectTimeout, maximumPacket, queueCapacity, maximumQueuedBytes;
    final PacketCodec codec;
    final SSLSocketFactory ssl;

    private ClientOptions(Builder b) {
        address = b.address;
        format = b.format;
        connectTimeout = b.timeout;
        maximumPacket = b.packet;
        queueCapacity = b.queue;
        maximumQueuedBytes = b.bytes;
        ssl = b.ssl;
        codec = new PacketCodec(b.packet, b.compressor, b.encryptor, b.threshold);
    }

    /**
     * Returns the configured endpoint URI.
     *
     * @return the immutable endpoint URI
     */
    public URI getAddress() {
        return address;
    }

    /**
     * Returns the default outgoing serialization format; incoming packets identify their own format.
     *
     * @return the outgoing format
     */
    public WireFormat getWireFormat() {
        return format;
    }

    /**
     * Mutable connection-settings builder; build validates and copies its values.
     */
    public static final class Builder {

        private final URI address;
        private WireFormat format = WireFormat.ZERO;
        private int timeout = DEFAULT_CONNECT_TIMEOUT_MILLIS,
                packet = DEFAULT_MAXIMUM_PACKET_BYTES,
                queue = DEFAULT_QUEUE_CAPACITY,
                bytes = DEFAULT_MAXIMUM_QUEUED_BYTES,
                threshold;
        private PayloadTransform compressor, encryptor;
        private SSLSocketFactory ssl = (SSLSocketFactory) SSLSocketFactory.getDefault();

        private Builder(String text) {
            address = URI.create(text);
        }

        /**
         * Creates a connection-options builder. Defaults are Zero, a 5000 ms connect/handshake timeout,
         * a 1 MiB payload limit, 128 queued messages and a 4 MiB queued-byte bound per transport.
         *
         * @param address endpoint URI using tcp, tls, ws or wss; credentials in the URI are rejected
         * @return a new independent builder
         */
        public static Builder newInstance(String address) {
            return new Builder(address);
        }

        /**
         * Selects the default outgoing payload format. Both supported incoming formats can still be
         * decoded.
         *
         * @param value non-null outgoing format
         * @return this builder
         */
        public Builder setWireFormat(WireFormat value) {
            format = value;
            return this;
        }

        /**
         * Configures the positive TCP connect and TLS/WebSocket handshake read timeout. Platform DNS
         * resolution and socket writes are not bounded by this setting.
         *
         * @param value positive timeout in milliseconds
         * @return this builder
         */
        public Builder setConnectTimeoutMillis(int value) {
            timeout = value;
            return this;
        }

        /**
         * Sets the maximum encoded and decoded payload size, from 3 bytes through 16 MiB. Decode
         * nesting remains bounded to 64 levels.
         *
         * @param value maximum payload size from 3 through 16777216 bytes
         * @return this builder
         */
        public Builder setMaximumPacketBytes(int value) {
            packet = value;
            return this;
        }

        /**
         * Sets per-transport outbound count and byte bounds. Byte admission includes the packet
         * currently being written; queue rejection is returned to send callers.
         *
         * @param messages     maximum queued outbound messages per transport; must be positive
         * @param maximumBytes maximum accepted output/payload size in bytes
         * @return this builder
         */
        public Builder setOutboundLimits(int messages, int maximumBytes) {
            queue = messages;
            bytes = maximumBytes;
            return this;
        }

        /**
         * Installs a thread-safe packet compressor/decompressor matching the server. A positive
         * threshold enables outgoing compression; compressed incoming packets require the configured
         * transform even when the threshold is zero.
         *
         * @param value          thread-safe compressor/decompressor matching the server, or null when unused
         * @param thresholdBytes positive size threshold for outgoing compression; zero disables
         *                       outgoing compression
         * @return this builder
         */
        public Builder setCompression(PayloadTransform value, int thresholdBytes) {
            compressor = value;
            threshold = thresholdBytes;
            return this;
        }

        /**
         * Installs a thread-safe application packet encryptor/decryptor matching the server. This is
         * separate from TLS; no built-in encryption algorithm or key is assumed.
         *
         * @param value thread-safe encryptor/decryptor matching the server, or null for no packet
         *              encryption
         * @return this builder
         */
        public Builder setEncryption(PayloadTransform value) {
            encryptor = value;
            return this;
        }

        /**
         * Selects the TLS socket factory. TLS 1.2 or newer and hostname verification remain enforced;
         * applications can supply their own trust store without disabling identity checks.
         *
         * @param value non-null TLS factory with the intended trust store
         * @return this builder
         */
        public Builder setSslSocketFactory(SSLSocketFactory value) {
            ssl = value;
            return this;
        }

        /**
         * Validates URI, sizes and transform settings and captures an immutable configuration. TCP/TLS
         * require an explicit port; WS/WSS default to 80/443.
         *
         * @return validated immutable connection options
         * @throws IllegalArgumentException if the endpoint or resource limits are invalid
         */
        public ClientOptions build() {
            String scheme = address.getScheme();
            if (!("tcp".equals(scheme)
                    || "tls".equals(scheme)
                    || "ws".equals(scheme)
                    || "wss".equals(scheme))
                    || address.getHost() == null
                    || address.getUserInfo() != null
                    || address.getFragment() != null
                    || address.getPort() > ProtocolConstants.MAX_PORT
                    || address.getPort() == 0
                    || timeout < 1
                    || packet < ProtocolConstants.MIN_PAYLOAD_BYTES
                    || packet > ProtocolConstants.MAX_PAYLOAD_BYTES
                    || queue < 1
                    || bytes < packet + ProtocolConstants.MAX_PACKET_HEADER_BYTES
                    || format == null
                    || ssl == null
                    || threshold < 0
                    || (threshold > 0 && compressor == null)) {
                throw new IllegalArgumentException("Invalid connection options");
            }
            if (("tcp".equals(scheme) || "tls".equals(scheme)) && address.getPort() < 1) {
                throw new IllegalArgumentException("TCP/TLS port is required");
            }
            return new ClientOptions(this);
        }
    }
}
