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

package com.tenio.client.tools;

import com.tenio.client.ClientEvent;
import com.tenio.client.ClientListener;
import com.tenio.client.TenioClient;
import com.tenio.client.util.DebugText;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Standalone console debugger. The main thread pumps explicitly registered events.
 */
public final class ConsoleClient {

    private static final int EVENT_POLL_INTERVAL_MILLIS = 5;

    private ConsoleClient() {
    }

    /**
     * Starts the documented console, desktop or finite showcase entry point. Network event listeners
     * are registered explicitly and no annotation scanning is performed.
     *
     * @param args command-line arguments described in the README; use an empty array for defaults
     * @throws Exception if command arguments, protocol checks or the walkthrough fail
     */
    public static void main(String[] args) throws Exception {
        final TenioClient client = new TenioClient();
        final ToolCommands commands = new ToolCommands(client);
        final AtomicBoolean running = new AtomicBoolean(true);
        final ExecutorService worker = Executors.newSingleThreadExecutor(
                new ThreadFactory() {
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, "tenio-console-commands");
                        t.setDaemon(true);
                        return t;
                    }
                }
        );
        for (ClientEvent.Type type : ClientEvent.Type.values()) {
            client.addEventListener(
                    type, new ClientListener() {
                        public void onEvent(ClientEvent e) {
                            System.out.println(e
                                    + (e.getMessage() == null
                                    ? ""
                                    : " " + DebugText.format(e.getMessage().getData()))
                            );
                        }
                    });
        }
        System.out.println("TenIO Java Client — enter help or quit");
        System.out.println(ToolCommands.help());
        Thread input = new Thread(
                new Runnable() {
                    public void run() {
                        try {
                            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
                            String line;
                            while (running.get() && (line = reader.readLine()) != null) {
                                final String command = line;
                                if ("quit".equals(command.trim())) {
                                    running.set(false);
                                    break;
                                }
                                worker.execute(new Runnable() {
                                    public void run() {
                                        try {
                                            System.out.println(commands.execute(command));
                                        } catch (Exception e) {
                                            System.out.println("Command failed: "
                                                    + e.getClass().getSimpleName()
                                                    + " (check types and connection state)"
                                            );
                                        }
                                    }
                                });
                            }
                        } catch (IOException e) {
                            System.err.println("Console input closed");
                        } finally {
                            running.set(false);
                        }
                    }
                },
                "tenio-console-input");
        input.setDaemon(true);
        input.start();
        try {
            while (running.get()) {
                client.pollEvents(ToolDefaults.EVENT_POLL_BATCH_SIZE);
                Thread.sleep(EVENT_POLL_INTERVAL_MILLIS);
            }
        } finally {
            client.close();
            worker.shutdownNow();
        }
    }
}
