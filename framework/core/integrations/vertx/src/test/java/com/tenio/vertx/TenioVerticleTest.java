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

package com.tenio.vertx;

import com.tenio.core.bootstrap.annotation.EventHandler;
import com.tenio.core.handler.event.EventServerInitialization;
import com.tenio.core.handler.event.EventServerTeardown;
import io.vertx.core.Context;
import io.vertx.core.Vertx;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TenioVerticleTest {

    @Test
    void startupAndShutdownRunOnWorkerThreads(@TempDir Path temp) throws Exception {
        int port;
        try (var socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        var config = temp.resolve("tenio.xml");
        try (var stream = getClass().getResourceAsStream("/configuration.tenio.xml")) {
            Files.writeString(config, new String(stream.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("8032", Integer.toString(port)).replace("0.0.0.0", "127.0.0.1"));
        }

        var observer = new Observer();
        var vertx = Vertx.vertx();
        try {
            var deployment = vertx.deployVerticle(new TenioVerticle(config.toString(), List.of(observer)))
                    .toCompletionStage().toCompletableFuture().get(15, TimeUnit.SECONDS);
            try (var socket = new Socket("127.0.0.1", port)) {
                assertEquals(port, socket.getPort());
                assertTrue(observer.startedOnWorker.get());
            }
            vertx.undeploy(deployment).toCompletionStage().toCompletableFuture().get(15, TimeUnit.SECONDS);
            assertTrue(observer.stoppedOnWorker.get());
        } finally {
            vertx.close().toCompletionStage().toCompletableFuture().get(15, TimeUnit.SECONDS);
        }
    }

    @EventHandler
    public static final class Observer implements EventServerInitialization, EventServerTeardown {

        private final AtomicBoolean startedOnWorker = new AtomicBoolean();
        private final AtomicBoolean stoppedOnWorker = new AtomicBoolean();

        @Override
        public void onServerInitialization(String serverName) {
            startedOnWorker.set(Context.isOnWorkerThread());
        }

        @Override
        public void onServerTeardown(String serverName) {
            stoppedOnWorker.set(Context.isOnWorkerThread());
        }
    }
}
