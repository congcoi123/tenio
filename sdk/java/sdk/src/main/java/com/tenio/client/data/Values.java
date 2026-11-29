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

package com.tenio.client.data;

/**
 * Supported scalar/collection types; codecs perform depth, size and cycle checks.
 */
public final class Values {

    private Values() {
    }

    /**
     * Checks whether a value belongs to the supported Java scalar/map/array set. Structural depth,
     * cycles and wire-size limits are checked during serialization.
     *
     * @param v supported scalar, typed primitive/string array, DataMap, DataArray or null
     * @throws IllegalArgumentException if the Java type is unsupported
     */
    public static void validate(Object v) {
        if (v == null
                || v instanceof Boolean
                || v instanceof Byte
                || v instanceof Short
                || v instanceof Integer
                || v instanceof Long
                || v instanceof Float
                || v instanceof Double
                || v instanceof String
                || v instanceof DataCollection
                || v instanceof DataMap
                || v instanceof DataArray
                || v instanceof boolean[]
                || v instanceof byte[]
                || v instanceof short[]
                || v instanceof int[]
                || v instanceof long[]
                || v instanceof float[]
                || v instanceof double[]
                || v instanceof String[]) {
            return;
        }
        throw new IllegalArgumentException("Unsupported payload type: " + v.getClass().getName());
    }
}
