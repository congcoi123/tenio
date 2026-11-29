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

package com.tenio.client.util;

import com.tenio.client.data.DataArray;
import com.tenio.client.data.DataCollection;
import com.tenio.client.data.DataMap;

import java.lang.reflect.Array;
import java.util.Locale;

/**
 * Bounded, credential-redacted debug formatting. This is not a wire serializer.
 */
public final class DebugText {

    private static final int MAXIMUM_OUTPUT_CHARACTERS = 4096;
    private static final int MAXIMUM_NESTING_DEPTH = 8;
    private static final int MAXIMUM_STRING_CHARACTERS = 1024;


    private DebugText() {
    }

    /**
     * Creates a bounded display string with credential-like field names redacted. Binary arrays are
     * summarized, strings are truncated, and nesting/output length are limited. It is not a wire or
     * recovery serializer.
     *
     * @param data application payload; use DataMap, or DataArray with the Zero format
     * @return the credential-redacted diagnostic representation
     */
    public static String format(Object data) {
        StringBuilder out = new StringBuilder();
        write(data, out, 0);
        return out.length() > MAXIMUM_OUTPUT_CHARACTERS ? out.substring(0, MAXIMUM_OUTPUT_CHARACTERS) + "..." : out.toString();
    }

    private static void write(Object value, StringBuilder out, int depth) {
        if (out.length() > MAXIMUM_OUTPUT_CHARACTERS || depth > MAXIMUM_NESTING_DEPTH) {
            out.append("...");
            return;
        }
        if (value instanceof DataCollection) {
            DataCollection collection = (DataCollection) value;
            out.append(value.getClass().getSimpleName()).append('[').append(collection.size()).append(']');
        } else if (value instanceof DataMap) {
            DataMap map = (DataMap) value;
            out.append('{');
            boolean first = true;
            for (String key : map.getKeys()) {
                if (out.length() > MAXIMUM_OUTPUT_CHARACTERS) {
                    break;
                }
                if (!first) {
                    out.append(", ");
                }
                first = false;
                out.append(key).append('=');
                String k = key.toLowerCase(Locale.ROOT);
                if (k.contains("token")
                        || k.contains("password")
                        || k.contains("secret")
                        || k.contains("credential")
                        || k.contains("authorization")) {
                    out.append("[redacted]");
                } else {
                    write(map.get(key), out, depth + 1);
                }
            }
            out.append('}');
        } else if (value instanceof DataArray) {
            out.append('[');
            for (Object item : (DataArray) value) {
                if (out.length() > MAXIMUM_OUTPUT_CHARACTERS) {
                    break;
                }
                write(item, out, depth + 1);
                out.append(',');
            }
            out.append(']');
        } else if (value != null && value.getClass().isArray()) {
            out.append(value.getClass().getComponentType().getSimpleName())
                    .append('[')
                    .append(Array.getLength(value))
                    .append(']');
        } else if (value instanceof String) {
            String text = (String) value;
            out.append(text.substring(0, Math.min(text.length(), MAXIMUM_STRING_CHARACTERS))
                            .replace("\r", "\\r")
                            .replace("\n", "\\n"));
        } else {
            out.append(value);
        }
    }
}
