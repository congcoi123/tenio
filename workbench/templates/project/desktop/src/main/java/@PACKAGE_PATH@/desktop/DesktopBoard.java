package @PACKAGE@.desktop;

import @PACKAGE@.shared.Protocol;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.tenio.client.ClientEvent;
import com.tenio.client.ClientOptions;
import com.tenio.client.TenioClient;
import com.tenio.client.data.DataMap;

import java.io.IOException;

/**
 * Renders the board and pumps SDK events on the LibGDX render thread.
 */
final class DesktopBoard extends ApplicationAdapter {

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

    private final String endpoint;
    private final FitViewport viewport = new FitViewport(WIDTH, HEIGHT, new OrthographicCamera());
    private final Vector2 pointer = new Vector2();
    private byte[] cells = new byte[Protocol.CELL_COUNT];
    private TenioClient client;
    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;
    private long revision = -1;
    private String status = "Connecting";

    DesktopBoard(String endpoint) {
        this.endpoint = endpoint;
    }

    @Override
    public void create() {
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        connect();
    }

    private void connect() {
        if (client != null) {
            client.close();
        }
        client = new TenioClient();
        revision = -1;
        status = "Connecting to " + endpoint;
        client.addEventListener(ClientEvent.Type.CONNECTED,
                event -> send(new DataMap().putString(Protocol.ACTION, Protocol.LOGIN)));
        client.addEventListener(ClientEvent.Type.MESSAGE, event -> {
            if (event.getMessage().getData() instanceof DataMap message) {
                apply(message);
            }
        });
        client.addEventListener(ClientEvent.Type.CONNECT_FAILED, event -> status = "Connection failed. Press R.");
        client.addEventListener(ClientEvent.Type.DISCONNECTED, event -> status = "Disconnected. Press R.");
        client.addEventListener(ClientEvent.Type.ERROR, event -> status = "Transport error. Press R to retry.");
        client.connect(ClientOptions.Builder.newInstance(endpoint).build());
    }

    private void apply(DataMap message) {
        long next = message.getLong(Protocol.REVISION);
        byte[] updated = message.getByteArray(Protocol.CELLS);
        if (next >= revision && updated.length == Protocol.CELL_COUNT) {
            revision = next;
            cells = updated;
            String error = message.getString(Protocol.ERROR);
            status = error.isEmpty() ? "Connected  |  Revision " + revision : error;
        }
    }

    private void send(DataMap message) {
        try {
            if (!client.send(message)) {
                status = "Send queue busy. Try again.";
            }
        } catch (IOException | IllegalStateException exception) {
            status = "Could not send. Press R to reconnect.";
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        client.pollEvents(EVENT_BUDGET);
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            connect();
        }
        if (revision >= 0 && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            sendTile();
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

    private void sendTile() {
        viewport.unproject(pointer.set(Gdx.input.getX(), Gdx.input.getY()));
        float x = pointer.x - LEFT;
        float y = pointer.y - BOTTOM;
        if (x < 0 || y < 0 || x >= Protocol.COLUMNS * TILE_SIZE || y >= Protocol.ROWS * TILE_SIZE) {
            return;
        }
        int column = (int) (x / TILE_SIZE);
        int row = Protocol.ROWS - 1 - (int) (y / TILE_SIZE);
        send(new DataMap().putShort(Protocol.OPERATION, Protocol.UPDATE)
                .putInteger(Protocol.CELL, row * Protocol.COLUMNS + column));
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
        client.close();
        font.dispose();
        batch.dispose();
        shapes.dispose();
    }
}
