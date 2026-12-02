package @PACKAGE@.server;

import @PACKAGE@.shared.Protocol;
import com.tenio.common.data.DataCollection;
import com.tenio.common.data.msgpack.element.MsgPackMap;
import com.tenio.common.data.zero.ZeroMap;
import com.tenio.core.bootstrap.annotation.Autowired;
import @TENIO_ANNOTATION_PACKAGE@.ClientCommand;
import com.tenio.core.command.client.AbstractClientCommandHandler;
import com.tenio.core.entity.Player;
@HOST_IMPORT@
/**
 * Applies a bounded edit or checkpoint action to the shared workspace.
 */
@HOST_ANNOTATION@@ClientCommand(value = Protocol.UPDATE, name = "Update workspace")
public final class UpdateCommand extends AbstractClientCommandHandler<Player, DataCollection> {

    @Autowired
    private BoardService board;

    @Override
    public void execute(Player player, DataCollection message) {
        Object value = null;
        if (message instanceof ZeroMap zero && zero.containsKey(Protocol.CELL)) {
            value = zero.getZeroElement(Protocol.CELL).getData();
        } else if (message instanceof MsgPackMap messagePack) {
            value = messagePack.get(Protocol.CELL);
        }
        int cell = -1;
        if (value instanceof Byte || value instanceof Short || value instanceof Integer || value instanceof Long) {
            long index = ((Number) value).longValue();
            if (index >= 0 && index < Protocol.CELL_COUNT) {
                cell = (int) index;
            }
        }
        board.update(player, cell);
    }
}
