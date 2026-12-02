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

import com.tenio.common.data.DataCollection;
import com.tenio.common.data.zero.ZeroMap;
import com.tenio.core.bootstrap.annotation.ClientCommand;
import com.tenio.core.bootstrap.annotation.Component;
import com.tenio.core.bootstrap.annotation.EventHandler;
import com.tenio.core.command.client.AbstractClientCommandHandler;
import com.tenio.core.command.client.ClientCommandPolicy;
import com.tenio.core.entity.Player;
import com.tenio.core.entity.define.result.ConnectionEstablishedResult;
import com.tenio.core.handler.AbstractHandler;
import com.tenio.core.handler.event.EventConnectionEstablishedResult;
import com.tenio.core.handler.event.EventPlayerLogin;
import com.tenio.core.network.entity.session.Session;

/**
 * TenIO handlers instantiated by Vert.x for the local greeting demo.
 */
public final class GreetingNetwork {

    static final short GREET = 1;
    private static final String PROFILE = "example18";
    private static final int MAX_NAME_LENGTH = 32;

    private GreetingNetwork() {
    }

    /**
     * Reads the command code from application ZeroMap requests.
     */
    @Component(profile = PROFILE)
    public static final class CommandPolicy implements ClientCommandPolicy {

        /**
         * {@inheritDoc}
         */
        @Override
        public CommandRequest applyPolicy(DataCollection message) {
            if (message instanceof ZeroMap request
                    && request.containsKey("op")
                    && request.getZeroElement("op").getData() instanceof Short operation) {
                return new CommandRequest(operation, request);
            }
            return null;
        }
    }

    /**
     * Admits a local player and confirms login over TCP.
     */
    @EventHandler(profile = PROFILE)
    public static final class Login extends AbstractHandler
            implements EventConnectionEstablishedResult<DataCollection>, EventPlayerLogin<Player> {

        /**
         * {@inheritDoc}
         */
        @Override
        public void onConnectionEstablishedResult(Session session, DataCollection data,
                                                  ConnectionEstablishedResult result) {
            if (result == ConnectionEstablishedResult.SUCCESS && data instanceof ZeroMap request
                    && request.containsKey("name")
                    && request.getZeroElement("name").getData() instanceof String name
                    && !name.isBlank() && name.length() <= MAX_NAME_LENGTH) {
                api().login(name, session);
            }
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void onPlayerLogin(Player player) {
            response().setContent(map().putString("kind", "welcome"))
                    .setRecipientPlayer(player).write();
        }
    }

    /**
     * Replies with a greeting configured and injected by Vert.x.
     */
    @ClientCommand(value = GREET, name = "Greet", profile = PROFILE, requestsPerSecond = 2, burst = 4)
    public static final class GreetCommand extends AbstractClientCommandHandler<Player, DataCollection> {

        private final GreetingService service;

        GreetCommand(GreetingService service) {
            this.service = service;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void execute(Player player, DataCollection data) {
            service.greet(player.getIdentity())
                    .onSuccess(message -> response()
                            .setContent(map().putString("kind", "greeting").putString("message", message))
                            .setRecipientPlayer(player).write())
                    .onFailure(failure -> response()
                            .setContent(map().putString("kind", "error").putString("message", "Greeting failed"))
                            .setRecipientPlayer(player).write());
        }
    }
}
