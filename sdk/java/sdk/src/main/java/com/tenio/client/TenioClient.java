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

import com.tenio.client.codec.WireFormat;
import com.tenio.client.data.DataMap;
import com.tenio.client.internal.WebSocketConnection;
import com.tenio.client.internal.ProtocolConstants;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import java.io.Closeable;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.util.EnumMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Standalone Java 7 client. Network I/O is asynchronous and bounded. Applications register
 * listeners and call pollEvents() on their own event/render thread. No reflection or annotations.
 */
public final class TenioClient implements Closeable {

    private static final String TLS_1_2_PROTOCOL = "TLSv1.2";
    private static final String TLS_1_3_PROTOCOL = "TLSv1.3";
    private static final int DEFAULT_EVENT_CAPACITY = 512;
    private static final int MINIMUM_EVENT_CAPACITY = 2;
    private static final int UNREGISTERED_CONVEY_ID = -1;
    private static final int NO_READ_TIMEOUT = 0;


    private final Object lifecycle = new Object();
    private final ArrayBlockingQueue<ClientEvent> events;
    private final EnumMap<ClientEvent.Type, CopyOnWriteArrayList<ClientListener>> listeners = new EnumMap<>(ClientEvent.Type.class);
    private final AtomicBoolean polling = new AtomicBoolean();
    private final AtomicLong ids = new AtomicLong();
    private final AtomicLong udpIds = new AtomicLong();
    private final AtomicLong receivedPackets = new AtomicLong(),
            sentPackets = new AtomicLong(),
            receivedBytes = new AtomicLong(),
            sentBytes = new AtomicLong(),
            rejected = new AtomicLong(),
            overflows = new AtomicLong();
    private volatile Connection active;
    private volatile boolean disposed;
    private volatile Throwable lastError;

    /**
     * Creates a client with a 512-event bounded queue and no active network or heartbeat workers.
     */
    public TenioClient() {
        this(DEFAULT_EVENT_CAPACITY);
    }

    /**
     * Creates an idle client with a bounded event queue and no active network workers.
     *
     * @param eventCapacity maximum pending events; at least two so terminal diagnostics can be
     *                      retained
     * @throws IllegalArgumentException if eventCapacity is less than two
     */
    public TenioClient(int eventCapacity) {
        if (eventCapacity < MINIMUM_EVENT_CAPACITY) {
            throw new IllegalArgumentException("Event capacity must be at least two");
        }
        events = new ArrayBlockingQueue<ClientEvent>(eventCapacity);
        for (ClientEvent.Type t : ClientEvent.Type.values()) {
            listeners.put(t, new CopyOnWriteArrayList<ClientListener>());
        }
    }

    private static Thread thread(String name, Runnable work) {
        Thread t = new Thread(work, name);
        t.setDaemon(true);
        t.start();
        return t;
    }

