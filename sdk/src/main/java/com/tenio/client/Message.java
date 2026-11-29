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

package com.tenio.client;

import com.tenio.client.codec.WireFormat;
import com.tenio.client.data.DataMap;

/**
 * One decoded payload and its format. Treat received collections as application-owned read-only
 * data.
 */
public final class Message {

    private final Object data;
    private final WireFormat format;

    /**
     * Wraps an application payload and its selected serialization format without copying it.
     *
     * @param data   SDK map/array or a ported Common container matching the wire format
     * @param format wire serialization format used for this message
     */
    public Message(Object data, WireFormat format) {
        if (data == null || format == null) {
            throw new IllegalArgumentException("Message fields");
        }
        this.data = data;
        this.format = format;
    }

    /**
     * Returns the application root collection; treat received values as read-only.
     *
     * @return the application root collection; treat received values as read-only
     */
    public Object getData() {
        return data;
    }

    /**
     * Returns the root DataMap; a non-map root causes ClassCastException.
     *
     * @return the root DataMap; a non-map root causes ClassCastException
     */
    public DataMap getMap() {
        return (DataMap) data;
    }

    /**
     * Returns the payload serialization format.
     *
     * @return the payload serialization format
     */
    public WireFormat getWireFormat() {
        return format;
    }

    /**
     * Returns a summary that does not expose credentials or payload values.
     *
     * @return a summary that does not expose credentials or payload values
     */
    public String toString() {
        return "Message[format=" + format + "]";
    }
}
