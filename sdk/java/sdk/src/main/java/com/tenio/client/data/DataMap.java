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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Mutable typed application map preserving explicit Zero numeric widths.
 *
 * <p>Values may be null, Java scalar wrappers, strings, DataMap, DataArray, or typed
 * primitive/string arrays. Nested containers and arrays remain caller-owned. Build on one thread
 * and do not mutate concurrently with send, which serializes before returning. Typed getters
 * require non-null fields; get returns null for absent or explicit-null fields. MessagePack may
 * normalize integer widths.
 */
public final class DataMap {

    private final Map<String, Object> values = new LinkedHashMap<>();

    /**
     * Creates an empty typed payload map.
     */
    public DataMap() {
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap put(String key, Object value) {
        if (key == null) {
            throw new IllegalArgumentException("Null key");
        }
        Values.validate(value);
        values.put(key, value);
        return this;
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putBoolean(String key, boolean value) {
        return put(key, Boolean.valueOf(value));
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putByte(String key, byte value) {
        return put(key, Byte.valueOf(value));
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putShort(String key, short value) {
        return put(key, Short.valueOf(value));
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putInteger(String key, int value) {
        return put(key, Integer.valueOf(value));
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putLong(String key, long value) {
        return put(key, Long.valueOf(value));
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putFloat(String key, float value) {
        return put(key, Float.valueOf(value));
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putDouble(String key, double value) {
        return put(key, Double.valueOf(value));
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putString(String key, String value) {
        return put(key, value);
    }

    /**
     * Returns a raw field without requiring presence or a specific Java type.
     *
     * @param key application field name
     * @return the stored value, or null for an absent or explicit-null field
     */
    public Object get(String key) {
        return values.get(key);
    }

    /**
     * Returns true if the field is present, including explicit null values.
     *
     * @param key application field name; must not be null
     * @return true if the field is present, including explicit null values
     */
    public boolean contains(String key) {
        return values.containsKey(key);
    }

    /**
     * Returns the previous field value, or null if absent.
     *
     * @param key application field name; must not be null
     * @return the previous field value, or null if absent
     */
    public Object remove(String key) {
        return values.remove(key);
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
     * Returns an unmodifiable live view of field names.
     *
     * @return an unmodifiable live view of field names
     */
    public Set<String> getKeys() {
        return Collections.unmodifiableSet(values.keySet());
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public String getString(String key) {
        return (String) required(key);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public boolean getBoolean(String key) {
        return ((Boolean) required(key)).booleanValue();
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     */
    public int getInteger(String key) {
        long n = getLong(key);
        if (n < Integer.MIN_VALUE || n > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Integer overflow");
        }
        return (int) n;
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     */
    public short getShort(String key) {
        int n = getInteger(key);
        if (n < Short.MIN_VALUE || n > Short.MAX_VALUE) {
            throw new IllegalArgumentException("Short overflow");
        }
        return (short) n;
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     */
    public long getLong(String key) {
        Object n = required(key);
        if (!(n instanceof Byte || n instanceof Short || n instanceof Integer || n instanceof Long)) {
            throw new IllegalArgumentException("Expected integral field: " + key);
        }
        return ((Number) n).longValue();
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public double getDouble(String key) {
        return ((Number) required(key)).doubleValue();
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the nested map stored under the requested field
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public DataMap getMap(String key) {
        return (DataMap) required(key);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public DataArray getArray(String key) {
        return (DataArray) required(key);
    }

    private Object required(String key) {
        Object value = get(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing field: " + key);
        }
        return value;
    }

    /**
     * Returns a summary that does not expose credentials or payload values.
     *
     * @return a summary that does not expose credentials or payload values
     */
    public String toString() {
        return "DataMap[size=" + size() + "]";
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putBooleanArray(String key, boolean[] value) {
        return put(key, value);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public boolean[] getBooleanArray(String key) {
        return (boolean[]) required(key);
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putByteArray(String key, byte[] value) {
        return put(key, value);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public byte[] getByteArray(String key) {
        return (byte[]) required(key);
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putShortArray(String key, short[] value) {
        return put(key, value);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public short[] getShortArray(String key) {
        return (short[]) required(key);
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putIntegerArray(String key, int[] value) {
        return put(key, value);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public int[] getIntegerArray(String key) {
        return (int[]) required(key);
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putLongArray(String key, long[] value) {
        return put(key, value);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public long[] getLongArray(String key) {
        return (long[]) required(key);
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putFloatArray(String key, float[] value) {
        return put(key, value);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public float[] getFloatArray(String key) {
        return (float[]) required(key);
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putDoubleArray(String key, double[] value) {
        return put(key, value);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public double[] getDoubleArray(String key) {
        return (double[]) required(key);
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putStringArray(String key, String[] value) {
        return put(key, value);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public String[] getStringArray(String key) {
        return (String[]) required(key);
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putMap(String key, DataMap value) {
        return put(key, value);
    }

    /**
     * Stores the field and returns this mutable map. Typed methods preserve Zero wire widths. Values
     * and arrays remain caller-owned until send serializes them; do not mutate concurrently.
     *
     * @param key   application field name; must not be null
     * @param value value to store or configure; see the method contract for accepted types
     * @return this map for fluent construction
     */
    public DataMap putArray(String key, DataArray value) {
        return put(key, value);
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     */
    public byte getByte(String key) {
        long n = getLong(key);
        if (n < Byte.MIN_VALUE || n > Byte.MAX_VALUE) {
            throw new IllegalArgumentException("Byte overflow");
        }
        return (byte) n;
    }

    /**
     * Reads the required non-null field using the requested Java type. Integral getters reject
     * floating values and range overflow; other incompatible types cause ClassCastException.
     *
     * @param key application field name; must not be null
     * @return the requested typed value
     * @throws IllegalArgumentException if the field is absent or null, or an integral value is
     *                                  invalid
     * @throws ClassCastException       if the value has an incompatible Java type
     */
    public float getFloat(String key) {
        return ((Number) required(key)).floatValue();
    }
}