    private static void closeSocket(Socket socket) {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * Registers one listener idempotently for an event category. Registration does not start
     * networking. Callbacks run on the thread calling pollEvents, never a socket or timer thread.
     *
     * @param type     event category to register or remove
     * @param listener callback to invoke only from pollEvents; must not be null
     * @return a handle that removes this exact listener registration
     */
    public Subscription addEventListener(final ClientEvent.Type type, final ClientListener listener) {
        if (type == null || listener == null) {
            throw new IllegalArgumentException("Listener fields");
        }
        listeners.get(type).addIfAbsent(listener);
        return new Subscription() {
            public void remove() {
                listeners.get(type).remove(listener);
            }
        };
    }

    /**
     * Removes the listener from this event category. A callback already being dispatched can
     * complete.
     *
     * @param type     event category to register or remove
     * @param listener callback to invoke only from pollEvents; must not be null
     */
    public void removeEventListener(ClientEvent.Type type, ClientListener listener) {
        listeners.get(type).remove(listener);
    }

    /**
     * Dispatches bounded queued events on the calling thread. Concurrent or reentrant polling is
     * rejected. Stale connection messages are skipped; listener runtime failures are isolated,
     * retained as the last error and reported once as an ERROR event.
     *
     * @param maximum maximum number of queued events to dispatch; must be positive
     * @return the number of events dispatched during this call
     */
    public int pollEvents(int maximum) {
        if (maximum < 1) {
            throw new IllegalArgumentException("maximum");
        }
        if (!polling.compareAndSet(false, true)) {
            throw new IllegalStateException("Only one event pump may run at a time");
        }
        int count = 0;
        try {
            ClientEvent event;
            while (count < maximum && (event = events.poll()) != null) {
                Connection current = active;
                if ((event.getType() == ClientEvent.Type.MESSAGE
                        || event.getType() == ClientEvent.Type.CONNECTED
                        || event.getType() == ClientEvent.Type.UDP_OPENED)
                        && (current == null || current.id != event.getConnectionId())) {
                    continue;
                }
                for (ClientListener listener : listeners.get(event.getType())) {
                    try {
                        listener.onEvent(event);
                    } catch (RuntimeException failure) {
                        lastError = failure;
                        if (event.getType() != ClientEvent.Type.ERROR) {
                            post(current, new ClientEvent(
                                    ClientEvent.Type.ERROR,
                                    event.getTransport(),
                                    event.getConnectionId(),
                                    null,
                                    failure,
                                    "LISTENER_FAILURE"));
                        }
                    }
                }
                count++;
            }
        } finally {
            polling.set(false);
        }
        return count;
    }

    /**
     * Returns the latest transport, callback, codec or keepalive failure without clearing it.
     *
     * @return the latest observed failure, or null if none has been recorded
     */
    public Throwable getLastError() {
        return lastError;
    }

    /**
     * Tests whether the current transport handshake completed and its context has not been closed.
     * This does not imply application login or a recent heartbeat acknowledgement.
     *
     * @return true if the stream context is connected
     */
    public boolean isConnected() {
        Connection c = active;
        return c != null && c.connected && !c.closed;
    }

    /**
     * Returns the generation of the most recently created connection context.
     *
     * @return the connection generation, or zero before the first connect call
     */
    public long getConnectionId() {
        Connection c = active;
        return c == null ? 0 : c.id;
    }

    /**
     * Creates an immutable snapshot of lifetime packet/byte counts and local rejection totals.
     * Counters are diagnostic totals, not delivery acknowledgements.
     *
     * @return the current statistics snapshot
     */
    public ClientStatistics getStatistics() {
        return new ClientStatistics(
                receivedPackets.get(),
                sentPackets.get(),
                receivedBytes.get(),
                sentBytes.get(),
                rejected.get(),
                overflows.get());
    }

    /**
     * Starts asynchronous connection establishment. Only one active connection attempt or stream is
     * allowed. CONNECTED is queued after TCP/TLS and any WebSocket handshake succeeds; failure queues
     * CONNECT_FAILED and DISCONNECTED. No login or heartbeat payload is sent automatically.
     *
     * @param options immutable endpoint, codec and queue settings; must not be null
     * @throws IllegalStateException if the required connection/registration state is unavailable
     */
    public void connect(ClientOptions options) {
        if (options == null) {
            throw new IllegalArgumentException("options");
        }
        final Connection connection;
        synchronized (lifecycle) {
            if (disposed) {
                throw new IllegalStateException("Client is closed");
            }
            if (active != null && !active.closed) {
                throw new IllegalStateException("Already connecting or connected");
            }
            connection = new Connection(ids.incrementAndGet(), options);
            active = connection;
        }
        thread("tenio-client-reader-" + connection.id,
                new Runnable() {
                    public void run() {
                        runConnection(connection);
                    }
                }
        );
    }

    /**
     * Serializes the application payload on the calling thread and offers its detached bytes to the
     * bounded stream writer. It never waits for server acknowledgement. An inactive client throws
     * IllegalStateException; false means local queue rejection and permits application-controlled
     * retry.
     *
     * @param data SDK map/array or a ported Common container matching the wire format
     * @return true if queued locally; false if the bounded writer rejected the packet
     * @throws IOException           if encoding, protocol validation, size bounds or network I/O fails
     * @throws IllegalStateException if the required connection/registration state is unavailable
     */
    public boolean send(Object data) throws IOException {
        Connection c = connected();
        return enqueue(c, data, c.options.format);
    }

    /**
     * Serializes the application payload on the calling thread and offers its detached bytes to the
     * bounded stream writer. It never waits for server acknowledgement. An inactive client throws
     * IllegalStateException; false means local queue rejection and permits application-controlled
     * retry.
     *
     * @param data   SDK map/array or a ported Common container matching the wire format
     * @param format wire serialization format used for this message
     * @return true if queued locally; false if the bounded writer rejected the packet
     * @throws IOException           if encoding, protocol validation, size bounds or network I/O fails
     * @throws IllegalStateException if the required connection/registration state is unavailable
     */
    public boolean send(Object data, WireFormat format) throws IOException {
        return enqueue(connected(), data, format);
    }

    private boolean enqueue(Connection c, Object data, WireFormat format) throws IOException {
        byte[] bytes = c.options.codec.encode(new Message(data, format), !c.webSocket);
        boolean accepted = c.writes.offer(bytes);
        if (!accepted) {
            rejected.incrementAndGet();
        }
        return accepted;
    }

    /**
     * Starts one connection-owned application heartbeat after authentication. The first attempt waits
     * one interval; repeated starts retain the original factory and interval. Null payloads skip an
     * attempt. Factory failure closes that stream; replacement/disposal cancels the worker and
     * prevents late payloads reaching a new connection.
     *
     * @param intervalMillis positive delay between attempts, in milliseconds
     * @param payload        fast, thread-safe application payload factory; null results skip one attempt
     * @throws IllegalStateException if the required connection/registration state is unavailable
     */
    public void startHeartbeat(long intervalMillis, KeepAlivePayload payload) {
        Connection c = connected();
        synchronized (lifecycle) {
            if (c.closed || active != c) {
                throw new IllegalStateException("Connection changed");
            }
            if (c.heartbeat != null) {
                return;
            }
            c.heartbeat = new KeepAliveTask(c, null, intervalMillis, payload);
            c.heartbeat.start(false);
        }
    }

    /**
     * Cancels the active connection heartbeat without closing the stream. A factory already running
     * must cooperate with interruption; its late payload is discarded.
     */
    public void stopHeartbeat() {
        Connection c = active;
        if (c != null) {
            synchronized (lifecycle) {
                if (c.heartbeat != null) {
                    c.heartbeat.close();
                    c.heartbeat = null;
                }
            }
        }
    }

    /**
     * Starts connection-owned UDP NAT maintenance after registration, with an immediate first
     * attempt. It uses the default core u/d wrapper. Null payloads skip attempts; factory failures
     * are reported without closing TCP or cancelling future attempts. Closing/replacing UDP cancels
     * the task. UDP traffic never substitutes for a TCP application heartbeat.
     *
     * @param intervalMillis positive delay between attempts, in milliseconds
     * @param payload        fast, thread-safe application payload factory; null results skip one attempt
     * @throws IllegalStateException if the required connection/registration state is unavailable
     */
    public void startUdpKeepAlive(long intervalMillis, KeepAlivePayload payload) {
        Connection c = connected();
        synchronized (lifecycle) {
            Udp u = c.udp;
            if (c.closed || u == null || u.closed || u.convey < 0) {
                throw new IllegalStateException("UDP is not registered");
            }
            if (u.keepAlive != null) {
                return;
            }
            u.keepAlive = new KeepAliveTask(c, u, intervalMillis, payload);
            u.keepAlive.start(true);
        }
    }

    /**
     * Cancels UDP NAT maintenance without closing its socket. A late factory result is discarded
     * after cancellation.
     */
    public void stopUdpKeepAlive() {
        Connection c = active;
        if (c != null) {
            synchronized (lifecycle) {
                Udp u = c.udp;
                if (u != null && u.keepAlive != null) {
                    u.keepAlive.close();
                    u.keepAlive = null;
                }
            }
        }
    }

    /**
     * Returns the generation of the active UDP socket.
     *
     * @return the UDP generation, or zero if no active UDP socket exists
     */
    public long getUdpId() {
        Connection c = active;
        Udp u = c == null ? null : c.udp;
        return u == null || u.closed ? 0 : u.id;
    }

    /**
     * Copies top-level fields into an application request containing a short op field and queues it
     * on the stream. The op key is an example convention, not a reserved TenIO protocol field. Nested
     * values are serialized before return.
     *
     * @param code application command code encoded as a short op field
     * @param data SDK map/array or a ported Common container matching the wire format
     * @return true if queued locally; false on local backpressure
     * @throws IOException           if encoding, protocol validation, size bounds or network I/O fails
     * @throws IllegalStateException if the required connection/registration state is unavailable
     */
    public boolean sendCommand(short code, DataMap data) throws IOException {
        DataMap envelope = new DataMap();
        for (String key : data.getKeys()) {
            envelope.put(key, data.get(key));
        }
        envelope.putShort("op", code);
        return send(envelope);
    }

    /**
     * Opens a connected, peer-filtered UDP socket alongside a TCP/TLS session. Current TenIO Core
     * rejects UDP registration for WebSocket sessions. Host resolution and socket creation occur on
     * the caller; packet reads and writes use independent daemon workers. Application registration
     * must complete before sendUdp.
     *
     * @param host UDP peer host name or address; resolution occurs on the calling thread
     * @param port UDP peer port in the range 1 through 65535
     * @throws IOException           if encoding, protocol validation, size bounds or network I/O fails
     * @throws IllegalStateException if the required connection/registration state is unavailable
     */
    public void openUdp(String host, int port) throws IOException {
        final Connection c = connected();
        if (c.webSocket) {
            throw new IllegalStateException("TenIO Core requires TCP for UDP registration");
        }
        final Udp u = new Udp(c, host, port, udpIds.incrementAndGet());
        synchronized (lifecycle) {
            if (c.closed || active != c || c.udp != null) {
                u.socket.close();
                throw new IllegalStateException("UDP already open or connection changed");
            }
            c.udp = u;
            postLocked(c, new ClientEvent(ClientEvent.Type.UDP_OPENED, ClientEvent.Transport.UDP, c.id, null, null, "OPENED"));
        }
        thread("tenio-client-udp-writer-" + c.id,
                new Runnable() {
                    public void run() {
                        writeUdp(c, u);
                    }
                }
        );
        thread("tenio-client-udp-reader-" + c.id,
                new Runnable() {
                    public void run() {
                        readUdp(c, u);
                    }
                }
        );
    }

    /**
     * Wraps the registration body in the default core d field and queues it without a convey ID. The
     * application must validate the server response, then call setUdpConvey. Custom UDP policies use
     * sendUdpRaw instead.
     *
     * @param registration application registration body; the default core d wrapper is added
     *                     automatically
     * @return true if the registration datagram was queued locally; false on backpressure
     * @throws IOException           if encoding, protocol validation, size bounds or network I/O fails
     * @throws IllegalStateException if the required connection/registration state is unavailable
     */
    public boolean sendUdpRegistration(DataMap registration) throws IOException {
        return sendUdpRaw(new DataMap().put("d", registration));
    }

    /**
     * Selects the convey ID returned by successful application registration. This does not perform or
     * authenticate registration itself.
     *
     * @param value value to store or configure; see the method contract for accepted types
     */
    public void setUdpConvey(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("convey");
        }
        Connection c = connected();
        if (c.udp == null) {
            throw new IllegalStateException("UDP is not open");
        }
        c.udp.convey = value;
    }

