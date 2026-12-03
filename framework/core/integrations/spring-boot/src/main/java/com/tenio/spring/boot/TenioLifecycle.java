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

import com.tenio.core.ApplicationLauncher;
import com.tenio.core.bootstrap.Bootstrapper;
import com.tenio.core.bootstrap.annotation.Bootstrap;
import com.tenio.core.bootstrap.injector.ComponentAnnotations;
import com.tenio.core.bootstrap.injector.Injector;
import com.tenio.core.configuration.constant.CoreConstant;
import com.tenio.core.server.Server;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.ClassUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Starts TenIO after application beans are ready and stops it when the context closes.
 */
final class TenioLifecycle implements SmartLifecycle {

    private final ConfigurableApplicationContext context;
    private volatile Server server;

    TenioLifecycle(ConfigurableApplicationContext context) {
        this.context = context;
    }

    @Override
    public synchronized void start() {
        if (server != null) {
            return;
        }
        var path = context.getEnvironment().getProperty("tenio.config");
        if (path != null && !Files.isRegularFile(Path.of(path))) {
            throw new IllegalArgumentException("TenIO configuration file does not exist: " + path);
        }
        try {
            var beans = applicationBeans();
            validateApplicationBeans(beans.keySet());
            var types = frameworkTypes();
            types.addAll(beans.keySet());
            var bootstrap = new Bootstrapper(new Injector(types, beans, new SpringComponentAnnotations()));
            server = ApplicationLauncher.startEmbedded(EntryPoint.class,
                    path == null ? null : new String[]{path}, bootstrap);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not start TenIO", exception);
        }
    }

    private Map<Class<?>, Object> applicationBeans() {
        var beans = new HashMap<Class<?>, Object>();
        for (var annotation : ComponentAnnotations.TYPES) {
            for (var name : context.getBeanFactory().getBeanNamesForAnnotation(annotation)) {
                if (!context.isSingleton(name)) {
                    throw new IllegalArgumentException("TenIO requires a singleton bean: " + name);
                }
                var bean = context.getBean(name);
                if (AopUtils.isAopProxy(bean)) {
                    throw new IllegalArgumentException("Apply Spring advice to a service used by " + name);
                }
                var previous = beans.putIfAbsent(bean.getClass(), bean);
                if (previous != null && previous != bean) {
                    throw new IllegalArgumentException("Multiple TenIO beans of type " + bean.getClass());
                }
            }
        }
        return beans;
    }

    private void validateApplicationBeans(Set<Class<?>> beanTypes) {
        var packages = new HashSet<String>();
        if (AutoConfigurationPackages.has(context.getBeanFactory())) {
            packages.addAll(AutoConfigurationPackages.get(context.getBeanFactory()));
        }
        packages.addAll(Binder.get(context.getEnvironment())
                .bind("tenio.validation-packages", Bindable.listOf(String.class)).orElse(List.of()));
        packages.removeIf(String::isBlank);
        var beanClassNames = new HashSet<String>();
        for (var beanType : beanTypes) {
            beanClassNames.add(beanType.getName());
        }

        var scanner = new ClassPathScanningCandidateComponentProvider(false, context.getEnvironment());
        scanner.setResourceLoader(context);
        for (var annotation : ComponentAnnotations.TYPES) {
            scanner.addIncludeFilter((reader, factory) -> reader.getAnnotationMetadata().hasAnnotation(
                    annotation.getName()));
        }
        var missing = new TreeSet<String>();
        for (var basePackage : packages) {
            for (var candidate : scanner.findCandidateComponents(basePackage)) {
                if (candidate instanceof AnnotatedBeanDefinition definition
                        && !beanClassNames.contains(definition.getBeanClassName())) {
                    for (var annotation : ComponentAnnotations.TYPES) {
                        if (definition.getMetadata().hasAnnotation(annotation.getName())) {
                            missing.add(definition.getBeanClassName() + " uses " + annotation.getName()
                                    + ". Use com.tenio.spring.boot.annotation." + annotation.getSimpleName()
                                    + " or register the class as a Spring bean.");
                        }
                    }
                }
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("TenIO components are missing Spring bean registration:\n"
                    + String.join("\n", missing));
        }
    }

    private Set<Class<?>> frameworkTypes() throws ClassNotFoundException {
        var scanner = new ClassPathScanningCandidateComponentProvider(false, context.getEnvironment());
        scanner.setResourceLoader(context);
        for (var annotation : ComponentAnnotations.TYPES) {
            scanner.addIncludeFilter(new AnnotationTypeFilter(annotation));
        }
        var types = new HashSet<Class<?>>();
        for (var name : List.of(CoreConstant.DEFAULT_BOOTSTRAP_PACKAGE, CoreConstant.DEFAULT_EVENT_PACKAGE,
                CoreConstant.DEFAULT_COMMAND_PACKAGE, CoreConstant.DEFAULT_SCHEDULER_PACKAGE,
                CoreConstant.DEFAULT_REST_CONTROLLER_PACKAGE)) {
            for (var definition : scanner.findCandidateComponents(name)) {
                types.add(ClassUtils.forName(definition.getBeanClassName(), context.getClassLoader()));
            }
        }
        return types;
    }

    @Override
    public synchronized void stop() {
        if (server != null) {
            try {
                server.shutdown();
            } finally {
                server = null;
            }
        }
    }

    @Override
    public boolean isRunning() {
        return server != null;
    }

    @Bootstrap
    private static final class EntryPoint {
    }
}
