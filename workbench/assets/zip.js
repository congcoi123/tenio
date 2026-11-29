const encoder = new TextEncoder();
const table = Uint32Array.from({length: 256}, (_, value) => {
    for (let bit = 0; bit < 8; bit++) {
        value = (value >>> 1) ^ (value & 1 ? 0xedb88320 : 0);
    }
    return value;
});

function checksum(bytes) {
    let value = 0xffffffff;
    for (const byte of bytes) {
        value = (value >>> 8) ^ table[(value ^ byte) & 255];
    }
    return (value ^ 0xffffffff) >>> 0;
}

function header(length, values) {
    const bytes = new Uint8Array(length);
    const view = new DataView(bytes.buffer);
    for (const [offset, size, value] of values) {
        if (size === 4) {
            view.setUint32(offset, value, true);
        } else {
            view.setUint16(offset, value, true);
        }
    }
    return bytes;
}

/** Creates a UTF-8 ZIP with stored entries. Starter files are small and need no streaming ZIP support. */
export function createZip(files) {
    const local = [];
    const directory = [];
    let offset = 0;
    let directoryLength = 0;
    for (const [path, content] of Object.entries(files)) {
        const name = encoder.encode(path);
        const data = encoder.encode(content);
        const crc = checksum(data);
        const date = 33;
        const entry = header(30, [[0,4,0x04034b50],[4,2,20],[6,2,2048],[12,2,date],
            [14,4,crc],[18,4,data.length],[22,4,data.length],[26,2,name.length]]);
        const record = header(46, [[0,4,0x02014b50],[4,2,20],[6,2,20],[8,2,2048],[14,2,date],
            [16,4,crc],[20,4,data.length],[24,4,data.length],[28,2,name.length],[42,4,offset]]);
        local.push(entry, name, data);
        directory.push(record, name);
        offset += entry.length + name.length + data.length;
        directoryLength += record.length + name.length;
    }
    const count = directory.length / 2;
    const end = header(22, [[0,4,0x06054b50],[8,2,count],[10,2,count],[12,4,directoryLength],[16,4,offset]]);
    return new Blob([...local, ...directory, end], {type: 'application/zip'});
}