    /**
     * Queues an application datagram wrapped with integer u and nested d fields using the registered
     * convey ID. Delivery, ordering and acknowledgement are not guaranteed by UDP.
     *
     * @param data SDK map/array or a ported Common container matching the wire format
     * @return true if queued locally; false on UDP writer backpressure
     * @throws IOException           if encoding, protocol validation, size bounds or network I/O fails
     * @throws IllegalStateException if the required connection/registration state is unavailable
     */
    public boolean sendUdp(Object data) throws IOException {
        Connection c = connected();
        Udp u = c.udp;
        if (u == null || u.convey < 0) {
            throw new IllegalStateException("UDP registration is incomplete");
        }
        return enqueueUdp(c, u, new DataMap().putInteger("u", u.convey).put("d", data));
    }

    /**
     * Queues a complete UDP envelope without adding fields. Use this for custom DatagramPacketPolicy
     * implementations. A datagram exceeding 65507 bytes is rejected before socket admission.
     *
     * @param envelope complete application datagram envelope for a custom DatagramPacketPolicy
     * @return true if queued locally; false on UDP writer backpressure
     * @throws IOException           if encoding, protocol validation, size bounds or network I/O fails
     * @throws IllegalStateException if the required connection/registration state is unavailable
     */
    public boolean sendUdpRaw(Object envelope) throws IOException {
        Connection c = connected();
        Udp u = c.udp;
        if (u == null || u.closed) {
            throw new IllegalStateException("UDP is not open");
        }
        return enqueueUdp(c, u, envelope);
    }

