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

package example;

import com.tenio.common.data.DataCollection;
import com.tenio.common.data.zero.ZeroMap;
import com.tenio.core.bootstrap.annotation.Autowired;
import com.tenio.core.bootstrap.annotation.ClientCommand;
import com.tenio.core.command.client.AbstractClientCommandHandler;
import com.tenio.core.command.client.ExecutionMode;
import com.tenio.core.entity.Player;
import com.tenio.core.entity.replication.ReplicatedState;

import java.util.Map;

/**
 * Application-selected command code. Authenticate/login/join using your existing handlers.
 */
@ClientCommand(
        value = 42,
        name = "ready",
        profile = "capabilities-example",
        execution = ExecutionMode.ROOM,
        mailboxCapacity = 64,
        requestsPerSecond = 2,
        burst = 4)
public final class ReadyCommand extends AbstractClientCommandHandler<Player, DataCollection> {

    @Autowired
    private ApplicationFeatures features;

    @Override
    public void execute(Player player, DataCollection message) {
        var room = features.room();
        var state = features.state();
        if (room == null
                || state == null
                || !(message instanceof ZeroMap request)
                || player.getCurrentRoom().orElse(null) != room
                || !request.containsKey("ready")) {
            return;
        }
        // Recovery callbacks and every other writer must share this context if they touch this state.
        synchronized (room) {
            state.updateServer(Map.of("ready", request.getBoolean("ready")), -1);
            var snapshot = state.snapshot(new ReplicatedState.Audience(player.getIdentity(), true, false));
            var content = map().putLong("revision", snapshot.revision()).putBoolean("ready", (Boolean) snapshot.values().get("ready"));
            response().setContent(content).setRecipientPlayer(player).write();
        }
    }
}
