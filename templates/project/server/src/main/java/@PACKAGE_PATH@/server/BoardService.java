package @PACKAGE@.server;

import @PACKAGE@.shared.Protocol;
import com.tenio.common.data.DataCollection;
import @TENIO_ANNOTATION_PACKAGE@.Component;
import com.tenio.core.entity.Player;
import com.tenio.core.handler.AbstractHandler;
@HOST_IMPORT@
/**
 * Owns the shared workspace and emits snapshots in the recipient's wire format.
 */
@HOST_ANNOTATION@@Component
public final class BoardService extends AbstractHandler {

    private static final String FORMAT_PROPERTY = "workbench.messagePack";
    private static final String MODE = "@MODE@";
    private static final byte PAINTED_CELL = 1;
    private static final byte RUNNER_CELL = 2;
    private static final byte SIGNAL_CELL = 3;

    private final byte[] cells = new byte[Protocol.CELL_COUNT];
    private int runner;
    private long revision;

    /**
     * Creates the initial workspace.
     */
    public BoardService() {
        if ("relay".equals(MODE)) {
            cells[0] = RUNNER_CELL;
        }
    }

    /**
     * Records the transport's response format and sends the initial snapshot.
     *
     * @param player logged-in player
     * @param messagePack whether the client uses MessagePack
     */
    public void welcome(Player player, boolean messagePack) {
        player.setProperty(FORMAT_PROPERTY, messagePack);
        send(player, snapshot(), "");
    }

    /**
     * Applies an authorized input and distributes the committed state.
     *
     * @param player authenticated sender
     * @param cell requested cell, or an invalid index for a malformed payload
     */
    public void update(Player player, int cell) {
        Snapshot snapshot = commit(cell);
        if (snapshot == null) {
            send(player, snapshot(), "Choose a valid tile or the next checkpoint.");
            return;
        }
        for (Player recipient : api().getSnapshotPlayersList()) {
            if (recipient.getProperty(FORMAT_PROPERTY) != null) {
                send(recipient, snapshot, "");
            }
        }
    }

    private synchronized Snapshot commit(int cell) {
        if (cell < 0 || cell >= cells.length) {
            return null;
        }
        if ("relay".equals(MODE)) {
            if (cell != (runner + 1) % cells.length) {
                return null;
            }
            cells[runner] = 0;
            runner = cell;
            cells[runner] = RUNNER_CELL;
        } else {
            byte active = "lab".equals(MODE) ? SIGNAL_CELL : PAINTED_CELL;
            cells[cell] = cells[cell] == 0 ? active : 0;
        }
        revision++;
        return snapshot();
    }

    private synchronized Snapshot snapshot() {
        return new Snapshot(revision, cells.clone());
    }

    private void send(Player player, Snapshot snapshot, String error) {
        DataCollection payload;
        if (Boolean.TRUE.equals(player.getProperty(FORMAT_PROPERTY))) {
            payload = msgmap().putLong(Protocol.REVISION, snapshot.revision())
                    .putByteArray(Protocol.CELLS, snapshot.cells()).putString(Protocol.ERROR, error);
        } else {
            payload = map().putLong(Protocol.REVISION, snapshot.revision())
                    .putByteArray(Protocol.CELLS, snapshot.cells()).putString(Protocol.ERROR, error);
        }
        response().setContent(payload).setRecipientPlayer(player).write();
    }

    private record Snapshot(long revision, byte[] cells) {
    }
}
