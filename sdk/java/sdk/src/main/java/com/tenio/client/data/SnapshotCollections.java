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
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Java 7 equivalents of immutable collection copies used by Common's data classes.
 *
 * @since 1.0.0
 */
public final class SnapshotCollections {

    private SnapshotCollections() {
        throw new UnsupportedOperationException();
    }

    /**
     * Copies elements into an immutable list, rejecting null elements.
     *
     * @param <T>    element type
     * @param values source elements
     * @return detached immutable list
     */
    public static <T> List<T> list(Collection<? extends T> values) {
        List<T> copy = new ArrayList<T>();
        for (T value : values) {
            if (value == null) {
                throw new NullPointerException();
            }
            copy.add(value);
        }
        return Collections.unmodifiableList(copy);
    }

    /**
     * Copies elements into an immutable set, rejecting null elements.
     *
     * @param <T>    element type
     * @param values source elements
     * @return detached immutable set
     */
    public static <T> Set<T> set(Collection<? extends T> values) {
        return Collections.unmodifiableSet(new HashSet<T>(list(values)));
    }
}
