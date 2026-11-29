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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.IdentityHashMap;

final class CodecSupport {

    private static final int MAX_NESTING_DEPTH = 64;

    static void require(boolean value, String message) throws IOException {
        if (!value) {
            throw new IOException(message);
        }
    }

    static void enter(Object value, int depth, IdentityHashMap<Object, Boolean> visiting) throws IOException {
        require(depth <= MAX_NESTING_DEPTH, "Nesting limit exceeded");
        require(!visiting.containsKey(value), "Cyclic payload");
        visiting.put(value, Boolean.TRUE);
    }

    static final class Output extends OutputStream {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        final int maximum;

        Output(int maximum) {
            this.maximum = maximum;
        }

        public void write(int value) throws IOException {
            require(bytes.size() < maximum, "Payload limit exceeded");
            bytes.write(value);
        }

        public void write(byte[] value, int off, int len) throws IOException {
            require(len <= maximum - bytes.size(), "Payload limit exceeded");
            bytes.write(value, off, len);
        }
    }
}
