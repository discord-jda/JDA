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

package net.dv8tion.jda.test.util;

import net.dv8tion.jda.internal.utils.IOUtil;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class IOUtilTest {
    @CsvSource(
            value = {
                "wss://media.discord.com;wss://media.discord.com?query=true",
                "media.discord.com;media.discord.com?query=true",
                "media.discord.com/some/path;media.discord.com/some/path?query=true",
                "https://media.discord.com/some/path;https://media.discord.com/some/path?query=true",
            },
            delimiter = ';')
    @ParameterizedTest
    void testAddQuery(String inputUrl, String expectedUrl) {
        assertThat(IOUtil.addQuery(inputUrl, "query", "true")).isEqualTo(expectedUrl);
    }
}
