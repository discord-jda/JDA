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

import net.dv8tion.jda.api.entities.ISnowflake;
import net.dv8tion.jda.api.entities.channel.Channel;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.internal.utils.UnlockHook;
import net.dv8tion.jda.internal.utils.cache.ChannelCacheViewImpl;
import net.dv8tion.jda.internal.utils.cache.SnowflakeCacheViewImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CacheViewGrowthTest {
    private static final int COUNT = 1000;
    private static final long FIRST_ID = 1_300_000_000_000_000_000L;

    @Test
    void testSnowflakeCacheViewGrowsFromEmpty() {
        SnowflakeCacheViewImpl<ISnowflake> cache = new SnowflakeCacheViewImpl<>(ISnowflake.class, ISnowflake::getId);
        List<ISnowflake> elements = new ArrayList<>();
        for (int i = 0; i < COUNT; i++) {
            long id = id(i);
            elements.add(() -> id);
        }

        try (UnlockHook hook = cache.writeLock()) {
            elements.forEach(element -> cache.getMap().put(element.getIdLong(), element));
        }

        assertThat(cache.size()).isEqualTo(COUNT);
        assertThat(cache.asList()).containsExactlyInAnyOrderElementsOf(elements);
        elements.forEach(
                element -> assertThat(cache.getElementById(element.getIdLong())).isSameAs(element));

        elements.forEach(element -> cache.remove(element.getIdLong()));
        assertThat(cache.isEmpty()).isTrue();
    }

    @Test
    void testChannelCacheViewGrowsFromEmpty() {
        ChannelCacheViewImpl<Channel> cache = new ChannelCacheViewImpl<>(Channel.class);
        List<TextChannel> textChannels = new ArrayList<>();
        List<VoiceChannel> voiceChannels = new ArrayList<>();
        for (int i = 0; i < COUNT; i++) {
            textChannels.add(mockChannel(TextChannel.class, ChannelType.TEXT, id(2 * i)));
            voiceChannels.add(mockChannel(VoiceChannel.class, ChannelType.VOICE, id(2 * i + 1)));
        }

        textChannels.forEach(cache::put);
        voiceChannels.forEach(cache::put);

        assertThat(cache.size()).isEqualTo(2 * COUNT);
        assertThat(cache.ofType(TextChannel.class).asList()).containsExactlyInAnyOrderElementsOf(textChannels);
        assertThat(cache.ofType(VoiceChannel.class).asList()).containsExactlyInAnyOrderElementsOf(voiceChannels);
        textChannels.forEach(channel -> assertThat(cache.getElementById(ChannelType.TEXT, channel.getIdLong()))
                .isSameAs(channel));
        voiceChannels.forEach(
                channel -> assertThat(cache.getElementById(channel.getIdLong())).isSameAs(channel));

        textChannels.forEach(cache::remove);
        voiceChannels.forEach(cache::remove);
        assertThat(cache.isEmpty()).isTrue();
    }

    private static long id(int index) {
        // Ids of entities created a few seconds apart, like real snowflakes
        return FIRST_ID + ((long) index * 5_000L << 22) + index;
    }

    private static <T extends Channel> T mockChannel(Class<T> type, ChannelType channelType, long id) {
        T channel = mock(type);
        when(channel.getType()).thenReturn(channelType);
        when(channel.getIdLong()).thenReturn(id);
        return channel;
    }
}
