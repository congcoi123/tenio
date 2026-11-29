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

/**
 * Encodes/decodes one DataMap or DataArray with bounded input, output and nesting.
 */
public interface MessageCodec {

    /**
     * Serializes one supported application root with bounded output and nesting.
     *
     * @param data application payload; use DataMap, or DataArray with the Zero format
     * @return newly allocated wire payload bytes without a TenIO packet header
     * @throws IOException if encoding, protocol validation, size bounds or network I/O fails
     */
    byte[] encode(Object data) throws IOException;

    /**
     * Decodes one complete payload, rejecting invalid types, lengths, nesting or trailing bytes.
     *
     * @param bytes encoded bytes to read or write
     * @return a DataMap or, for Zero, a DataArray
     * @throws IOException if encoding, protocol validation, size bounds or network I/O fails
     */
    Object decode(byte[] bytes) throws IOException;
}