    private boolean enqueueUdp(Connection c, Udp u, Object envelope) throws IOException {
        byte[] bytes = c.options.codec.encode(new Message(envelope, c.options.format), false);
        if (bytes.length > ProtocolConstants.MAX_UDP_DATAGRAM_BYTES) {
            throw new IOException("UDP datagram exceeds " + ProtocolConstants.MAX_UDP_DATAGRAM_BYTES + " bytes");
        }
        boolean accepted = u.writes.offer(bytes);
        if (!accepted) {
            rejected.incrementAndGet();
        }
        return accepted;
    }

    /**
     * Closes only the active UDP socket, its queues and NAT-maintenance worker. The main connection
     * remains available.
     */
    public void closeUdp() {
        Connection c = active;
        if (c != null) {
            closeUdp(c, "LOCAL_CLOSE", null);
        }
    }

    /**
     * Closes the active stream and UDP sockets, cancels their heartbeat tasks and stops writer
     * admission. The client can be connected again; no automatic login/recovery is attempted.
     */
    public void disconnect() {
        Connection c = active;
        if (c != null) {
            terminate(c, "LOCAL_CLOSE", null);
        }
    }

    /**
     * Permanently disposes this client and disconnects its transports. Subsequent connect calls are
     * rejected. Pending terminal events may still be pumped; listener subscriptions can be removed
     * independently.
     */
    public void close() {
        synchronized (lifecycle) {
            disposed = true;
        }
        disconnect();
    }

