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

package com.tenio.core;

import com.tenio.common.logger.LoggerBootstrap;
import com.tenio.common.logger.SystemLogger;
import com.tenio.common.utility.ClassLoaderUtility;
import com.tenio.core.bootstrap.Bootstrapper;
import com.tenio.core.bootstrap.annotation.Bootstrap;
import com.tenio.core.bootstrap.injector.Injector;
import com.tenio.core.configuration.ConfigurationSource;
import com.tenio.core.configuration.constant.CoreConstant;
import com.tenio.core.configuration.constant.Trademark;
import com.tenio.core.monitoring.system.SystemInfo;
import com.tenio.core.monitoring.system.SystemMonitoring;
import com.tenio.core.server.Server;
import com.tenio.core.server.ServerImpl;
import org.apache.logging.log4j.core.tools.picocli.CommandLine;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The main entry point for launching the game server application. This class handles the
 * initialization and startup of the server, including configuration loading, system monitoring
 * setup, and server instance creation.
 *
 * <p>Key features:
 *
 * <ul>
 *   <li>Command-line argument parsing
 *   <li>Configuration file loading
 *   <li>System monitoring initialization
 *   <li>Server instance creation and startup
 *   <li>Logging system configuration
 * </ul>
 *
 * <p>Command-line options:
 *
 * <ul>
 *   <li>The first parameter: Path to the configuration file (default: configuration.xml)
 * </ul>
 *
 * <p>Note: This class is designed to be the single entry point for the application and should not
 * be instantiated multiple times.
 *
 * @see Bootstrapper
 * @see Server
 * @see SystemInfo
 * @since 0.3.0
 */
public final class ApplicationLauncher extends SystemLogger {

    private static final String[] FRAMEWORK_PACKAGES = {
            CoreConstant.DEFAULT_BOOTSTRAP_PACKAGE,
            CoreConstant.DEFAULT_EVENT_PACKAGE,
            CoreConstant.DEFAULT_COMMAND_PACKAGE,
            CoreConstant.DEFAULT_SCHEDULER_PACKAGE,
            CoreConstant.DEFAULT_REST_CONTROLLER_PACKAGE
    };

    private static final AtomicBoolean started = new AtomicBoolean();
    private static final ApplicationLauncher instance = new ApplicationLauncher();

    private ApplicationLauncher() {
        if (instance != null) {
            throw new CommandLine.InitializationException("Could not recreate this class instance");
        }
    }

    /**
     * Run the application.
     *
     * @param entryClass the {@link Class} which is placed in the root package
     * @param params     the additional parameters
     */
    public static void run(Class<?> entryClass, String[] params) {
        // Logger Configuration
        LoggerBootstrap.initialize(CoreConstant.DEFAULT_FW_LOG4J2_FILE, CoreConstant.EXPECTED_USER_LOG4J2_FILE);

        // Start the application
        var application = ApplicationLauncher.newInstance();
        application.start(entryClass, params);
    }

    /**
     * Run the application using default configurations.
     *
     * @param entryClass the {@link Class} which is placed in the root package
     */
    public static void run(Class<?> entryClass) {
        run(entryClass, null);
    }

    private static ApplicationLauncher newInstance() {
        return instance;
    }

    /**
     * Starts TenIO with its built-in components and explicitly provided application instances.
     *
     * @param configurationPath XML path, or null to use the bundled configuration
     * @param components        concrete application instances with TenIO registration annotations
     * @return the running server, which the host must shut down
     * @throws Exception when configuration, discovery or startup fails
     */
    public static Server startEmbedded(String configurationPath, Collection<?> components) throws Exception {
        if (configurationPath != null && !Files.isRegularFile(Path.of(configurationPath))) {
            throw new IllegalArgumentException("TenIO configuration file does not exist: " + configurationPath);
        }
        var beans = new HashMap<Class<?>, Object>();
        for (var component : components) {
            var type = component.getClass();
            if (beans.putIfAbsent(type, component) != null) {
                throw new IllegalArgumentException("Multiple TenIO components of type " + type.getName());
            }
        }
        var types = ClassLoaderUtility.getClasses(Set.of(FRAMEWORK_PACKAGES));
        types.addAll(beans.keySet());
        var bootstrap = new Bootstrapper(new Injector(types, beans));
        var args = configurationPath == null ? null : new String[]{configurationPath};
        return startEmbedded(EmbeddedEntryPoint.class, args, bootstrap);
    }

    /**
     * Starts the process-wide server under a host that owns logging and shutdown.
     *
     * @param entryClass bootstrap entry point
     * @param params     optional XML path as the first argument
     * @param bootstrap  host-configured bootstrapper
     * @return the running server, which the host must shut down
     * @throws Exception when configuration, discovery or startup fails
     */
    public static Server startEmbedded(Class<?> entryClass, String[] params, Bootstrapper bootstrap) throws Exception {
        var source = ConfigurationSource.read(params == null || params.length == 0 ? null : params[0], entryClass.getClassLoader());
        bootstrap.runWithProfiles(entryClass, source.profiles(), FRAMEWORK_PACKAGES);
        if (bootstrap.getBootstrapHandler() == null) {
            throw new IllegalArgumentException("Inactive or missing @Bootstrap on " + entryClass.getName());
        }
        if (!started.compareAndSet(false, true)) {
            throw new IllegalStateException("TenIO supports one server lifetime per JVM");
        }
        if (instance.isInfoEnabled()) {
            var trademark = "\n\n" + String.join("\n", Trademark.CONTENT) + "\n";
            instance.info("HAPPY CODING", trademark);
        }
        var server = ServerImpl.getInstance();
        try {
            server.start(bootstrap.getBootstrapHandler(), params, source);
        } catch (Exception exception) {
            try {
                server.shutdown();
            } catch (RuntimeException shutdownFailure) {
                exception.addSuppressed(shutdownFailure);
            }
            throw exception;
        }
        return server;
    }

    /**
     * Start the game server with DI mechanism.
     *
     * @param entryClass the {@link Class} which is placed in the root package
     * @param params     the additional parameters
     */
    public void start(Class<?> entryClass, String[] params) {
        // show system information
        var systemInfo = new SystemInfo();
        systemInfo.logSystemInfo();
        systemInfo.logNetCardsInfo();
        systemInfo.logDiskInfo();

        Server server;
        try {
            server = startEmbedded(entryClass, params, new Bootstrapper());
        } catch (Exception exception) {
            if (isErrorEnabled()) {
                error(exception, "The application started with exceptions occurred: ", exception.getMessage());
            }
            System.exit(1);
            return;
        }

        // suddenly shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (isDebugEnabled()) {
                debug("APPLICATION", "JVM is shutting down");
                debug("LAST SYSTEM MONITORING", SystemMonitoring.newInstance());
            }
            server.shutdown();
        }));
    }

    @Bootstrap
    private static final class EmbeddedEntryPoint {
    }
}
