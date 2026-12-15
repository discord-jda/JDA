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

package net.dv8tion.jda.test.cacheview;

import gnu.trove.iterator.TLongObjectIterator;
import gnu.trove.map.TLongObjectMap;
import gnu.trove.map.hash.TLongObjectHashMap;
import net.dv8tion.jda.api.entities.ISnowflake;
import net.dv8tion.jda.internal.utils.cache.SnowflakeArrayMap;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.*;

class SnowflakeArrayMapTest {
    @Test
    void testEmptyMap() {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();

        assertThat(map.size()).isZero();
        assertThat(map.isEmpty()).isTrue();
        assertThat(map.get(1L)).isNull();
        assertThat(map.remove(1L)).isNull();
        assertThat(map.containsKey(1L)).isFalse();
        assertThat(map.keys()).isEmpty();
        assertThat(map.valueCollection()).isEmpty();
        assertThat(map.iterator().hasNext()).isFalse();
    }

    @Test
    void testPutGetReplaceAndRemove() {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();
        Entry first = new Entry(30L, "first");
        Entry second = new Entry(10L, "second");
        Entry third = new Entry(20L, "third");

        assertThat(map.put(first.id, first)).isNull();
        assertThat(map.put(second.id, second)).isNull();
        assertThat(map.put(third.id, third)).isNull();

        assertThat(map.size()).isEqualTo(3);
        assertThat(map.keys()).containsExactly(10L, 20L, 30L);
        assertThat(map.get(20L)).isSameAs(third);

        Entry replacement = new Entry(20L, "replacement");
        assertThat(map.put(20L, replacement)).isSameAs(third);
        assertThat(map.get(20L)).isSameAs(replacement);
        assertThat(map.size()).isEqualTo(3);

        assertThat(map.putIfAbsent(20L, third)).isSameAs(replacement);
        assertThat(map.get(20L)).isSameAs(replacement);

        assertThat(map.remove(10L)).isSameAs(second);
        assertThat(map.remove(10L)).isNull();
        assertThat(map.keys()).containsExactly(20L, 30L);

        map.clear();
        assertThat(map.isEmpty()).isTrue();
    }

    @Test
    void testRejectsInvalidEntries() {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();

        assertThatIllegalArgumentException().isThrownBy(() -> map.put(1L, new Entry(2L, "mismatch")));
        assertThatIllegalArgumentException().isThrownBy(() -> map.put(1L, null));
        assertThat(map.isEmpty()).isTrue();
    }

    @Test
    void testIteratorIsSnapshot() {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();
        for (long id = 1; id <= 5; id++) {
            map.put(id, new Entry(id, "value" + id));
        }

        TLongObjectIterator<Entry> iterator = map.iterator();
        map.remove(3L);
        map.put(6L, new Entry(6L, "value6"));

        List<Long> seen = new ArrayList<>();
        while (iterator.hasNext()) {
            iterator.advance();
            seen.add(iterator.key());
        }
        assertThat(seen).containsExactly(1L, 2L, 3L, 4L, 5L);
        assertThat(map.keys()).containsExactly(1L, 2L, 4L, 5L, 6L);
    }

    @Test
    void testIteratorRemove() {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();
        for (long id = 1; id <= 4; id++) {
            map.put(id, new Entry(id, "value" + id));
        }

        TLongObjectIterator<Entry> iterator = map.iterator();
        while (iterator.hasNext()) {
            iterator.advance();
            if (iterator.key() % 2 == 0) {
                iterator.remove();
            }
        }
        assertThat(map.keys()).containsExactly(1L, 3L);
    }

    @Test
    void testIteratorSetValue() {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();
        Entry original = new Entry(2L, "value2");
        map.put(1L, new Entry(1L, "value1"));
        map.put(2L, original);
        map.put(3L, new Entry(3L, "value3"));

        TLongObjectIterator<Entry> iterator = map.iterator();
        iterator.advance();
        iterator.advance();
        Entry replacement = new Entry(2L, "replacement");
        assertThat(iterator.setValue(replacement)).isSameAs(original);
        assertThat(iterator.value()).isSameAs(replacement);
        assertThat(map.get(2L)).isSameAs(replacement);

        iterator.advance();
        assertThat(iterator.value()).hasToString("value3");
    }

    @Test
    void testIteratorRejectsRepeatedRemove() {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();
        map.put(1L, new Entry(1L, "value1"));
        map.put(2L, new Entry(2L, "value2"));

        TLongObjectIterator<Entry> iterator = map.iterator();
        iterator.advance();
        iterator.remove();
        Entry reinserted = new Entry(1L, "reinserted");
        map.put(1L, reinserted);

        assertThatIllegalStateException().isThrownBy(iterator::remove);
        assertThatIllegalStateException().isThrownBy(() -> iterator.setValue(new Entry(1L, "value1")));
        assertThat(map.get(1L)).isSameAs(reinserted);

        iterator.advance();
        iterator.remove();
        assertThat(map.keys()).containsExactly(1L);

        Iterator<Entry> values = map.valueCollection().iterator();
        assertThatIllegalStateException().isThrownBy(values::remove);
        values.next();
        values.remove();
        assertThatIllegalStateException().isThrownBy(values::remove);
        assertThat(map.isEmpty()).isTrue();
    }