    private Connection connected() {
        Connection c = active;
        if (c == null || !c.connected || c.closed) {
            throw new IllegalStateException("Client is not connected");
        }
        return c;
    }

    private void runConnection(final Connection c) {
        try {
            URI uri = c.options.address;
            String scheme = uri.getScheme();
            int port = uri.getPort();
            if (port < 0) {
                port = "wss".equals(scheme) ? ProtocolConstants.DEFAULT_HTTPS_PORT : ProtocolConstants.DEFAULT_HTTP_PORT;
            }
            Socket raw = new Socket();
            synchronized (lifecycle) {
                if (c.closed) {
                    raw.close();
                    return;
                }
                c.raw = raw;
            }
            raw.connect(new InetSocketAddress(uri.getHost(), port), c.options.connectTimeout);
            raw.setTcpNoDelay(true);
            raw.setKeepAlive(true);
            raw.setSoTimeout(c.options.connectTimeout);
            Socket socket = raw;
            if ("tls".equals(scheme) || "wss".equals(scheme)) {
                SSLSocket ssl = (SSLSocket) c.options.ssl.createSocket(raw, uri.getHost(), port, true);
                SSLParameters parameters = ssl.getSSLParameters();
                parameters.setEndpointIdentificationAlgorithm("HTTPS");
                ssl.setSSLParameters(parameters);
                java.util.List<String> protocols = new java.util.ArrayList<String>();
                for (String protocol : ssl.getSupportedProtocols()) {
                    if (TLS_1_3_PROTOCOL.equals(protocol) || TLS_1_2_PROTOCOL.equals(protocol)) {
                        protocols.add(protocol);
                    }
                }
                if (protocols.isEmpty()) {
                    throw new IOException("TLS 1.2 or newer is required");
                }
                ssl.setEnabledProtocols(protocols.toArray(new String[protocols.size()]));
                ssl.startHandshake();
                socket = ssl;
            }
            c.input = socket.getInputStream();
            c.output = socket.getOutputStream();
            if (c.webSocket) {
                c.ws = new WebSocketConnection(c.input, c.output, c.options.maximumPacket + ProtocolConstants.MAX_PACKET_HEADER_BYTES);
                c.ws.handshake(uri);
            }
            socket.setSoTimeout(NO_READ_TIMEOUT);
            synchronized (lifecycle) {
                if (c.closed) {
                    return;
                }
                c.connected = true;
                postLocked(c, new ClientEvent(ClientEvent.Type.CONNECTED, c.transport, c.id, null, null, "CONNECTED"));
            }
            c.writer = thread("tenio-client-writer-" + c.id,
                    new Runnable() {
                        public void run() {
                            writeStream(c);
                        }
                    }
            );
            while (!c.closed) {
                Message message;
                int wireBytes;
                if (c.webSocket) {
                    byte[] bytes = c.ws.readBinary();
                    if (bytes == null) {
                        break;
                    }
                    message = c.options.codec.decodeDatagram(bytes, bytes.length);
                    wireBytes = bytes.length;
                } else {
                    CountingInputStream input = new CountingInputStream(c.input);
                    message = c.options.codec.read(input);
                    wireBytes = input.count;
                    if (message == null) {
                        break;
                    }
                }
                receivedPackets.incrementAndGet();
                receivedBytes.addAndGet(wireBytes);
                post(c, new ClientEvent(ClientEvent.Type.MESSAGE, c.transport, c.id, message, null, null));
            }
            terminate(c, "REMOTE_CLOSE", null);
        } catch (Exception failure) {
            if (!c.closed) {
                terminate(c, c.connected ? "IO_ERROR" : "CONNECT_FAILED", failure);
            }
        } finally {
            closeSocket(c.raw);
        }
    }

