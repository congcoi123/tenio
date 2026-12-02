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

package com.tenio.examples.example15;

import com.tenio.client.ClientEvent;
import com.tenio.client.ClientOptions;
import com.tenio.client.TenioClient;
import com.tenio.client.codec.WireFormat;
import com.tenio.client.data.DataMap;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayDeque;

/**
 * Submits one score over TenIO TCP using the standalone Java SDK.
 */
public final class ScoreClient {

    private static final Duration RESPONSE_TIMEOUT = Duration.ofSeconds(5);
    private static final long EVENT_POLL_MILLIS = 10;
    private static final int EVENT_BATCH_SIZE = 16;

    private ScoreClient() {
    }

    /**
     * Logs in, submits a score, and prints the persisted entry ID.
     *
     * @param args player name, points, and optional TCP URL
     * @throws IOException          if a network operation fails
     * @throws InterruptedException if waiting for a reply is interrupted
     */
    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length < 2 || args.length > 3) {
            throw new IllegalArgumentException("Usage: ScoreClient <player-name> <points> [tcp://host:port]");
        }
        var address = args.length == 3 ? args[2] : "tcp://127.0.0.1:8032";
        int points = Integer.parseInt(args[1]);
        var events = new ArrayDeque<ClientEvent>();
        try (var client = new TenioClient()) {
            client.addEventListener(ClientEvent.Type.CONNECTED, events::add);
            client.addEventListener(ClientEvent.Type.CONNECT_FAILED, events::add);
            client.addEventListener(ClientEvent.Type.DISCONNECTED, events::add);
            client.addEventListener(ClientEvent.Type.MESSAGE, events::add);
            client.connect(ClientOptions.Builder.newInstance(address).setWireFormat(WireFormat.ZERO).build());
            await(client, events, ClientEvent.Type.CONNECTED);
            if (!client.send(new DataMap().putString("name", args[0]))) {
                throw new IOException("Could not send login");
            }
            var welcome = await(client, events, ClientEvent.Type.MESSAGE).getMessage().getMap();
            if (!"welcome".equals(welcome.getString("kind"))) {
                throw new IOException("Login was not confirmed");
            }
            if (!client.sendCommand(LeaderboardNetwork.SUBMIT_SCORE, new DataMap().putInteger("points", points))) {
                throw new IOException("Could not send score");
            }
            var result = await(client, events, ClientEvent.Type.MESSAGE).getMessage().getMap();
            if (!"score-saved".equals(result.getString("kind"))) {
                throw new IOException("Score rejected: " + result.getString("message"));
            }
            System.out.printf("Saved score %d with %d points%n", result.getLong("id"), result.getInteger("points"));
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
