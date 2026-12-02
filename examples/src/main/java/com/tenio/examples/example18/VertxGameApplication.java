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

package com.tenio.examples.example18;

import com.tenio.vertx.TenioVerticle;
import io.vertx.core.Vertx;

import java.util.List;

/**
 * Deploys TenIO alongside the application's Vert.x event loop.
 */
public final class VertxGameApplication {

    private VertxGameApplication() {
    }

    /**
     * Deploys TenIO and closes Vert.x at JVM shutdown.
     *
     * @param args optional TenIO XML path as the first argument
     */
    public static void main(String[] args) {
        var config = args.length == 0 ? "configuration.example18.xml" : args[0];
        var vertx = Vertx.vertx();
        try {
            var service = new GreetingService(vertx);
            var deployment = new TenioVerticle(config, List.of(
                    new GreetingNetwork.CommandPolicy(),
                    new GreetingNetwork.Login(),
                    new GreetingNetwork.GreetCommand(service)));
            vertx.deployVerticle(deployment).toCompletionStage().toCompletableFuture().join();
            Runtime.getRuntime().addShutdownHook(new Thread(
                    () -> vertx.close().toCompletionStage().toCompletableFuture().join(), "example18-shutdown"));
        } catch (RuntimeException exception) {
            vertx.close().toCompletionStage().toCompletableFuture().join();
            throw exception;
        }
    }
}
