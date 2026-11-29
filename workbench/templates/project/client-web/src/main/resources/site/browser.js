const endpoint = document.querySelector('#endpoint');
const status = document.querySelector('#status');
const secure = location.protocol === 'https:';
const defaultEndpoint = secure ? 'wss://' + location.hostname + ':8033/' : 'ws://127.0.0.1:8033/';
endpoint.value = new URLSearchParams(location.search).get('ws') || defaultEndpoint;

function encodeFrame(format, message) {
    const payload = MessagePack.encode(message);
    const frame = new Int8Array(payload.length + 1);
    frame[0] = format;
    frame.set(payload, 1);
    return frame;
}

window.tenioMessagePack = {
    login(format, action, login) {
        return encodeFrame(format, {[action]: login});
    },
    update(format, op, code, cellKey, cell) {
        return encodeFrame(format, {[op]: code, [cellKey]: cell});
    },
    snapshot(frame, revisionKey, cellsKey, errorKey, size) {
        try {
            const reply = MessagePack.decode(new Uint8Array(frame.buffer, frame.byteOffset + 1, frame.byteLength - 1));
            const revision = reply?.[revisionKey];
            const cells = reply?.[cellsKey];
            const error = reply?.[errorKey];
            if (!Number.isSafeInteger(revision) || revision < 0
                    || !(cells instanceof Uint8Array) || cells.length !== size || typeof error !== 'string') {
                return null;
            }
            return {revision, cells: new Int8Array(cells.buffer, cells.byteOffset, cells.length), error};
        } catch {
            return null;
        }
    }
};

const form = endpoint.form;

window.workbenchEndpoint = () => {
    try {
        const url = new URL(endpoint.value);
        if (url.protocol === 'wss:' || (!secure && url.protocol === 'ws:')) {
            return url.href;
        }
    } catch {
        // The shared board displays the invalid endpoint message.
    }
    return null;
};

window.registerWorkbenchReconnect = reconnect => {
    form.addEventListener('submit', event => {
        event.preventDefault();
        reconnect();
    });
};

try {
    window.main([]);
} catch (error) {
    status.hidden = false;
    status.textContent = error.message;
}
