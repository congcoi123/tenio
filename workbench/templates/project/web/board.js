const COLUMNS = 8;
const ROWS = 6;
const MESSAGE_PACK = 1;
const MAX_MESSAGE_BYTES = 64 * 1024;
const MAX_BUFFERED_BYTES = 128 * 1024;
const PALETTE = ['#24283d', '#aaf5ce', '#c7b9fc', '#ffca91'];

const board = document.querySelector('#board');
const context = board.getContext('2d');
const endpoint = document.querySelector('#endpoint');
const feedback = document.querySelector('#feedback');
const revisionLabel = document.querySelector('#revision');
const cells = new Uint8Array(COLUMNS * ROWS);
let socket;
let revision = -1;

endpoint.value = location.protocol === 'https:' ? 'wss://localhost:8033/' : 'ws://127.0.0.1:8033/';

function render() {
    const bounds = board.getBoundingClientRect();
    const scale = devicePixelRatio || 1;
    board.width = Math.round(bounds.width * scale);
    board.height = Math.round(bounds.height * scale);
    const width = board.width / COLUMNS;
    const height = board.height / ROWS;
    for (const [index, color] of cells.entries()) {
        context.fillStyle = PALETTE[color] ?? PALETTE[0];
        context.fillRect(index % COLUMNS * width + scale, Math.floor(index / COLUMNS) * height + scale,
            width - 2 * scale, height - 2 * scale);
    }
}

function send(message) {
    if (socket?.readyState !== WebSocket.OPEN || socket.bufferedAmount > MAX_BUFFERED_BYTES) {
        feedback.textContent = 'Message could not be sent. Check the connection and try again.';
        return;
    }
    const encoded = MessagePack.encode(message);
    const frame = new Uint8Array(encoded.length + 1);
    frame[0] = MESSAGE_PACK;
    frame.set(encoded, 1);
    socket.send(frame);
}

document.querySelector('#connection').addEventListener('submit', event => {
    event.preventDefault();
    let connection;
    try {
        const url = new URL(endpoint.value);
        if (!['ws:', 'wss:'].includes(url.protocol) || (location.protocol === 'https:' && url.protocol !== 'wss:')) {
            throw new Error('Enter a WebSocket URL. HTTPS pages require wss://.');
        }
        connection = new WebSocket(url);
    } catch (error) {
        feedback.textContent = error.message;
        return;
    }
    socket?.close();
    socket = connection;
    revision = -1;
    revisionLabel.textContent = 'Waiting for a snapshot';
    feedback.textContent = 'Connecting…';
    socket.binaryType = 'arraybuffer';
    connection.onopen = () => {
        if (socket === connection) {
            send({action: 'login'});
        }
    };
    connection.onmessage = event => {
        if (socket !== connection) {
            return;
        }
        try {
            const frame = new Uint8Array(event.data);
            if (frame.length < 2 || frame.length > MAX_MESSAGE_BYTES || frame[0] !== MESSAGE_PACK) {
                throw new Error('Unexpected TenIO packet');
            }
            const reply = MessagePack.decode(frame.subarray(1));
            if (reply?.cells instanceof Uint8Array && reply.cells.length === cells.length
                    && Number.isSafeInteger(reply.revision) && reply.revision >= revision) {
                revision = reply.revision;
                cells.set(reply.cells);
                feedback.textContent = reply.error || 'Connected · WebSocket + MessagePack';
                revisionLabel.textContent = 'Revision ' + revision;
                render();
            }
        } catch (error) {
            feedback.textContent = 'Could not read server response. ' + error.message;
        }
    };
    connection.onclose = () => {
        if (socket === connection) {
            revision = -1;
            feedback.textContent = 'Disconnected. Click Connect to rejoin.';
        }
    };
});

board.addEventListener('click', event => {
    if (revision < 0) {
        feedback.textContent = 'Connect before interacting.';
        return;
    }
    const bounds = board.getBoundingClientRect();
    const column = Math.floor((event.clientX - bounds.left) * COLUMNS / bounds.width);
    const row = Math.floor((event.clientY - bounds.top) * ROWS / bounds.height);
    send({op: 1, cell: row * COLUMNS + column});
});
window.addEventListener('pagehide', () => socket?.close());
new ResizeObserver(render).observe(board);
