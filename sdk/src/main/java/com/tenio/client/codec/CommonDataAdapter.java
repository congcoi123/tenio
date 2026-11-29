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

import com.tenio.client.data.DataArray;
import com.tenio.client.data.DataMap;
import com.tenio.client.data.msgpack.element.MsgPackMap;
import com.tenio.client.data.zero.ZeroArray;
import com.tenio.client.data.zero.ZeroElement;
import com.tenio.client.data.zero.ZeroMap;
import com.tenio.client.data.zero.ZeroType;
import com.tenio.client.data.zero.utility.ZeroUtility;

import java.io.IOException;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Container conversion only; all binary serialization belongs to the ported Common code.
 */
final class CommonDataAdapter {

    private CommonDataAdapter() {
        throw new UnsupportedOperationException();
    }

    static Object toZero(Object value, int depth, IdentityHashMap<Object, Boolean> visiting) throws IOException {
        if (value instanceof ZeroMap || value instanceof ZeroArray) {
            return value;
        }
        if (value instanceof DataMap) {
            CodecSupport.enter(value, depth, visiting);
            try {
                ZeroMap result = ZeroUtility.newZeroMap();
                DataMap source = (DataMap) value;
                for (String key : source.getKeys()) {
                    result.putZeroElement(key, element(source.get(key), depth + 1, visiting));
                }
                return result;
            } finally {
                visiting.remove(value);
            }
        }
        if (value instanceof DataArray) {
            CodecSupport.enter(value, depth, visiting);
            try {
                ZeroArray result = ZeroUtility.newZeroArray();
                for (Object item : (DataArray) value) {
                    result.addZeroElement(element(item, depth + 1, visiting));
                }
                return result;
            } finally {
                visiting.remove(value);
            }
        }
        return value;
    }

    private static ZeroElement element(Object value, int depth, IdentityHashMap<Object, Boolean> visiting) throws IOException {
        Object converted = toZero(value, depth, visiting);
        ZeroType type;
        if (converted == null) {
            type = ZeroType.NULL;
        } else if (converted instanceof Boolean) {
            type = ZeroType.BOOLEAN;
        } else if (converted instanceof Byte) {
            type = ZeroType.BYTE;
        } else if (converted instanceof Short) {
            type = ZeroType.SHORT;
        } else if (converted instanceof Integer) {
            type = ZeroType.INTEGER;
        } else if (converted instanceof Long) {
            type = ZeroType.LONG;
        } else if (converted instanceof Float) {
            type = ZeroType.FLOAT;
        } else if (converted instanceof Double) {
            type = ZeroType.DOUBLE;
        } else if (converted instanceof String) {
            type = ZeroType.STRING;
        } else if (converted instanceof ZeroMap) {
            type = ZeroType.ZERO_MAP;
        } else if (converted instanceof ZeroArray) {
            type = ZeroType.ZERO_ARRAY;
        } else if (converted instanceof byte[]) {
            type = ZeroType.BYTE_ARRAY;
        } else {
            Class<?> component = converted.getClass().getComponentType();
            CodecSupport.require(component != null, "Unsupported Zero value");
            if (component == Boolean.TYPE) {
                type = ZeroType.BOOLEAN_ARRAY;
            } else if (component == Short.TYPE) {
                type = ZeroType.SHORT_ARRAY;
            } else if (component == Integer.TYPE) {
                type = ZeroType.INTEGER_ARRAY;
            } else if (component == Long.TYPE) {
                type = ZeroType.LONG_ARRAY;
            } else if (component == Float.TYPE) {
                type = ZeroType.FLOAT_ARRAY;
            } else if (component == Double.TYPE) {
                type = ZeroType.DOUBLE_ARRAY;
            } else if (component == String.class) {
                type = ZeroType.STRING_ARRAY;
            } else {
                throw new IOException("Unsupported Zero array");
            }
            Collection<Object> items = new ArrayList<>();
            for (int i = 0; i < Array.getLength(converted); i++) {
                items.add(Array.get(converted, i));
            }
            converted = items;
        }
        return ZeroUtility.newZeroElement(type, converted);
    }

    static Object fromZero(Object value) {
        if (value instanceof ZeroMap) {
            ZeroMap source = (ZeroMap) value;
            DataMap result = new DataMap();
            for (String key : source.getKeys()) {
                result.put(key, fromElement(source.getZeroElement(key)));
            }
            return result;
        }
        if (value instanceof ZeroArray) {
            DataArray result = new DataArray();
            for (ZeroElement zeroElement : (ZeroArray) value) {
                result.add(fromElement(zeroElement));
            }
            return result;
        }
        return value;
    }

    private static Object fromElement(ZeroElement element) {
        Object value = element.getData();
        if (!(value instanceof Collection<?>)) {
            return fromZero(value);
        }
        Class<?> type;
        switch (element.getType()) {
            case BOOLEAN_ARRAY:
                type = Boolean.TYPE;
                break;
            case SHORT_ARRAY:
                type = Short.TYPE;
                break;
            case INTEGER_ARRAY:
                type = Integer.TYPE;
                break;
            case LONG_ARRAY:
                type = Long.TYPE;
                break;
            case FLOAT_ARRAY:
                type = Float.TYPE;
                break;
            case DOUBLE_ARRAY:
                type = Double.TYPE;
                break;
            case STRING_ARRAY:
                type = String.class;
                break;
            default:
                return value;
        }
        Collection<?> items = (Collection<?>) value;
        Object result = Array.newInstance(type, items.size());
        int index = 0;
        for (Object item : items) {
            Array.set(result, index++, item);
        }
        return result;
    }

    static Object toMessagePack(Object value, int depth, IdentityHashMap<Object, Boolean> visiting) throws IOException {
        if (value instanceof MsgPackMap) {
            return value;
        }
        if (value instanceof DataMap) {
            CodecSupport.enter(value, depth, visiting);
            try {
                DataMap source = (DataMap) value;
                MsgPackMap result = MsgPackMap.newInstance();
                for (String key : source.getKeys()) {
                    result.put(key, toMessagePack(source.get(key), depth + 1, visiting));
                }
                return result;
            } finally {
                visiting.remove(value);
            }
        }
        if (value instanceof DataArray) {
            CodecSupport.enter(value, depth, visiting);
            try {
                ArrayList<Object> result = new ArrayList<>();
                for (Object item : (DataArray) value) {
                    result.add(toMessagePack(item, depth + 1, visiting));
                }
                return result;
            } finally {
                visiting.remove(value);
            }
        }
        return value;
    }

    static Object fromMessagePack(Object value) {
        if (value instanceof Map<?, ?>) {
            DataMap result = new DataMap();
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                result.put((String) entry.getKey(), fromMessagePack(entry.getValue()));
            }
            return result;
        }
        if (value != null && value.getClass().isArray() && !(value instanceof byte[])) {
            DataArray result = new DataArray();
            for (int i = 0; i < Array.getLength(value); i++) {
                result.add(fromMessagePack(Array.get(value, i)));
            }
            return result;
        }
        return value;
    }
}
