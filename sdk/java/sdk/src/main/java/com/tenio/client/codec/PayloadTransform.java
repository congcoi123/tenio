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
 * Application-selected compression/encryption matching the server. Must obey maximum output size.
 */
public interface PayloadTransform {

    /**
     * Transforms outgoing bytes. Implementations must be thread-safe, preserve input ownership and
     * enforce the supplied output bound.
     *
     * @param source       input bytes or source values; must not be null
     * @param maximumBytes maximum accepted output/payload size in bytes
     * @return transformed non-empty bytes within the supplied size limit
     * @throws IOException if encoding, protocol validation, size bounds or network I/O fails
     */
    byte[] encode(byte[] source, int maximumBytes) throws IOException;

    /**
     * Reverses a configured packet transform. Implementations must reject malformed input and limit
     * expansion before allocating excessive output.
     *
     * @param source       input bytes or source values; must not be null
     * @param maximumBytes maximum accepted output/payload size in bytes
     * @return decoded non-empty bytes within the supplied size limit
     * @throws IOException if encoding, protocol validation, size bounds or network I/O fails
     */
    byte[] decode(byte[] source, int maximumBytes) throws IOException;
}
