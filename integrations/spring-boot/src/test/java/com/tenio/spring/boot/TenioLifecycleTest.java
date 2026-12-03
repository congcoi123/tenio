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

package com.tenio.spring.boot;

import com.tenio.common.data.DataCollection;
import com.tenio.core.command.client.AbstractClientCommandHandler;
import com.tenio.core.command.system.AbstractSystemCommandHandler;
import com.tenio.core.command.system.SystemCommandManager;
import com.tenio.core.entity.Player;
import com.tenio.core.entity.implement.DefaultPlayer;
import com.tenio.core.handler.event.EventServerInitialization;
import com.tenio.core.server.ServerImpl;
import com.tenio.spring.boot.annotation.ClientCommand;
import com.tenio.spring.boot.annotation.EventHandler;
import com.tenio.spring.boot.annotation.SystemCommand;
import com.tenio.spring.fixture.RegistrationFixtures.ApplicationPackage;
import com.tenio.spring.fixture.RegistrationFixtures.CoreCommand;
import com.tenio.spring.fixture.RegistrationFixtures.CoreObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.ApplicationContextException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.MapPropertySource;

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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TenioLifecycleTest {

    @Test
    void preservesSystemCommandMetadata() {
        var manager = new SystemCommandManager(new SpringComponentAnnotations());
        try {
            var command = new CheckCommand();
            manager.registerCommand("check", command);
            assertEquals("check", command.getLabel());
            assertEquals("Checks status", command.getDescription());
            assertEquals(List.of("status"), List.of(command.getUsage()));
            assertTrue(command.isRunningBackground());
        } finally {
            manager.shutdown();
        }
    }

    @Test
    void disabledByDefault() {
        try (var context = new AnnotationConfigApplicationContext()) {
            registerApplication(context, new ArrayList<>());
            context.refresh();
            assertTrue(context.getBeansOfType(TenioLifecycle.class).isEmpty());
        }
    }

    @Test
    void rejectsMissingExplicitConfiguration(@TempDir Path directory) {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of("tenio.enabled", "true", "tenio.config", directory.resolve("missing.xml").toString())));
            registerApplication(context, new ArrayList<>());
            var failure = assertThrows(ApplicationContextException.class, context::refresh);
            assertTrue(failure.getCause().getMessage().contains("missing.xml"));
        }
    }

    @Test
    void rejectsUnmanagedDirectCoreAnnotationsBeforeStartup() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("unmanaged-command");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test",
                    Map.of("tenio.enabled", "true")));
            registerApplication(context, new ArrayList<>());
            context.register(ApplicationPackage.class);

            var failure = assertThrows(ApplicationContextException.class, context::refresh);
            var message = failure.getMostSpecificCause().getMessage();
            assertTrue(message.contains(CoreObserver.class.getName() + " uses "
                    + "com.tenio.core.bootstrap.annotation.EventHandler"), message);
            assertTrue(message.contains("Use com.tenio.spring.boot.annotation.EventHandler"), message);
            assertTrue(message.contains(CoreCommand.class.getName() + " uses "
                    + "com.tenio.core.bootstrap.annotation.ClientCommand"), message);
            assertTrue(message.contains("Use com.tenio.spring.boot.annotation.ClientCommand"), message);
        }
    }

    @Test
    void validatesAdditionalPackagesAndRespectsSpringProfiles() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of(
                    "tenio.enabled", "true", "tenio.validation-packages", CoreObserver.class.getPackageName())));
            registerApplication(context, new ArrayList<>());

            var failure = assertThrows(ApplicationContextException.class, context::refresh);
            var message = failure.getMostSpecificCause().getMessage();
            assertTrue(message.contains(CoreObserver.class.getName()), message);
            assertFalse(message.contains(CoreCommand.class.getName()), message);
        }
    }

    @Test
    void dispatchesEventsToComposedAndExplicitSpringBeans(@TempDir Path directory) throws Exception {
        int port;
        try (var socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        var xml = directory.resolve("server.xml");
        try (var stream = getClass().getResourceAsStream("/configuration.tenio.xml")) {
            Files.writeString(xml, new String(stream.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("8032", Integer.toString(port)).replace("0.0.0.0", "127.0.0.1"));
        }
        var events = new ArrayList<String>();
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test",
                    Map.of("tenio.enabled", "true", "tenio.config", xml.toString())));
            registerApplication(context, events);
            context.register(ApplicationPackage.class);
            context.registerBean(CoreObserver.class, () -> new CoreObserver(events));
            context.refresh();
            assertTrue(context.getBean(TenioLifecycle.class).isRunning());
            assertEquals(List.of("started"), events);
            var commands = ServerImpl.getInstance().getClientCommandManager();
            assertEquals("42 | Ready | Marks a player ready", commands.describeCommand((short) 42, true));
            assertTrue(commands.hasLimits());
            assertFalse(commands.getHandlers().containsKey((short) 43));
            commands.invoke((short) 42, DefaultPlayer.newInstance("tester"), null);
            try (var socket = new Socket("127.0.0.1", port)) {
                assertFalse(socket.isClosed());
            }
        }
        assertEquals(List.of("started", "ready", "stopped"), events);
    }

    private void registerApplication(AnnotationConfigApplicationContext context, List<String> events) {
        context.register(Application.class);
        context.registerBean(Events.class, () -> new Events(events));
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @ComponentScan(basePackageClasses = TenioLifecycleTest.class)
    static class Application {
    }

    private record Events(List<String> values) {
    }

    @EventHandler(profile = "default")
    public static final class Observer implements EventServerInitialization {

        private final Events events;

        Observer(Events events) {
            this.events = events;
        }

        @Override
        public void onServerInitialization(String serverName) {
            events.values.add("started");
        }
    }

    @ClientCommand(value = 42, name = "Ready", description = "Marks a player ready",
            profile = "default", requestsPerSecond = 2, burst = 3)
    public static final class ReadyCommand extends AbstractClientCommandHandler<Player, DataCollection> {
        private final Events events;

        ReadyCommand(Events events) {
            this.events = events;
        }

        @Override
        public void execute(Player player, DataCollection message) {
            events.values.add("ready");
        }
    }

    @ClientCommand(value = 43, profile = "inactive")
    public static final class InactiveCommand extends AbstractClientCommandHandler<Player, DataCollection> {

        @Override
        public void execute(Player player, DataCollection message) {
            throw new AssertionError("Inactive command must not execute");
        }
    }

    @SystemCommand(label = "check", usage = "status", description = "Checks status",
            isBackgroundRunning = true, profile = "monitor")
    public static final class CheckCommand extends AbstractSystemCommandHandler {

        @Override
        public void execute(List<String> arguments) {
        }
    }
}
