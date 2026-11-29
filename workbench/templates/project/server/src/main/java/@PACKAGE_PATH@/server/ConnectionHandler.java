package @PACKAGE@.server;

import @PACKAGE@.shared.Protocol;
import com.tenio.common.data.DataCollection;
import com.tenio.common.data.msgpack.element.MsgPackMap;
import com.tenio.common.data.zero.ZeroMap;
import com.tenio.core.bootstrap.annotation.Autowired;
import com.tenio.core.bootstrap.annotation.EventHandler;
import com.tenio.core.entity.define.result.ConnectionEstablishedResult;
import com.tenio.core.handler.AbstractHandler;
import com.tenio.core.handler.event.EventConnectionEstablishedResult;
import com.tenio.core.network.entity.session.Session;

/**
 * Creates one demo identity per local connection and initializes its workspace.
 */
@EventHandler
public final class ConnectionHandler extends AbstractHandler
        implements EventConnectionEstablishedResult<DataCollection> {
    @Autowired
    private BoardService board;

    @Override
    public void onConnectionEstablishedResult(Session session, DataCollection message,
            ConnectionEstablishedResult result) {
        Object action;
        if (message instanceof ZeroMap zero) {
            action = zero.getString(Protocol.ACTION);
        } else if (message instanceof MsgPackMap messagePack) {
            action = messagePack.get(Protocol.ACTION);
        } else {
            return;
        }
        if (result == ConnectionEstablishedResult.SUCCESS && Protocol.LOGIN.equals(action)) {
            String identity = "Guest-" + session.getId();
            api().login(identity, session);
            api().getPlayerByIdentity(identity)
                    .ifPresent(player -> board.welcome(player, message instanceof MsgPackMap));
        }
    }
}