    private void writeStream(Connection c) {
        c.writer = Thread.currentThread();
        try {
            while (!c.closed) {
                byte[] bytes = c.writes.take();
                try {
                    if (c.webSocket) {
                        c.ws.writeBinary(bytes);
                    } else {
                        c.output.write(bytes);
                        c.output.flush();
                    }
                    sentPackets.incrementAndGet();
                    sentBytes.addAndGet(bytes.length);
                } finally {
                    c.writes.written(bytes.length);
                }
            }
        } catch (InterruptedException stop) {
            Thread.currentThread().interrupt();
        } catch (Exception failure) {
            if (!c.closed) {
                terminate(c, "WRITE_ERROR", failure);
            }
        }
    }

    private void readUdp(Connection c, Udp u) {
        byte[] buffer = new byte[Math.min(ProtocolConstants.MAX_UDP_DATAGRAM_BYTES,
                c.options.maximumPacket + ProtocolConstants.MAX_PACKET_HEADER_BYTES + ProtocolConstants.OVERSIZE_PROBE_BYTES)];
        try {
            while (!u.closed && !c.closed) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                u.socket.receive(packet);
                Message message = c.options.codec.decodeDatagram(packet.getData(), packet.getLength());
                receivedPackets.incrementAndGet();
                receivedBytes.addAndGet(packet.getLength());
                post(c, new ClientEvent(ClientEvent.Type.MESSAGE, ClientEvent.Transport.UDP, c.id, message, null, null));
            }
        } catch (Exception failure) {
            if (!u.closed && !c.closed) {
                closeUdp(c, "UDP_READ_ERROR", failure);
            }
        }
    }

    private void writeUdp(Connection c, Udp u) {
        u.writer = Thread.currentThread();
        try {
            while (!u.closed && !c.closed) {
                byte[] bytes = u.writes.take();
                try {
                    u.socket.send(new DatagramPacket(bytes, bytes.length));
                    sentPackets.incrementAndGet();
                    sentBytes.addAndGet(bytes.length);
                } finally {
                    u.writes.written(bytes.length);
                }
            }
        } catch (InterruptedException stop) {
            Thread.currentThread().interrupt();
        } catch (Exception failure) {
            if (!u.closed && !c.closed) {
                closeUdp(c, "UDP_WRITE_ERROR", failure);
            }
        }
    }

    private void closeUdp(Connection c, String reason, Throwable failure) {
        Udp u;
        synchronized (lifecycle) {
            u = c.udp;
            if (u == null || u.closed) {
                return;
            }
            u.closed = true;
            if (u.keepAlive != null) {
                u.keepAlive.close();
            }
            c.udp = null;
            postLocked(c, new ClientEvent(ClientEvent.Type.UDP_CLOSED, ClientEvent.Transport.UDP, c.id, null, failure, reason));
        }
        u.socket.close();
        u.writes.close();
        if (u.writer != null) {
            u.writer.interrupt();
        }
    }

    private void terminate(Connection c, String reason, Throwable failure) {
        synchronized (lifecycle) {
            if (c.closed) {
                return;
            }
            c.closed = true;
            if (c.heartbeat != null) {
                c.heartbeat.close();
            }
            c.writes.close();
            if (failure != null) {
                lastError = failure;
                postLocked(c, new ClientEvent(
                        c.connected ? ClientEvent.Type.ERROR : ClientEvent.Type.CONNECT_FAILED,
                        c.transport,
                        c.id,
                        null,
                        failure,
                        reason)
                );
            }
            postLocked(c, new ClientEvent(ClientEvent.Type.DISCONNECTED, c.transport, c.id, null, failure, reason));
        }
        closeSocket(c.raw);
        if (c.writer != null) {
            c.writer.interrupt();
        }
        closeUdp(c, reason, failure);
    }

    private void post(Connection c, ClientEvent event) {
        synchronized (lifecycle) {
            if (c != null && c.closed && event.getType() == ClientEvent.Type.MESSAGE) {
                return;
            }
            postLocked(c, event);
        }
    }

    private void postLocked(Connection c, ClientEvent event) {
        if (!events.offer(event)) {
            overflows.incrementAndGet();
            IOException failure = new IOException("Event queue overflow: connection aborted; poll events more frequently");
            lastError = failure;
            if (c != null) {
                c.closed = true;
                if (c.heartbeat != null) {
                    c.heartbeat.close();
                }
                c.writes.close();
                closeSocket(c.raw);
                if (c.writer != null) {
                    c.writer.interrupt();
                }
                Udp u = c.udp;
                if (u != null) {
                    u.closed = true;
                    if (u.keepAlive != null) {
                        u.keepAlive.close();
                    }
                    u.socket.close();
                    u.writes.close();
                    if (u.writer != null) {
                        u.writer.interrupt();
                    }
                    c.udp = null;
                }
            }
            events.clear();
            events.offer(new ClientEvent(
                    ClientEvent.Type.ERROR,
                    event.getTransport(),
                    event.getConnectionId(),
                    null,
                    failure,
                    "EVENT_OVERFLOW")
            );
            events.offer(new ClientEvent(
                    ClientEvent.Type.DISCONNECTED,
                    event.getTransport(),
                    event.getConnectionId(),
                    null,
                    failure,
                    "EVENT_OVERFLOW")
            );
        }
    }

    private static final class Connection {

        final long id;
        final ClientOptions options;
        final boolean webSocket;
        final ClientEvent.Transport transport;
        final WriteQueue writes;
        KeepAliveTask heartbeat;
        volatile Socket raw;
        volatile boolean connected, closed;
        volatile Thread writer;
        volatile Udp udp;
        InputStream input;
        OutputStream output;
        WebSocketConnection ws;

        Connection(long id, ClientOptions options) {
            this.id = id;
            this.options = options;
            webSocket = options.address.getScheme().startsWith("ws");
            transport = webSocket ? ClientEvent.Transport.WEB_SOCKET : ClientEvent.Transport.TCP;
            writes = new WriteQueue(options.queueCapacity, options.maximumQueuedBytes);
        }
    }

    private static final class Udp {

        final long id;
        final DatagramSocket socket;
        final WriteQueue writes;
        KeepAliveTask keepAlive;
        volatile boolean closed;
        volatile int convey = UNREGISTERED_CONVEY_ID;
        volatile Thread writer;

        Udp(Connection c, String host, int port, long id) throws IOException {
            this.id = id;
            if (port < 1 || port > ProtocolConstants.MAX_PORT) {
                throw new IllegalArgumentException("UDP port");
            }
            socket = new DatagramSocket();
            try {
                socket.connect(InetAddress.getByName(host), port);
            } catch (Exception failure) {
                socket.close();
                throw new IOException("Cannot open UDP peer", failure);
            }
            writes = new WriteQueue(c.options.queueCapacity, c.options.maximumQueuedBytes);
        }
    }

    private static final class WriteQueue {

        final ArrayBlockingQueue<byte[]> queue;
        final int maximum;
        long bytes;
        boolean closed;

        WriteQueue(int capacity, int maximum) {
            queue = new ArrayBlockingQueue<byte[]>(capacity);
            this.maximum = maximum;
        }

        synchronized boolean offer(byte[] data) {
            if (closed || data.length > maximum - bytes) {
                return false;
            }
            if (!queue.offer(data)) {
                return false;
            }
            bytes += data.length;
            return true;
        }

        byte[] take() throws InterruptedException {
            return queue.take();
        }

        synchronized void written(int n) {
            bytes = Math.max(0, bytes - n);
        }

        synchronized void close() {
            closed = true;
            queue.clear();
            bytes = 0;
        }
    }

    private static final class CountingInputStream extends FilterInputStream {

        int count;

        CountingInputStream(InputStream in) {
            super(in);
        }

        public int read() throws IOException {
            int n = in.read();
            if (n >= 0) {
                count++;
            }
            return n;
        }

        public int read(byte[] bytes, int offset, int length) throws IOException {
            int n = in.read(bytes, offset, length);
            if (n > 0) {
                count += n;
            }
            return n;
        }
    }

    private final class KeepAliveTask implements Closeable {

        private final Connection connection;
        private final Udp udp;
        private final long interval;
        private final KeepAlivePayload payload;
        private final ScheduledExecutorService executor;
        private boolean reportedFailure;
        private volatile boolean closed;

        KeepAliveTask(Connection connection, Udp udp, long interval, KeepAlivePayload payload) {
            if (interval < 1 || payload == null) {
                throw new IllegalArgumentException("Keepalive interval and payload");
            }
            this.connection = connection;
            this.udp = udp;
            this.interval = interval;
            this.payload = payload;
            executor = Executors.newSingleThreadScheduledExecutor(new ThreadFactory() {
                public Thread newThread(Runnable work) {
                    Thread t = new Thread(work,
                            "tenio-client-"
                                    + (KeepAliveTask.this.udp == null ? "heartbeat" : "udp-keepalive")
                                    + "-"
                                    + KeepAliveTask.this.connection.id
                    );
                    t.setDaemon(true);
                    return t;
                }
            });
        }

        void start(boolean immediate) {
            executor.scheduleWithFixedDelay(
                    new Runnable() {
                        public void run() {
                            attempt();
                        }
                    },
                    immediate ? 0 : interval,
                    interval,
                    TimeUnit.MILLISECONDS
            );
        }

        private void attempt() {
            if (closed || connection.closed || (udp != null && udp.closed)) {
                close();
                return;
            }
            try {
                Object data = payload.create();
                if (data == null || closed || connection.closed || (udp != null && udp.closed)) {
                    return;
                }
                if (udp == null) {
                    enqueue(connection, data, connection.options.format);
                } else {
                    enqueueUdp(connection, udp, new DataMap().putInteger("u", udp.convey).put("d", data));
                }
                reportedFailure = false;
            } catch (Exception failure) {
                if (closed || connection.closed || (udp != null && udp.closed)) {
                    return;
                }
                if (udp == null) {
                    terminate(connection, "HEARTBEAT_ERROR", failure);
                } else {
                    lastError = failure;
                    if (!reportedFailure) {
                        reportedFailure = true;
                        post(connection, new ClientEvent(
                                ClientEvent.Type.ERROR,
                                ClientEvent.Transport.UDP,
                                connection.id,
                                null,
                                failure,
                                "UDP_KEEPALIVE_ERROR")
                        );
                    }
                }
            }
        }

        public void close() {
            closed = true;
            executor.shutdownNow();
        }
    }
}
