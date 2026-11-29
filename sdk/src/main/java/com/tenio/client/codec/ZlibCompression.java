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

package com.tenio.client.codec;

import java.io.IOException;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.Inflater;

/**
 * Explicit zlib compression; enable only with a matching server compressor.
 */
public final class ZlibCompression implements PayloadTransform {

    private static final int INFLATE_BUFFER_BYTES = 4096;


    /**
     * Creates an empty stateless bounded zlib transform.
     */
    public ZlibCompression() {
    }

    /**
     * Compresses with a fresh zlib deflater and bounds its output. No shared mutable compressor state
     * is used.
     *
     * @param source       input bytes or source values; must not be null
     * @param maximumBytes maximum accepted output/payload size in bytes
     * @return a zlib-wrapped compressed byte array
     * @throws IOException if encoding, protocol validation, size bounds or network I/O fails
     */
    public byte[] encode(byte[] source, int maximumBytes) throws IOException {
        CodecSupport.Output bytes = new CodecSupport.Output(maximumBytes);
        Deflater deflater = new Deflater();
        try {
            DeflaterOutputStream out = new DeflaterOutputStream(bytes, deflater);
            out.write(source);
            out.finish();
            return bytes.bytes.toByteArray();
        } finally {
            deflater.end();
        }
    }

    /**
     * Inflates a complete zlib stream with a strict expansion limit. Truncation, dictionaries and
     * trailing compressed bytes are rejected.
     *
     * @param source       input bytes or source values; must not be null
     * @param maximumBytes maximum accepted output/payload size in bytes
     * @return fully inflated bytes within the output bound
     * @throws IOException if encoding, protocol validation, size bounds or network I/O fails
     */
    public byte[] decode(byte[] source, int maximumBytes) throws IOException {
        Inflater inflater = new Inflater();
        CodecSupport.Output out = new CodecSupport.Output(maximumBytes);
        try {
            inflater.setInput(source);
            byte[] block = new byte[INFLATE_BUFFER_BYTES];
            while (!inflater.finished()) {
                int n = inflater.inflate(block);
                if (n == 0) {
                    throw new IOException("Truncated or unsupported zlib stream");
                }
                out.write(block, 0, n);
            }
            CodecSupport.require(inflater.getRemaining() == 0, "Trailing compressed data");
            return out.bytes.toByteArray();
        } catch (DataFormatException e) {
            throw new IOException("Invalid zlib stream", e);
        } finally {
            inflater.end();
        }
    }
}
