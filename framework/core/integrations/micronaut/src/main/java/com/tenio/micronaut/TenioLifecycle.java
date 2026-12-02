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

import com.tenio.common.utility.ClassLoaderUtility;
import com.tenio.core.ApplicationLauncher;
import com.tenio.core.bootstrap.Bootstrapper;
import com.tenio.core.bootstrap.annotation.Bootstrap;
import com.tenio.core.bootstrap.injector.ComponentAnnotations;
import com.tenio.core.bootstrap.injector.Injector;
import com.tenio.core.configuration.constant.CoreConstant;
import com.tenio.core.server.Server;
import io.micronaut.context.ApplicationContext;
import io.micronaut.context.annotation.Requires;
import io.micronaut.context.event.ShutdownEvent;
import io.micronaut.context.event.StartupEvent;
import io.micronaut.inject.ProxyBeanDefinition;
import io.micronaut.runtime.event.annotation.EventListener;
import jakarta.inject.Singleton;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Starts and stops an embedded TenIO server with the Micronaut application context.
 */
@Singleton
@Requires(property = "tenio.enabled", value = "true")
final class TenioLifecycle {

    private static final Set<String> FRAMEWORK_PACKAGES = Set.of(
            CoreConstant.DEFAULT_BOOTSTRAP_PACKAGE,
            CoreConstant.DEFAULT_EVENT_PACKAGE,
            CoreConstant.DEFAULT_COMMAND_PACKAGE,
            CoreConstant.DEFAULT_SCHEDULER_PACKAGE,
            CoreConstant.DEFAULT_REST_CONTROLLER_PACKAGE
    );

    private final ApplicationContext context;
    private Server server;

    TenioLifecycle(ApplicationContext context) {
        this.context = context;
    }

    @EventListener
    synchronized void onStartup(StartupEvent event) {
        if (server != null) {
            return;
        }
        var config = context.getProperty("tenio.config", String.class).orElse(null);
        if (config != null && !Files.isRegularFile(Path.of(config))) {
            throw new IllegalArgumentException("TenIO configuration file does not exist: " + config);
        }

        try {
            var beans = applicationBeans();
            var types = ClassLoaderUtility.getClasses(FRAMEWORK_PACKAGES);
            types.addAll(beans.keySet());
            var bootstrap = new Bootstrapper(new Injector(types, beans));
            server = ApplicationLauncher.startEmbedded(EntryPoint.class, config == null ? null : new String[]{config}, bootstrap);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not start TenIO", exception);
        }
    }

    private Map<Class<?>, Object> applicationBeans() {
        var beans = new HashMap<Class<?>, Object>();
        for (var definition : context.getAllBeanDefinitions()) {
            var type = definition.getBeanType();
            if (ComponentAnnotations.TYPES.stream().noneMatch(type::isAnnotationPresent)) {
                continue;
            }
            if (!definition.isSingleton()) {
                throw new IllegalArgumentException("TenIO requires a singleton bean: " + type.getName());
            }
            if (definition instanceof ProxyBeanDefinition<?>) {
                throw new IllegalArgumentException("Use a concrete TenIO bean and apply advice to its services: " + type.getName());
            }
            var bean = context.getBean(definition);
            if (bean.getClass() != type) {
                throw new IllegalArgumentException("Declare the concrete TenIO bean type: " + type.getName());
            }
            var previous = beans.putIfAbsent(type, bean);
            if (previous != null && previous != bean) {
                throw new IllegalArgumentException("Multiple TenIO beans of type " + type.getName());
            }
        }
        return beans;
    }

    @EventListener
    synchronized void onShutdown(ShutdownEvent event) {
        if (server != null) {
            try {
                server.shutdown();
            } finally {
                server = null;
            }
        }
    }

    @Bootstrap
    private static final class EntryPoint {
    }
}
