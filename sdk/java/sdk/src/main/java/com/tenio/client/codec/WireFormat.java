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

/**
 * TenIO packet header data-type bits.
 */
public enum WireFormat {

    /**
     * TenIO Zero encoding; header identifier zero.
     */
    ZERO(0),
    /**
     * MessagePack map encoding; header identifier one.
     */
    MESSAGE_PACK(1);

    private final int id;

    WireFormat(int id) {
        this.id = id;
    }

    /**
     * Resolves a supported header identifier. Unknown values are rejected rather than guessed.
     *
     * @param id numeric wire identifier or connection generation
     * @return the matching wire format
     */
    public static WireFormat getByValue(int id) {
        if (id == ZERO.id) {
            return ZERO;
        }
        if (id == MESSAGE_PACK.id) {
            return MESSAGE_PACK;
        }
        throw new IllegalArgumentException("Unsupported wire format");
    }

    /**
     * Returns the two-bit TenIO header identifier.
     *
     * @return zero for Zero or one for MessagePack
     */
    public int getValue() {
        return id;
    }
}
