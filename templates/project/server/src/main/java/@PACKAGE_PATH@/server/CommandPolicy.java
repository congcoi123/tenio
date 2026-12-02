package @PACKAGE@.server;

import @PACKAGE@.shared.Protocol;
import com.tenio.common.data.DataCollection;
import com.tenio.common.data.msgpack.element.MsgPackMap;
import com.tenio.common.data.zero.ZeroMap;
import @TENIO_ANNOTATION_PACKAGE@.Component;
import com.tenio.core.command.client.ClientCommandPolicy;
@HOST_IMPORT@
/**
 * Routes the update command from either supported container.
 */
@HOST_ANNOTATION@@Component
public final class CommandPolicy implements ClientCommandPolicy {

    @Override
    public CommandRequest applyPolicy(DataCollection message) {
        Object operation;
        if (message instanceof ZeroMap zero && zero.containsKey(Protocol.OPERATION)) {
            operation = zero.getZeroElement(Protocol.OPERATION).getData();
        } else if (message instanceof MsgPackMap messagePack) {
            operation = messagePack.get(Protocol.OPERATION);
        } else {
            return null;
        }
        if (!(operation instanceof Byte || operation instanceof Short || operation instanceof Integer
                || operation instanceof Long) || ((Number) operation).longValue() != Protocol.UPDATE) {
            return null;
        }
        return new CommandRequest(Protocol.UPDATE, message);
    }
}
