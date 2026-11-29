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

import com.tenio.client.data.DataCollection;
import com.tenio.client.data.zero.ZeroArray;
import com.tenio.client.data.zero.ZeroMap;
import com.tenio.client.data.zero.utility.ZeroUtility;
import com.tenio.client.internal.ProtocolConstants;

import java.io.IOException;
import java.util.IdentityHashMap;

/**
 * SDK adapter delegating Zero serialization to the Java 7 port of TenIO Common.
 *
 * @since 1.0.0
 */
public final class ZeroCodec implements MessageCodec {

    private final int limit;

    /**
     * Creates a codec with a configured payload bound.
     *
     * @param maximumBytes maximum encoded or decoded payload bytes
     */
    public ZeroCodec(int maximumBytes) {
        if (maximumBytes < ProtocolConstants.MIN_PAYLOAD_BYTES) {
            throw new IllegalArgumentException("maximumBytes");
        }
        limit = maximumBytes;
    }

    /**
     * Encodes an SDK container or a ported Common container using Common's serializer.
     *
     * @param data application payload
     * @return encoded payload bytes
     * @throws IOException if conversion, serialization or bounds validation fails
     */
    @Override
    public byte[] encode(Object data) throws IOException {
        try {
            Object converted = CommonDataAdapter.toZero(data, 0, new IdentityHashMap<Object, Boolean>());
            CodecSupport.require(converted instanceof ZeroMap || converted instanceof ZeroArray, "Expected Zero map or array");
            byte[] bytes = ((DataCollection) converted).toBinaries();
            CodecSupport.require(bytes.length <= limit, "Payload limit exceeded");
            return bytes;
        } catch (RuntimeException failure) {
            throw new IOException("Invalid Zero payload", failure);
        }
    }

    /**
     * Decodes through Common and adapts the result to the SDK's existing container API.
     *
     * @param bytes complete encoded payload
     * @return SDK map or array containing decoded values
     * @throws IOException if decoding or bounds validation fails
     */
    @Override
    public Object decode(byte[] bytes) throws IOException {
        CodecSupport.require(bytes != null && bytes.length > 0 && bytes.length <= limit, "Invalid payload length");
        try {
            return CommonDataAdapter.fromZero(ZeroUtility.binariesToCollection(bytes));
        } catch (RuntimeException failure) {
            throw new IOException("Invalid Zero payload", failure);
        }
    }
}
