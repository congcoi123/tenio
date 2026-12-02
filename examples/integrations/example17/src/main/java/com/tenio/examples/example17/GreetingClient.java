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

package com.tenio.examples.example17;

import com.tenio.client.ClientEvent;
import com.tenio.client.ClientOptions;
import com.tenio.client.TenioClient;
import com.tenio.client.codec.WireFormat;
import com.tenio.client.data.DataMap;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayDeque;

/**
 * Sends the greeting command over TCP with the TenIO Java SDK.
 */
public final class GreetingClient {

    private static final String DEFAULT_ADDRESS = "tcp://127.0.0.1:8034";
    private static final Duration RESPONSE_TIMEOUT = Duration.ofSeconds(5);
    private static final long EVENT_POLL_MILLIS = 10;
    private static final int EVENT_BATCH_SIZE = 16;

    private GreetingClient() {
    }

    /**
     * Logs in, requests a greeting, and prints the reply.
     *
     * @param args player name and optional TCP URL
     * @throws IOException          if a network operation fails
     * @throws InterruptedException if waiting for a reply is interrupted
     */
    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length < 1 || args.length > 2) {
            throw new IllegalArgumentException("Usage: GreetingClient <player-name> [tcp://host:port]");
        }
        var address = args.length == 2 ? args[1] : DEFAULT_ADDRESS;
        var events = new ArrayDeque<ClientEvent>();
        try (var client = new TenioClient()) {
            client.addEventListener(ClientEvent.Type.CONNECTED, events::add);
            client.addEventListener(ClientEvent.Type.CONNECT_FAILED, events::add);
            client.addEventListener(ClientEvent.Type.DISCONNECTED, events::add);
            client.addEventListener(ClientEvent.Type.MESSAGE, events::add);
            client.connect(ClientOptions.Builder.newInstance(address).setWireFormat(WireFormat.ZERO).build());
            try {
                await(client, events, ClientEvent.Type.CONNECTED);
            } catch (IOException exception) {
                throw new IOException("Could not connect to " + address, exception);
            }
            if (!client.send(new DataMap().putString("name", args[0]))) {
                throw new IOException("Could not send login");
            }
            var welcome = await(client, events, ClientEvent.Type.MESSAGE).getMessage().getMap();
            if (!"welcome".equals(welcome.getString("kind"))) {
                throw new IOException("Login was not confirmed");
            }
            if (!client.sendCommand(GreetingNetwork.GREET, new DataMap())) {
                throw new IOException("Could not request a greeting");
            }
            var result = await(client, events, ClientEvent.Type.MESSAGE).getMessage().getMap();
            if (!"greeting".equals(result.getString("kind"))) {
                throw new IOException("Unexpected response: " + result.getString("kind"));
            }
            System.out.println(result.getString("message"));
        }
    }

    private static ClientEvent await(TenioClient client, ArrayDeque<ClientEvent> events, ClientEvent.Type expected)
            throws IOException, InterruptedException {
        long deadline = System.nanoTime() + RESPONSE_TIMEOUT.toNanos();
        while (System.nanoTime() - deadline < 0) {
            client.pollEvents(EVENT_BATCH_SIZE);
            var event = events.poll();
            if (event != null) {
                if (event.getType() == expected) {
                    return event;
                }
                throw new IOException("Expected " + expected + ", got " + event.getType(), event.getError());
            }
            Thread.sleep(EVENT_POLL_MILLIS);
        }
        throw new IOException("Timed out waiting for " + expected);
    }
}
