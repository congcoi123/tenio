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

import com.tenio.core.ApplicationLauncher;
import com.tenio.core.server.Server;
import io.vertx.core.Future;
import io.vertx.core.VerticleBase;

import java.util.Collection;
import java.util.List;

/**
 * Runs TenIO for the lifetime of a Vert.x deployment.
 */
public final class TenioVerticle extends VerticleBase {

    private final String configurationPath;
    private final List<?> components;
    private Server server;

    /**
     * Creates a deployment for an embedded TenIO server.
     *
     * @param configurationPath XML path, or null to use Core's bundled configuration
     * @param components        application instances with TenIO registration annotations
     */
    public TenioVerticle(String configurationPath, Collection<?> components) {
        this.configurationPath = configurationPath;
        this.components = List.copyOf(components);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Future<?> start() {
        return vertx.executeBlocking(() -> ApplicationLauncher.startEmbedded(configurationPath, components))
                .map(started -> {
                    server = started;
                    return null;
                });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Future<?> stop() {
        var running = server;
        if (running == null) {
            return Future.succeededFuture();
        }
        return vertx.executeBlocking(() -> {
            running.shutdown();
            return null;
        });
    }
}
