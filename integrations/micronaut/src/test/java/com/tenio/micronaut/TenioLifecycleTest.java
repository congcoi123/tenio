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

package com.tenio.micronaut;

import com.tenio.common.data.DataCollection;
import com.tenio.core.bootstrap.annotation.ClientCommand;
import com.tenio.core.bootstrap.annotation.EventHandler;
import com.tenio.core.command.client.AbstractClientCommandHandler;
import com.tenio.core.entity.Player;
import com.tenio.core.handler.event.EventServerInitialization;
import com.tenio.core.handler.event.EventServerTeardown;
import com.tenio.core.server.ServerImpl;
import io.micronaut.context.ApplicationContext;
import io.micronaut.context.annotation.Requires;
import jakarta.annotation.PreDestroy;
import jakarta.inject.Singleton;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class TenioLifecycleTest {

    @Test
    void leavesTenioDisabledByDefault() {
        try (var context = ApplicationContext.run()) {
            assertFalse(context.containsBean(TenioLifecycle.class));
        }
    }

    @Test
    void dispatchesToMicronautBeanAndShutsDownBeforeDestroyingBeans(@TempDir Path temp) throws Exception {
        int port;
        try (var socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        var config = temp.resolve("tenio.xml");
        try (var stream = getClass().getResourceAsStream("/configuration.tenio.xml")) {
            Files.writeString(config, new String(stream.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("8032", Integer.toString(port)).replace("0.0.0.0", "127.0.0.1"));
        }

        TestService service;
        try (var context = ApplicationContext.run(Map.of("tenio.enabled", true, "tenio.config", config.toString(), "tenio.test-fixtures", true))) {
            service = context.getBean(TestService.class);
            var commands = ServerImpl.getInstance().getClientCommandManager();
            assertSame(context.getBean(TestCommand.class), commands.getHandlers().get((short) 42));
            assertEquals(List.of("started"), service.events);
            commands.invoke((short) 42, null, null);
            try (var socket = new Socket("127.0.0.1", port)) {
                assertEquals(port, socket.getPort());
            }
        }
        assertEquals(List.of("started", "command", "stopped", "destroyed"), service.events);
    }

    @Singleton
    @Requires(property = "tenio.test-fixtures", value = "true")
    static final class TestService {

        private final List<String> events = new ArrayList<>();

        @PreDestroy
        void destroy() {
            events.add("destroyed");
        }
    }

    @Singleton
    @Requires(property = "tenio.test-fixtures", value = "true")
    @ClientCommand(42)
    static final class TestCommand extends AbstractClientCommandHandler<Player, DataCollection> {

        private final TestService service;

        TestCommand(TestService service) {
            this.service = service;
        }

        @Override
        public void execute(Player player, DataCollection data) {
            service.events.add("command");
        }
    }

    @Singleton
    @Requires(property = "tenio.test-fixtures", value = "true")
    @EventHandler
    static final class TestObserver implements EventServerInitialization, EventServerTeardown {

        private final TestService service;

        TestObserver(TestService service) {
            this.service = service;
        }

        @Override
        public void onServerInitialization(String serverName) {
            service.events.add("started");
        }

        @Override
        public void onServerTeardown(String serverName) {
            service.events.add("stopped");
        }
    }
}
