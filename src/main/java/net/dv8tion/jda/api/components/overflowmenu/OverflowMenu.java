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

package net.dv8tion.jda.api.components.overflowmenu;

import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.IComponentUnion;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.actionrow.ActionRowChildComponent;
import net.dv8tion.jda.api.components.attribute.IDisableable;
import net.dv8tion.jda.api.components.replacer.ComponentReplacer;
import net.dv8tion.jda.api.components.replacer.IReplaceable;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.section.SectionAccessoryComponent;
import net.dv8tion.jda.api.utils.messages.MessageRequest;
import net.dv8tion.jda.internal.components.overflowmenu.OverflowMenuImpl;
import net.dv8tion.jda.internal.components.utils.ComponentsUtil;
import net.dv8tion.jda.internal.utils.Checks;
import net.dv8tion.jda.internal.utils.Helpers;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Small button-looking component with three dots,
 * when clicked, displays a pop-up with {@link net.dv8tion.jda.api.components.menu.MenuActionItem MenuActionItems} organized in {@link OverflowMenuGroup OverflowMenuGroups}.
 *
 * <p>They can be added in an {@link ActionRow}, or in a {@link Section} as an accessory.
 *
 * <p><b>Requirements:</b> {@linkplain MessageRequest#useComponentsV2() Components V2} needs to be enabled!
 *
 * <h2>Example</h2>
 *
 * {@snippet lang=java:
 * OverflowMenu.of(
 *     OverflowMenuGroup.of(
 *         // <-- Could optionally use a label
 *         MenuActionItem.ofDefault("edit", "Edit", Emoji.fromUnicode("U+270F"), "A default item with a description and an emoji"),
 *         MenuActionItem.ofDanger("delete", "Delete", Emoji.fromUnicode("U+1F5D1"), null)
 *     ),
 *    OverflowMenuGroup.of(
 *         "A labelled group!",
 *         MenuActionItem.ofDefault("disabled", "Disabled item").asDisabled(),
 *         MenuActionItem.ofLink("https://discord.com", "Open discord.com")
 *    )
 * )
 * }
 *
 * <br>
 * <img alt="OverflowMenu example" src="data:image/webp;base64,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" />
 */
public interface OverflowMenu extends ActionRowChildComponent, SectionAccessoryComponent, IReplaceable, IDisableable {
    /**
     * How many groups an overflow menu can have.
     */
    int MAX_GROUPS = 8;

    /**
     * Creates a new overflow menu with the provided groups.
     *
     * @param  group
     *         The first group of the menu
     * @param  groups
     *         The other groups of the menu, up to {@value #MAX_GROUPS} - 1
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If {@code null} is passed</li>
     *             <li>If there is more than {@value #MAX_GROUPS} groups</li>
     *         </ul>
     *
     * @return The new overflow menu
     */
    @Nonnull
    @CheckReturnValue
    static OverflowMenu of(@Nonnull OverflowMenuGroup group, @Nonnull OverflowMenuGroup... groups) {
        Checks.notNull(group, "Group");
        Checks.noneNull(groups, "Groups");
        return of(Helpers.mergeVararg(group, groups));
    }

    /**
     * Creates a new overflow menu with the provided groups.
     *
     * @param  groups
     *         The groups of the menu, up to {@value #MAX_GROUPS}
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If {@code null} is passed</li>
     *             <li>If the collection is empty</li>
     *             <li>If there is more than {@value #MAX_GROUPS} groups</li>
     *         </ul>
     *
     * @return The new overflow menu
     */
    @Nonnull
    @CheckReturnValue
    static OverflowMenu of(@Nonnull Collection<? extends OverflowMenuGroup> groups) {
        Checks.notEmpty(groups, "Groups");
        Checks.noneNull(groups, "Groups");
        Checks.checkMaxSize(groups, "Overflow menus can contain at most %d groups", MAX_GROUPS);
        return new OverflowMenuImpl(groups);
    }

    /**
     * Creates a new overflow menu with the provided label and components, in a single group.
     *
     * @param  label
     *         The label to display, can be {@code null}
     * @param  component
     *         The first component of the group
     * @param  components
     *         The other components in the group, up to {@value OverflowMenuGroup#MAX_COMPONENTS} - 1
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the label is blank or longer than {@value OverflowMenuGroup#LABEL_MAX_LENGTH} characters</li>
     *             <li>If the components is or contains {@code null}</li>
     *             <li>If there is more than {@value OverflowMenuGroup#MAX_COMPONENTS} components</li>
     *             <li>If one of the components is {@linkplain IComponentUnion#isUnknownComponent() unknown}</li>
     *         </ul>
     *
     * @return The new overflow menu
     */
    @Nonnull
    @CheckReturnValue
    static OverflowMenu ofSingleGroup(
            @Nullable String label,
            @Nonnull OverflowMenuGroupChildComponent component,
            @Nonnull OverflowMenuGroupChildComponent... components) {
        return of(Collections.singleton(OverflowMenuGroup.of(label, component, components)));
    }

    /**
     * Creates a new overflow menu with the provided label and components, in a single group.
     *
     * @param  label
     *         The label to display, can be {@code null}
     * @param  components
     *         The components in the group, up to {@value OverflowMenuGroup#MAX_COMPONENTS}
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the label is blank or longer than {@value OverflowMenuGroup#LABEL_MAX_LENGTH} characters</li>
     *             <li>If the collection is or contains {@code null}</li>
     *             <li>If the collection is empty</li>
     *             <li>If there is more than {@value OverflowMenuGroup#MAX_COMPONENTS} components</li>
     *             <li>If one of the components is {@linkplain IComponentUnion#isUnknownComponent() unknown}</li>
     *         </ul>
     *
     * @return The new overflow menu
     */
    @Nonnull
    @CheckReturnValue
    static OverflowMenu ofSingleGroup(
            @Nullable String label, @Nonnull Collection<? extends OverflowMenuGroupChildComponent> components) {
        return of(Collections.singleton(OverflowMenuGroup.of(label, components)));
    }

    /**
     * Creates a new overflow menu with the provided components, in a single group.
     *
     * @param  component
     *         The first component of the group
     * @param  components
     *         The other components in the group, up to {@value OverflowMenuGroup#MAX_COMPONENTS} - 1
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If {@code null} is passed</li>
     *             <li>If there is more than {@value OverflowMenuGroup#MAX_COMPONENTS} components</li>
     *             <li>If one of the components is {@linkplain IComponentUnion#isUnknownComponent() unknown}</li>
     *         </ul>
     *
     * @return The new overflow menu
     */
    @Nonnull
    @CheckReturnValue
    static OverflowMenu ofSingleGroup(
            @Nonnull OverflowMenuGroupChildComponent component,
            @Nonnull OverflowMenuGroupChildComponent... components) {
        return of(Collections.singleton(OverflowMenuGroup.of(component, components)));
    }

    /**
     * Creates a new overflow menu with the provided components, in a single group.
     *
     * @param  components
     *         The components in the group, up to {@value OverflowMenuGroup#MAX_COMPONENTS}
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If {@code null} is passed</li>
     *             <li>If the collection is empty</li>
     *             <li>If there is more than {@value OverflowMenuGroup#MAX_COMPONENTS} components</li>
     *             <li>If one of the components is {@linkplain IComponentUnion#isUnknownComponent() unknown}</li>
     *         </ul>
     *
     * @return The new overflow menu
     */
    @Nonnull
    @CheckReturnValue
    static OverflowMenu ofSingleGroup(@Nonnull Collection<? extends OverflowMenuGroupChildComponent> components) {
        return of(Collections.singleton(OverflowMenuGroup.of(components)));
    }

    @Override
    default boolean isMessageCompatible() {
        if (!getType().isMessageCompatible()) {
            return false;
        }

        return ComponentsUtil.createChildrenStream(this).allMatch(Component::isMessageCompatible);
    }

    @Override
    default boolean isModalCompatible() {
        if (!getType().isModalCompatible()) {
            return false;
        }

        return ComponentsUtil.createChildrenStream(this).allMatch(Component::isModalCompatible);
    }

    @Nonnull
    @Override
    @CheckReturnValue
    OverflowMenu replace(@Nonnull ComponentReplacer replacer);

    @Override
    default boolean isDisabled() {
        return ComponentsUtil.createChildrenStream(this)
                .filter(IDisableable.class::isInstance)
                .map(IDisableable.class::cast)
                .allMatch(IDisableable::isDisabled);
    }

    @Override
    default boolean isEnabled() {
        return ComponentsUtil.createChildrenStream(this)
                .filter(IDisableable.class::isInstance)
                .map(IDisableable.class::cast)
                .allMatch(IDisableable::isEnabled);
    }

    @Nonnull
    @Override
    @CheckReturnValue
    default OverflowMenu withDisabled(boolean disabled) {
        return replace(ComponentReplacer.of(IDisableable.class, c -> true, c -> c.withDisabled(disabled)));
    }

    @Nonnull
    @Override
    @CheckReturnValue
    default OverflowMenu asDisabled() {
        return (OverflowMenu) IDisableable.super.asDisabled();
    }

    @Nonnull
    @Override
    @CheckReturnValue
    default OverflowMenu asEnabled() {
        return (OverflowMenu) IDisableable.super.asEnabled();
    }

    @Nonnull
    @Override
    @CheckReturnValue
    OverflowMenu withUniqueId(int uniqueId);

    /**
     * Creates a new instance with the provided groups.
     *
     * @param  groups
     *         The new groups to use
     *
     * @throws IllegalArgumentException
     *         If the provided groups is or contains {@code null}, if it is empty, or if there is more than {@value #MAX_GROUPS} groups.
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    OverflowMenu withGroups(@Nonnull Collection<? extends OverflowMenuGroup> groups);

    /**
     * Creates a new instance with the provided groups.
     *
     * @param  group
     *         The first new group to use
     * @param  groups
     *         The other new group to use
     *
     * @throws IllegalArgumentException
     *         If the provided groups is or contains {@code null}, or if there is more than {@value #MAX_GROUPS} groups.
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    default OverflowMenu withGroups(@Nonnull OverflowMenuGroup group, @Nonnull OverflowMenuGroup... groups) {
        Checks.notNull(group, "Group");
        Checks.noneNull(groups, "Groups");
        return withGroups(Helpers.mergeVararg(group, groups));
    }

    /**
     * The <b>immutable</b> list of groups in this overflow menu.
     *
     * @return Immutable {@link List} of {@link OverflowMenuGroup}
     */
    @Nonnull
    @Unmodifiable
    List<OverflowMenuGroup> getGroups();
}
