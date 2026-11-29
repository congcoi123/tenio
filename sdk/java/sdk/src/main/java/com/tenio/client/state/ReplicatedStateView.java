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

package com.tenio.client.state;

import com.tenio.client.data.DataMap;

/**
 * Client-side scalar mirror. Authentication and visibility are always enforced by the server.
 */
public final class ReplicatedStateView {

    private static final long NO_REVISION = -1L;


    private DataMap values = new DataMap();
    private long revision = NO_REVISION;
    private boolean needsSnapshot = true;

    /**
     * Creates an empty state mirror requiring an initial snapshot.
     */
    public ReplicatedStateView() {
    }

    private static DataMap copy(DataMap source) {
        DataMap copy = new DataMap();
        for (String key : source.getKeys()) {
            Object v = source.get(key);
            if (v != null && !(v instanceof String || v instanceof Number || v instanceof Boolean)) {
                throw new IllegalArgumentException("Replicated fields must be scalar");
            }
            copy.put(key, v);
        }
        return copy;
    }

    /**
     * Atomically replaces the scalar mirror and revision and clears the resynchronization flag.
     * Supplied maps are copied before storage.
     *
     * @param revision non-negative revision represented by the complete snapshot
     * @param snapshot complete scalar state snapshot, copied before storage
     */
    public synchronized void applySnapshot(long revision, DataMap snapshot) {
        if (revision < 0) {
            throw new IllegalArgumentException("revision");
        }
        values = copy(snapshot);
        this.revision = revision;
        needsSnapshot = false;
    }

    /**
     * Atomically applies only the next consecutive revision. Duplicate/older deltas are ignored; a
     * gap or reset requires a new snapshot and leaves existing values unchanged. This client mirror
     * does not authorize writes.
     *
     * @param nextRevision revision of the delta; must immediately follow the current revision
     * @param changed      scalar field updates to apply atomically
     * @param removed      names of fields removed by this delta
     * @param reset        whether the server requires a fresh snapshot instead of applying this delta
     * @return the application or resynchronization outcome
     */
    public synchronized Result applyDelta(long nextRevision, DataMap changed, String[] removed, boolean reset) {
        if (reset || needsSnapshot || nextRevision != revision + 1) {
            if (!reset && !needsSnapshot && nextRevision <= revision) {
                return Result.IGNORED;
            }
            needsSnapshot = true;
            return Result.SNAPSHOT_REQUIRED;
        }
        DataMap next = copy(values);
        DataMap updates = copy(changed);
        for (String key : updates.getKeys()) {
            next.put(key, updates.get(key));
        }
        for (String key : removed) {
            next.remove(key);
        }
        values = next;
        revision = nextRevision;
        return Result.APPLIED;
    }

    /**
     * Returns the latest applied state revision.
     *
     * @return the applied revision, or minus one before a snapshot
     */
    public synchronized long getRevision() {
        return revision;
    }

    /**
     * Tests whether an initial snapshot, missing revision or explicit reset requires
     * resynchronization.
     *
     * @return true if a new snapshot must be obtained before applying deltas
     */
    public synchronized boolean isSnapshotRequired() {
        return needsSnapshot;
    }

    /**
     * Copies the current scalar mirror so callers cannot mutate internal state.
     *
     * @return a detached scalar map
     */
    public synchronized DataMap getValues() {
        return copy(values);
    }

    /**
     * Outcome of applying a revisioned client-state delta.
     */
    public enum Result {
        /**
         * The delta was committed at the next revision.
         */
        APPLIED,
        /**
         * An already applied or older delta was ignored.
         */
        IGNORED,
        /**
         * A revision gap or reset requires a complete snapshot.
         */
        SNAPSHOT_REQUIRED
    }
}
