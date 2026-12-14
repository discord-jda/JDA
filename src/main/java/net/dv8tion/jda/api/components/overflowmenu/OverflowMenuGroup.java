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

import net.dv8tion.jda.api.components.IComponentUnion;
import net.dv8tion.jda.internal.components.overflowmenu.OverflowMenuGroupImpl;
import net.dv8tion.jda.internal.components.utils.ComponentsUtil;
import net.dv8tion.jda.internal.utils.Checks;
import net.dv8tion.jda.internal.utils.Helpers;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collection;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Groups up to {@value #MAX_COMPONENTS} {@link OverflowMenuGroupChildComponent} together,
 * with an optional label at the top. Groups also automatically have a separator between them.
 *
 * <p>This does not count toward the component limit, but the contained components do.
 *
 * @see OverflowMenu
 */
public interface OverflowMenuGroup {
    /**
     * How long a group's label can be.
     */
    int LABEL_MAX_LENGTH = 80;

    /**
     * How many components can be in a group.
     */
    int MAX_COMPONENTS = 8;

    /**
     * Creates a new group with the provided components.
     *
     * @param  component
     *         The first component of the group
     * @param  components
     *         The other components in the group, up to {@value #MAX_COMPONENTS} - 1
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If {@code null} is passed</li>
     *             <li>If there is more than {@value #MAX_COMPONENTS} components</li>
     *             <li>If one of the components is {@linkplain IComponentUnion#isUnknownComponent() unknown}</li>
     *         </ul>
     *
     * @return The new group
     */
    @Nonnull
    @CheckReturnValue
    static OverflowMenuGroup of(
            @Nonnull OverflowMenuGroupChildComponent component,
            @Nonnull OverflowMenuGroupChildComponent... components) {
        return of(null, component, components);
    }

    /**
     * Creates a new group with the provided components.
     *
     * @param  components
     *         The components in the group, up to {@value #MAX_COMPONENTS}
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If {@code null} is passed</li>
     *             <li>If the collection is empty</li>
     *             <li>If there is more than {@value #MAX_COMPONENTS} components</li>
     *             <li>If one of the components is {@linkplain IComponentUnion#isUnknownComponent() unknown}</li>
     *         </ul>
     *
     * @return The new group
     */
    @Nonnull
    @CheckReturnValue
    static OverflowMenuGroup of(@Nonnull Collection<? extends OverflowMenuGroupChildComponent> components) {
        return of(null, components);
    }

    /**
     * Creates a new group with the provided label and components.
     *
     * @param  label
     *         The label to display, can be {@code null}
     * @param  component
     *         The first component of the group
     * @param  components
     *         The other components in the group, up to {@value #MAX_COMPONENTS} - 1
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the label is blank or longer than {@value #LABEL_MAX_LENGTH} characters</li>
     *             <li>If the components is or contains {@code null}</li>
     *             <li>If there is more than {@value #MAX_COMPONENTS} components</li>
     *             <li>If one of the components is {@linkplain IComponentUnion#isUnknownComponent() unknown}</li>
     *         </ul>
     *
     * @return The new group
     */
    @Nonnull
    @CheckReturnValue
    static OverflowMenuGroup of(
            @Nullable String label,
            @Nonnull OverflowMenuGroupChildComponent component,
            @Nonnull OverflowMenuGroupChildComponent... components) {
        Checks.notNull(component, "Component");
        Checks.noneNull(components, "Components");
        return of(label, Helpers.mergeVararg(component, components));
    }

    /**
     * Creates a new group with the provided label and components.
     *
     * @param  label
     *         The label to display, can be {@code null}
     * @param  components
     *         The components in the group, up to {@value #MAX_COMPONENTS}
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the label is blank or longer than {@value #LABEL_MAX_LENGTH} characters</li>
     *             <li>If the collection is or contains {@code null}</li>
     *             <li>If the collection is empty</li>
     *             <li>If there is more than {@value #MAX_COMPONENTS} components</li>
     *             <li>If one of the components is {@linkplain IComponentUnion#isUnknownComponent() unknown}</li>
     *         </ul>
     *
     * @return The new group
     */
    @Nonnull
    @CheckReturnValue
    static OverflowMenuGroup of(
            @Nullable String label, @Nonnull Collection<? extends OverflowMenuGroupChildComponent> components) {
        if (label != null) {
            Checks.notBlank(label, "Label");
            Checks.notLonger(label, LABEL_MAX_LENGTH, "Label");
        }
        Checks.notEmpty(components, "Components");
        Checks.noneNull(components, "Components");
        Checks.checkMaxSize(components, "Overflow menu groups can contain at most %d components", MAX_COMPONENTS);
        return new OverflowMenuGroupImpl(
                label, ComponentsUtil.membersToUnion(components, OverflowMenuGroupChildComponentUnion.class));
    }

    /**
     * Creates a new instance with the provided label, or {@code null} to remove it.
     *
     * @param  label
     *         The label to use, can be {@code null}
     *
     * @throws IllegalArgumentException
     *         If the provided label is blank, or longer than {@value #LABEL_MAX_LENGTH} characters
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    OverflowMenuGroup withLabel(@Nullable String label);

    /**
     * Creates a new instance with the provided components.
     *
     * @param  components
     *         The new components to use
     *
     * @throws IllegalArgumentException
     *         If the provided components is or contains {@code null}, if it is empty, or if there is more than {@value #MAX_COMPONENTS} components.
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    OverflowMenuGroup withComponents(@Nonnull Collection<? extends OverflowMenuGroupChildComponent> components);

    /**
     * Creates a new instance with the provided components.
     *
     * @param  component
     *         The first new component to use
     * @param  components
     *         The other new components to use
     *
     * @throws IllegalArgumentException
     *         If the provided components is or contains {@code null}, or if there is more than {@value #MAX_COMPONENTS} components.
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    default OverflowMenuGroup withComponents(
            @Nonnull OverflowMenuGroupChildComponent component,
            @Nonnull OverflowMenuGroupChildComponent... components) {
        Checks.notNull(component, "Component");
        Checks.noneNull(components, "Components");
        return withComponents(Helpers.mergeVararg(component, components));
    }

    /**
     * The label of this group, {@code null} if unset.
     *
     * @return The label or {@code null}
     */
    @Nullable
    String getLabel();

    /**
     * The <b>immutable</b> list of components in this group.
     *
     * @return Immutable {@link List} of {@link OverflowMenuGroupChildComponentUnion}
     */
    @Nonnull
    @Unmodifiable
    List<OverflowMenuGroupChildComponentUnion> getComponents();
}
