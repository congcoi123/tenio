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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Heterogeneous ZeroArray/MessagePack array. Not thread-safe for concurrent mutation.
 */
public final class DataArray implements Iterable<Object> {

    private final List<Object> values = new ArrayList<>();

    /**
     * Creates an empty typed payload array.
     */
    public DataArray() {
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray add(Object value) {
        Values.validate(value);
        values.add(value);
        return this;
    }

    /**
     * Reads the zero-based array item using the requested Java type. Integral getters reject floating
     * values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param index zero-based item index
     * @return the stored item, which may be null
     * @throws IndexOutOfBoundsException if index is outside this array
     */
    public Object get(int index) {
        return values.get(index);
    }

    /**
     * Returns the number of fields or array items.
     *
     * @return the number of fields or array items
     */
    public int size() {
        return values.size();
    }

    /**
     * Returns a read-only iterator over the current array items.
     *
     * @return an iterator that does not support removal
     */
    public Iterator<Object> iterator() {
        return Collections.unmodifiableList(values).iterator();
    }

    /**
     * Returns a summary that does not expose credentials or payload values.
     *
     * @return a summary that does not expose credentials or payload values
     */
    public String toString() {
        return "DataArray[size=" + size() + "]";
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray addBoolean(boolean value) {
        return add(value);
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray addByte(byte value) {
        return add(value);
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray addShort(short value) {
        return add(value);
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray addInteger(int value) {
        return add(value);
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray addLong(long value) {
        return add(value);
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray addFloat(float value) {
        return add(value);
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray addDouble(double value) {
        return add(value);
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray addString(String value) {
        return add(value);
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray addMap(DataMap value) {
        return add(value);
    }

    /**
     * Appends an item and returns this mutable array. Typed methods preserve the intended Zero scalar
     * width; MessagePack can normalize integer widths.
     *
     * @param value value to store or configure; see the method contract for accepted types
     * @return this array for fluent construction
     */
    public DataArray addArray(DataArray value) {
        return add(value);
    }

    /**
     * Reads the zero-based array item using the requested Java type. Integral getters reject floating
     * values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param index zero-based item index
     * @return the requested typed value
     * @throws IndexOutOfBoundsException if index is outside this array
     * @throws ClassCastException        if the value has an incompatible Java type
     */
    public String getString(int index) {
        return (String) get(index);
    }

    /**
     * Reads the zero-based array item using the requested Java type. Integral getters reject floating
     * values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param index zero-based item index
     * @return the requested typed value
     * @throws IndexOutOfBoundsException if index is outside this array
     * @throws ClassCastException        if the value has an incompatible Java type
     */
    public boolean getBoolean(int index) {
        return ((Boolean) get(index)).booleanValue();
    }

    /**
     * Reads the zero-based array item using the requested Java type. Integral getters reject floating
     * values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param index zero-based item index
     * @return the requested typed value
     * @throws IndexOutOfBoundsException if index is outside this array
     * @throws IllegalArgumentException  if the item is not integral or exceeds the requested range
     */
    public long getLong(int index) {
        Object value = get(index);
        if (!(value instanceof Byte
                || value instanceof Short
                || value instanceof Integer
                || value instanceof Long)) {
            throw new IllegalArgumentException("Integral item required");
        }
        return ((Number) value).longValue();
    }

    /**
     * Reads the zero-based array item using the requested Java type. Integral getters reject floating
     * values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param index zero-based item index
     * @return the requested typed value
     * @throws IndexOutOfBoundsException if index is outside this array
     * @throws IllegalArgumentException  if the item is not integral or exceeds the requested range
     */
    public int getInteger(int index) {
        long value = getLong(index);
        if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Integer overflow");
        }
        return (int) value;
    }

    /**
     * Reads the zero-based array item using the requested Java type. Integral getters reject floating
     * values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param index zero-based item index
     * @return the requested typed value
     * @throws IndexOutOfBoundsException if index is outside this array
     * @throws IllegalArgumentException  if the item is not integral or exceeds the requested range
     */
    public short getShort(int index) {
        long value = getLong(index);
        if (value < Short.MIN_VALUE || value > Short.MAX_VALUE) {
            throw new IllegalArgumentException("Short overflow");
        }
        return (short) value;
    }

    /**
     * Reads the zero-based array item using the requested Java type. Integral getters reject floating
     * values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param index zero-based item index
     * @return the nested map at the requested index, or null for an explicit null item
     * @throws IndexOutOfBoundsException if index is outside this array
     * @throws ClassCastException        if the value has an incompatible Java type
     */
    public DataMap getMap(int index) {
        return (DataMap) get(index);
    }

    /**
     * Reads the zero-based array item using the requested Java type. Integral getters reject floating
     * values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param index zero-based item index
     * @return the requested typed value
     * @throws IndexOutOfBoundsException if index is outside this array
     * @throws ClassCastException        if the value has an incompatible Java type
     */
    public DataArray getArray(int index) {
        return (DataArray) get(index);
    }
}
