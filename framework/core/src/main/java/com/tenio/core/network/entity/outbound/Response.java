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

package com.tenio.core.network.entity.outbound;

import com.tenio.common.data.DataCollection;
import com.tenio.common.data.DataType;
import com.tenio.core.entity.Player;
import com.tenio.core.network.entity.outbound.packet.DeliveryOptions;
import com.tenio.core.network.entity.session.Session;

import java.util.Collection;

/**
 * The response is created when the server wants to send a message to client side.
 */
public interface Response {

    /**
     * Retrieves the content which is carried by the response.
     *
     * @return an instance of {@link DataCollection}
     */
    DataCollection getContent();

    /**
     * Sets content for the response. This will automatically detect its data type.
     *
     * @param content an instance of {@link DataCollection}
     * @return the pointer of response
     * @see DataType
     * @since 0.6.7
     */
    Response setContent(DataCollection content);

    /**
     * Retrieves the data type.
     *
     * @return the {@link DataType}
     * @since 0.6.7
     */
    DataType getDataType();

    /**
     * Retrieves a collection of recipient players.
     *
     * @return a collection of recipient {@link Player}s
     * @see Collection
     */
    Collection<Player> getRecipientPlayers();

    /**
     * Sets a collection of recipient players.
     *
     * @param players a collection of recipient {@link Player}s
     * @return the pointer of this instance
     * @see Collection
     */
    Response setRecipientPlayers(Collection<Player> players);

    /**
     * Retrieves a collection of non session recipient players.
     *
     * @return a collection of recipient {@link Player}s
     * @see Collection
     */
    Collection<Player> getNonSessionRecipientPlayers();

    /**
     * Retrieves a collection of recipient socket sessions.
     *
     * @return a collection of recipient {@link Session}s
     * @see Collection
     */
    Collection<Session> getRecipientSocketSessions();

    /**
     * Retrieves a collection of recipient socket sessions which receives packets by datagram channel.
     *
     * @return a collection of recipient {@link Session}s which receives packets by datagram channel
     * @see Collection
     */
    Collection<Session> getRecipientDatagramSessions();

    /**
     * Retrieves a collection of recipient WebSocket sessions.
     *
     * @return a collection of recipient WebSocket {@link Session}s
     * @see Collection
     */
    Collection<Session> getRecipientWebSocketSessions();

    /**
     * Sets a recipient player.
     *
     * @param player a recipient {@link Player}
     * @return the pointer of this instance
     */
    Response setRecipientPlayer(Player player);

    /**
     * Sets a collection of recipient sessions.
     *
     * @param sessions a collection of recipient {@link Session}s
     * @return the pointer of this instance
     * @see Collection
     */
    Response setRecipientSessions(Collection<Session> sessions);

    /**
     * Sets a recipient session.
     *
     * @param session a recipient {@link Session}
     * @return the pointer of this instance
     */
    Response setRecipientSession(Session session);

    /**
     * Prefers the Datagram channel when available, otherwise uses the recipient's main transport.
     * This selects a transport; it does not change congestion admission or queue ordering.
     * WebSocket recipients continue to use WebSocket.
     *
     * @return the pointer of response
     */
    Response prioritizedUdp();

    /**
     * Sends packets only through the Datagram channel.
     * <p>
     * Recipients without an available Datagram channel are ignored. This method does not fall
     * back to TCP or WebSocket.
     *
     * @return the pointer of response
     */
    Response onlyUdp();

    /**
     * Allows the sending content to be encrypted.
     *
     * @return the pointer of response
     */
    Response encrypted();

    /**
     * Determines whether the response's content needs to be encrypted.
     *
     * @return {@code true} if the response's content is encrypted, otherwise returns {@code false}
     */
    boolean needsEncrypted();

    /**
     * Selects queued-message mode, replacement key and lifetime before write(). Queue admission is
     * determined separately by the outbound queue policy. Never use replaceable/best-effort for
     * results or transactions that must be retained. This method stores options without starting
     * a TTL; packet deadlines are created during {@link #write()} or {@link #writeThenClose()}.
     *
     * @param options explicit queued-message behavior
     * @return this response
     */
    Response delivery(DeliveryOptions options);

    /**
     * @return queued-message behavior, or null for basic FIFO without expiry or replacement
     */
    DeliveryOptions getDeliveryOptions();

    /**
     * Writes down the content data to sessions for sending to client sides.
     */
    void write();

    /**
     * Writes the final response and closes its TCP/WebSocket recipients after the write completes.
     * If the final response cannot be admitted or written, those recipients are closed without
     * waiting for the unsent packet. Unexpected synchronous failures still propagate to the caller.
     *
     * @since 0.5.0
     */
    void writeThenClose();
}
