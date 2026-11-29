package @PACKAGE@.client;

import @PACKAGE@.client.net.NetworkTransport;
import @PACKAGE@.client.net.TransportListener;
import @PACKAGE@.shared.Protocol;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
/**
 * Renders the shared board and processes platform events on the LibGDX render thread.
 */
public final class BoardGame extends ApplicationAdapter implements TransportListener {

    private static final int EVENT_BUDGET = 64;
    private static final float WIDTH = 800f;
    private static final float HEIGHT = 640f;
    private static final float LEFT = 48f;
    private static final float BOTTOM = 64f;
    private static final float TILE_SIZE = 88f;
    private static final float TILE_GAP = 4f;
    private static final float TITLE_Y = 628f;
    private static final float STATUS_Y = 608f;
    private static final float HELP_Y = 42f;
    private static final String HELP = "@ACTION@  |  R to reconnect";
    private static final byte PAINTED_CELL = 1;
    private static final byte RUNNER_CELL = 2;
    private static final byte SIGNAL_CELL = 3;
    private static final Color EMPTY = Color.valueOf("24283d");
    private static final Color PAINT = Color.valueOf("aaf5ce");
    private static final Color RUNNER = Color.valueOf("c7b9fc");
    private static final Color SIGNAL = Color.valueOf("ffca91");
    private static final Color BACKGROUND = Color.valueOf("101119");

    private final NetworkTransport transport;
    private final FitViewport viewport = new FitViewport(WIDTH, HEIGHT, new OrthographicCamera());
    private final Vector2 pointer = new Vector2();
    private byte[] cells = new byte[Protocol.CELL_COUNT];
    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;
    private long revision = -1;
    private String status = "Connecting";
    private boolean reconnectRequested;

    /**
     * Creates the shared application with the platform's network transport.
     *
     * @param transport desktop or browser transport
     */
    public BoardGame(NetworkTransport transport) {
        this.transport = transport;
    }

    @Override
    public void create() {
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointerIndex, int button) {
                if (revision < 0 || button != Input.Buttons.LEFT) {
                    return false;
                }
                sendTile(screenX, screenY);
                return true;
            }
        });
        connect();
    }

    /**
     * Requests a new connection on the next render frame.
     */
    public void requestReconnect() {
        reconnectRequested = true;
    }

    private void connect() {
        revision = -1;
        status = "Connecting";
        transport.connect(this);
    }

    @Override
    public void onConnected() {
        if (!transport.sendLogin()) {
            status = "Could not send login. Reconnect to retry.";
        }
    }

    @Override
    public void onSnapshot(long next, byte[] updated, String error) {
        if (next >= revision && updated.length == Protocol.CELL_COUNT) {
            revision = next;
            cells = updated;
            status = error.isEmpty() ? "Connected  |  Revision " + revision : error;
        }
    }

    @Override
    public void onDisconnected(String reason) {
        revision = -1;
        status = reason;
    }

    @Override
    public void onError(String message) {
        status = message;
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        transport.update(EVENT_BUDGET);
        if (reconnectRequested || Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            reconnectRequested = false;
            connect();
        }
        Gdx.gl.glClearColor(BACKGROUND.r, BACKGROUND.g, BACKGROUND.b, BACKGROUND.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int index = 0; index < cells.length; index++) {
            shapes.setColor(color(cells[index]));
            int row = Protocol.ROWS - 1 - index / Protocol.COLUMNS;
            shapes.rect(LEFT + index % Protocol.COLUMNS * TILE_SIZE, BOTTOM + row * TILE_SIZE,
                    TILE_SIZE - TILE_GAP, TILE_SIZE - TILE_GAP);
        }
        shapes.end();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        font.draw(batch, "@TITLE@", LEFT, TITLE_Y);
        font.draw(batch, status, LEFT, STATUS_Y);
        font.draw(batch, HELP, LEFT, HELP_Y);
        batch.end();
    }

    private void sendTile(int screenX, int screenY) {
        viewport.unproject(pointer.set(screenX, screenY));
        float x = pointer.x - LEFT;
        float y = pointer.y - BOTTOM;
        if (x < 0 || y < 0 || x >= Protocol.COLUMNS * TILE_SIZE || y >= Protocol.ROWS * TILE_SIZE) {
            return;
        }
        int column = (int) (x / TILE_SIZE);
        int row = Protocol.ROWS - 1 - (int) (y / TILE_SIZE);
        if (!transport.sendUpdate(row * Protocol.COLUMNS + column)) {
            status = "Could not send update. Try again.";
        }
    }

    private Color color(byte value) {
        return switch (value) {
            case PAINTED_CELL -> PAINT;
            case RUNNER_CELL -> RUNNER;
            case SIGNAL_CELL -> SIGNAL;
            default -> EMPTY;
        };
    }

    @Override
    public void dispose() {
        transport.disconnect();
        Gdx.input.setInputProcessor(null);
        font.dispose();
        batch.dispose();
        shapes.dispose();
    }
}
