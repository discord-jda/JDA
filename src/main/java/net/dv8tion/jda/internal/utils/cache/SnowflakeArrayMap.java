/*
 * Copyright 2015 Austin Keener, Michael Ritter, Florian Spieß, and the JDA contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.dv8tion.jda.internal.utils.cache;

import gnu.trove.function.TObjectFunction;
import gnu.trove.iterator.TLongObjectIterator;
import gnu.trove.map.TLongObjectMap;
import gnu.trove.procedure.TLongObjectProcedure;
import gnu.trove.procedure.TLongProcedure;
import gnu.trove.procedure.TObjectProcedure;
import gnu.trove.set.TLongSet;
import gnu.trove.set.hash.TLongHashSet;
import net.dv8tion.jda.api.entities.ISnowflake;

import java.util.*;
import java.util.function.Predicate;

/**
 * Memory compact {@link TLongObjectMap} for values keyed by their own {@link ISnowflake#getIdLong() id}.
 *
 * <p>The values are kept in a single array sorted by id, and every write publishes a new array (copy-on-write).
 * An empty map only holds a reference to a shared empty array, and a map with {@code n} entries costs one
 * reference per entry, instead of the three pre-sized arrays of a {@link gnu.trove.map.hash.TLongObjectHashMap}.
 *
 * <p>This is meant for small maps that are read far more often than written, such as the permission
 * overrides of a channel. Reads never lock and always see a consistent snapshot, writes are serialized.
 * It is not suited to large maps that are written often, since every write copies the array.
 *
 * <p>Unlike the trove implementation, {@link #keySet()} returns a snapshot instead of a live view.
 * {@link #valueCollection()} is a live view, but each of its iterators, like {@link #iterator()}, walks the
 * entries present when it was created. Removals through the view or an iterator write through to the map.
 *
 * @param <V> the type of the values, which must be keyed by their own id
 */
public class SnowflakeArrayMap<V extends ISnowflake> implements TLongObjectMap<V> {
    private static final ISnowflake[] EMPTY = new ISnowflake[0];
    private static final long NO_ENTRY_KEY = 0L;

    private volatile ISnowflake[] values = EMPTY;

    @Override
    public long getNoEntryKey() {
        return NO_ENTRY_KEY;
    }

    @Override
    public int size() {
        return values.length;
    }

    @Override
    public boolean isEmpty() {
        return values.length == 0;
    }

    @Override
    public boolean containsKey(long key) {
        return indexOf(values, key) >= 0;
    }