    @Test
    void testValueCollectionIsLive() {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();
        Entry first = new Entry(1L, "value1");
        map.put(1L, first);
        map.put(2L, new Entry(2L, "value2"));

        Collection<Entry> view = map.valueCollection();
        assertThat(view.remove(first)).isTrue();
        assertThat(view).hasSize(1).doesNotContain(first);
        assertThat(view.remove(first)).isFalse();

        map.put(3L, new Entry(3L, "value3"));
        assertThat(view).hasSize(2).extracting(Entry::toString).containsExactly("value2", "value3");
    }

    @Test
    void testValueCollectionRemovalsWriteThrough() {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();
        for (long id = 1; id <= 6; id++) {
            map.put(id, new Entry(id, "value" + id));
        }

        assertThat(map.valueCollection().removeIf(entry -> entry.id % 2 == 0)).isTrue();
        assertThat(map.keys()).containsExactly(1L, 3L, 5L);
        assertThat(map.valueCollection().removeIf(entry -> entry.id > 10)).isFalse();

        assertThat(map.valueCollection().remove(map.get(3L))).isTrue();
        Iterator<Entry> iterator = map.valueCollection().iterator();
        iterator.next();
        iterator.remove();
        assertThat(map.keys()).containsExactly(5L);
    }

    @Test
    void testTypedValuesAndBulkOperations() {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();
        TLongObjectMap<Entry> source = new TLongObjectHashMap<>();
        for (long id = 1; id <= 4; id++) {
            source.put(id, new Entry(id, "value" + id));
        }
        map.putAll(source);

        Entry[] values = map.values(new Entry[0]);
        assertThat(values).hasSize(4).allMatch(value -> value.getIdLong() >= 1 && value.getIdLong() <= 4);

        TLongObjectMap<Entry> copy = new TLongObjectHashMap<>(map);
        assertThat(copy).isEqualTo(source);
        assertThat(map).isEqualTo(source);

        assertThat(map.retainEntries((id, value) -> id > 2)).isTrue();
        assertThat(map.keys()).containsExactly(3L, 4L);
        assertThat(map.retainEntries((id, value) -> true)).isFalse();

        map.transformValues(value -> new Entry(value.id, value.name + "!"));
        assertThat(map.get(3L).name).isEqualTo("value3!");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> map.transformValues(value -> new Entry(value.id + 1, value.name)));
    }

    @Test
    void testBehavesLikeTroveMap() {
        Random random = new Random(42);
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();
        TLongObjectMap<Entry> reference = new TLongObjectHashMap<>();

        for (int i = 0; i < 20_000; i++) {
            long id = 1L + random.nextInt(64);
            int operation = random.nextInt(3);
            if (operation == 0) {
                Entry entry = new Entry(id, "value" + i);
                assertThat(map.put(id, entry)).isSameAs(reference.put(id, entry));
            } else if (operation == 1) {
                assertThat(map.remove(id)).isSameAs(reference.remove(id));
            } else {
                assertThat(map.get(id)).isSameAs(reference.get(id));
            }
            assertThat(map.size()).isEqualTo(reference.size());
        }
        assertThat(map).isEqualTo(reference);
    }

    @Test
    void testConcurrentReadersSeeConsistentSnapshots() throws InterruptedException {
        SnowflakeArrayMap<Entry> map = new SnowflakeArrayMap<>();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(4);

        Runnable writer = () -> {
            try {
                for (int i = 0; i < 20_000; i++) {
                    long id = 1L + (i % 50);
                    if (i % 3 == 0) {
                        map.remove(id);
                    } else {
                        map.put(id, new Entry(id, "value"));
                    }
                }
            } catch (Throwable throwable) {
                failure.compareAndSet(null, throwable);
            } finally {
                done.countDown();
            }
        };
        Runnable reader = () -> {
            try {
                for (int i = 0; i < 20_000; i++) {
                    long previous = Long.MIN_VALUE;
                    for (Entry entry : map.valueCollection()) {
                        assertThat(entry.id).isGreaterThan(previous);
                        previous = entry.id;
                    }
                    Entry entry = map.get(1L + (i % 50));
                    if (entry != null) {
                        assertThat(entry.id).isEqualTo(1L + (i % 50));
                    }
                }
            } catch (Throwable throwable) {
                failure.compareAndSet(null, throwable);
            } finally {
                done.countDown();
            }
        };

        new Thread(writer).start();
        new Thread(writer).start();
        new Thread(reader).start();
        new Thread(reader).start();
        done.await();

        assertThat(failure.get()).isNull();
    }

    private static final class Entry implements ISnowflake {
        private final long id;
        private final String name;

        private Entry(long id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public long getIdLong() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
