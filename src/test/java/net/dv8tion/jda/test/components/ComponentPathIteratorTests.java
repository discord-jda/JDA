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

package net.dv8tion.jda.test.components;

import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.overflowmenu.OverflowMenu;
import net.dv8tion.jda.api.components.overflowmenu.OverflowMenuGroup;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.section.SectionAccessoryComponentUnion;
import net.dv8tion.jda.api.components.utils.ComponentPathIterator;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.*;

public class ComponentPathIteratorTests {
    /**
     * This test only makes sure that a contributor adding a new component type is alerted
     * that this code needs to be updated if necessary.
     */
    @Test
    @SuppressWarnings("ResultOfMethodCallIgnored")
    void testIteratorIsUpdated() {
        for (Component.Type type : Component.Type.values()) {
            switch (type) {
                case UNKNOWN,
                        BUTTON,
                        STRING_SELECT,
                        TEXT_INPUT,
                        USER_SELECT,
                        ROLE_SELECT,
                        MENTIONABLE_SELECT,
                        CHANNEL_SELECT,
                        TEXT_DISPLAY,
                        THUMBNAIL,
                        MEDIA_GALLERY,
                        FILE_DISPLAY,
                        SEPARATOR,
                        LABEL,
                        FILE_UPLOAD,
                        RADIO_GROUP,
                        CHECKBOX_GROUP,
                        CHECKBOX,
                        MENU_ACTION_ITEM -> {}
                case ACTION_ROW -> {
                    ActionRow row = mock(ActionRow.class);
                    when(row.getType()).thenReturn(type);
                    ComponentPathIterator.createStream("root", Collections.singleton(row))
                            .toList();
                    verify(row, times(1)).getComponents();
                }
                case SECTION -> {
                    Section section = mock(Section.class);
                    when(section.getType()).thenReturn(type);

                    SectionAccessoryComponentUnion accessory = mock(SectionAccessoryComponentUnion.class);
                    when(section.getAccessory()).thenReturn(accessory);

                    ComponentPathIterator.createStream("root", Collections.singleton(section))
                            .toList();
                    verify(section, times(1)).getContentComponents();
                    verify(section, times(1)).getAccessory();
                }
                case CONTAINER -> {
                    Container container = mock(Container.class);
                    when(container.getType()).thenReturn(type);
                    ComponentPathIterator.createStream("root", Collections.singleton(container))
                            .toList();
                    verify(container, times(1)).getComponents();
                }
                case OVERFLOW_MENU -> {
                    var group = mock(OverflowMenuGroup.class);
                    var overflowMenu = spy(OverflowMenu.of(group));
                    ComponentPathIterator.createStream("root", Collections.singleton(overflowMenu))
                            .toList();
                    verify(overflowMenu, times(1)).getGroups();
                    verify(group, times(1)).getComponents();
                }
                default ->
                    fail(
                            "Please update this test with the new component type, then update ComponentPathIterator if necessary "
                                    + type.name());
            }
        }
    }
}