    @Override
    public boolean containsValue(Object value) {
        for (ISnowflake element : values) {
            if (Objects.equals(element, value)) {
                return true;
            }
        }
        return false;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V get(long key) {
        ISnowflake[] snapshot = values;
        int index = indexOf(snapshot, key);
        return index >= 0 ? (V) snapshot[index] : null;
    }

    @Override
    public V put(long key, V value) {
        checkEntry(key, value);
        synchronized (this) {
            return insert(key, value, true);
        }
    }

    @Override
    public V putIfAbsent(long key, V value) {
        checkEntry(key, value);
        synchronized (this) {
            return insert(key, value, false);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public V remove(long key) {
        synchronized (this) {
            ISnowflake[] current = values;
            int index = indexOf(current, key);
            if (index < 0) {
                return null;
            }
            V previous = (V) current[index];
            if (current.length == 1) {
                values = EMPTY;
            } else {
                ISnowflake[] updated = new ISnowflake[current.length - 1];
                System.arraycopy(current, 0, updated, 0, index);
                System.arraycopy(current, index + 1, updated, index, current.length - index - 1);
                values = updated;
            }
            return previous;
        }
    }

    @Override
    public void putAll(Map<? extends Long, ? extends V> map) {
        for (Map.Entry<? extends Long, ? extends V> entry : map.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void putAll(TLongObjectMap<? extends V> map) {
        map.forEachEntry((key, value) -> {
            put(key, value);
            return true;
        });
    }

    @Override
    public void clear() {
        synchronized (this) {
            values = EMPTY;
        }
    }

    @Override
    public TLongSet keySet() {
        return new TLongHashSet(keys());
    }

    @Override
    public long[] keys() {
        ISnowflake[] snapshot = values;
        long[] keys = new long[snapshot.length];
        for (int i = 0; i < snapshot.length; i++) {
            keys[i] = snapshot[i].getIdLong();
        }
        return keys;
    }

    @Override
    public long[] keys(long[] array) {
        ISnowflake[] snapshot = values;
        long[] keys = array.length >= snapshot.length ? array : new long[snapshot.length];
        for (int i = 0; i < snapshot.length; i++) {
            keys[i] = snapshot[i].getIdLong();
        }
        return keys;
    }

    @Override
    public Collection<V> valueCollection() {
        return new ValueView();
    }

    @Override
    public Object[] values() {
        ISnowflake[] snapshot = values;
        return Arrays.copyOf(snapshot, snapshot.length, Object[].class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public V[] values(V[] array) {
        ISnowflake[] snapshot = values;
        V[] result = array.length >= snapshot.length
                ? array
                : (V[]) java.lang.reflect.Array.newInstance(array.getClass().getComponentType(), snapshot.length);
        System.arraycopy(snapshot, 0, result, 0, snapshot.length);
        if (result.length > snapshot.length) {
            result[snapshot.length] = null;
        }
        return result;
    }

    @Override
    public TLongObjectIterator<V> iterator() {
        return new SnapshotIterator(values);
    }

    @Override
    public boolean forEachKey(TLongProcedure procedure) {
        for (ISnowflake element : values) {
            if (!procedure.execute(element.getIdLong())) {
                return false;
            }
        }
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean forEachValue(TObjectProcedure<? super V> procedure) {
        for (ISnowflake element : values) {
            if (!procedure.execute((V) element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean forEachEntry(TLongObjectProcedure<? super V> procedure) {
        for (ISnowflake element : values) {
            if (!procedure.execute(element.getIdLong(), (V) element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void transformValues(TObjectFunction<V, V> function) {
        synchronized (this) {
            ISnowflake[] current = values;
            ISnowflake[] updated = current.clone();
            for (int i = 0; i < updated.length; i++) {
                V transformed = function.execute((V) updated[i]);
                checkEntry(current[i].getIdLong(), transformed);
                updated[i] = transformed;
            }
            values = updated.length == 0 ? EMPTY : updated;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean retainEntries(TLongObjectProcedure<? super V> procedure) {
        synchronized (this) {
            ISnowflake[] current = values;
            ISnowflake[] retained = new ISnowflake[current.length];
            int size = 0;
            for (ISnowflake element : current) {
                if (procedure.execute(element.getIdLong(), (V) element)) {
                    retained[size++] = element;
                }
            }
            if (size == current.length) {
                return false;
            }
            values = size == 0 ? EMPTY : Arrays.copyOf(retained, size);
            return true;
        }
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof TLongObjectMap)) {
            return false;
        }
        TLongObjectMap<?> that = (TLongObjectMap<?>) other;
        ISnowflake[] snapshot = values;
        if (that.size() != snapshot.length) {
            return false;
        }
        for (ISnowflake element : snapshot) {
            long key = element.getIdLong();
            if (!that.containsKey(key) || !Objects.equals(element, that.get(key))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        for (ISnowflake element : values) {
            long key = element.getIdLong();
            hash += (int) (key ^ (key >>> 32)) ^ element.hashCode();
        }
        return hash;
    }

    @Override
    public String toString() {
        StringJoiner joiner = new StringJoiner(", ", "{", "}");
        for (ISnowflake element : values) {
            joiner.add(element.getIdLong() + "=" + element);
        }
        return joiner.toString();
    }

    // Must be called while holding the monitor of this map
    @SuppressWarnings("unchecked")
    private V insert(long key, V value, boolean replace) {
        ISnowflake[] current = values;
        int index = indexOf(current, key);
        if (index >= 0) {
            V previous = (V) current[index];
            if (replace) {
                ISnowflake[] updated = current.clone();
                updated[index] = value;
                values = updated;
            }
            return previous;
        }
        int insertion = -(index + 1);
        ISnowflake[] updated = new ISnowflake[current.length + 1];
        System.arraycopy(current, 0, updated, 0, insertion);
        updated[insertion] = value;
        System.arraycopy(current, insertion, updated, insertion + 1, current.length - insertion);
        values = updated;
        return null;
    }

    private static void checkEntry(long key, ISnowflake value) {
        if (value == null) {
            throw new IllegalArgumentException("SnowflakeArrayMap does not accept null values");
        }
        if (value.getIdLong() != key) {
            throw new IllegalArgumentException(
                    "Key " + key + " does not match the id of the value " + value.getIdLong());
        }
    }

    // Binary search by id, same contract as Arrays#binarySearch
    private static int indexOf(ISnowflake[] array, long key) {
        int low = 0;
        int high = array.length - 1;
        while (low <= high) {
            int middle = (low + high) >>> 1;
            long middleKey = array[middle].getIdLong();
            if (middleKey < key) {
                low = middle + 1;
            } else if (middleKey > key) {
                high = middle - 1;
            } else {
                return middle;
            }
        }
        return -(low + 1);
    }

    private final class ValueView extends AbstractCollection<V> {
        @Override
        public Iterator<V> iterator() {
            SnapshotIterator iterator = new SnapshotIterator(values);
            return new Iterator<V>() {
                @Override
                public boolean hasNext() {
                    return iterator.hasNext();
                }

                @Override
                public V next() {
                    iterator.advance();
                    return iterator.value();
                }

                @Override
                public void remove() {
                    iterator.remove();
                }
            };
        }

        @Override
        public int size() {
            return values.length;
        }

        @Override
        public boolean removeIf(Predicate<? super V> filter) {
            Objects.requireNonNull(filter, "filter");
            return retainEntries((key, value) -> !filter.test(value));
        }
    }

    private class SnapshotIterator implements TLongObjectIterator<V> {
        private final ISnowflake[] snapshot;
        private int index = -1;
        private V replacement;
        private boolean removed;

        private SnapshotIterator(ISnowflake[] snapshot) {
            this.snapshot = snapshot;
        }

        @Override
        public boolean hasNext() {
            return index + 1 < snapshot.length;
        }

        @Override
        public void advance() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            index++;
            replacement = null;
            removed = false;
        }

        @Override
        public long key() {
            return current().getIdLong();
        }

        @Override
        @SuppressWarnings("unchecked")
        public V value() {
            return replacement != null ? replacement : (V) current();
        }

        @Override
        public V setValue(V value) {
            checkNotRemoved();
            V previous = put(key(), value);
            replacement = value;
            return previous;
        }

        @Override
        public void remove() {
            checkNotRemoved();
            SnowflakeArrayMap.this.remove(key());
            removed = true;
        }

        private void checkNotRemoved() {
            if (removed) {
                throw new IllegalStateException("The current entry was already removed");
            }
        }

        private ISnowflake current() {
            if (index < 0) {
                throw new IllegalStateException("advance() was not called");
            }
            return snapshot[index];
        }
    }
}
