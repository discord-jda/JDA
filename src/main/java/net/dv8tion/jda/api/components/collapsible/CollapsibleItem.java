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

package net.dv8tion.jda.api.components.collapsible;

import net.dv8tion.jda.internal.components.collapsible.CollapsibleItemImpl;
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
 * Item of a {@link Collapsible} hosting {@link CollapsibleItemChildComponent CollapsibleItemChildComponents} that can be hidden by the user.
 * It has a label, an optional description, and can be set to be expanded when the message is first displayed.
 *
 * <p>Each item can be expanded/collapsed independently, multiple can be open at the same time,
 * and their state is local to the user's client.
 *
 * <p>The label and description do not support Markdown and may be truncated in some cases.
 *
 * <p>The item does not count toward the component limit, but the components contained inside do.
 */
public interface CollapsibleItem {
    /** The maximum length a collapsible item's label can be. */
    int LABEL_MAX_LENGTH = 100;

    /** The maximum length a collapsible item's description can be. */
    int DESCRIPTION_MAX_LENGTH = 100;

    /**
     * Creates a new collapsible item with the provided label and components.
     *
     * @param  label
     *         The label
     * @param  components
     *         The components forming this item, limitless
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the label is {@code null}, blank, or longer than {@value #LABEL_MAX_LENGTH} characters</li>
     *             <li>If the collection is or contains {@code null}, or is empty</li>
     *         </ul>
     *
     * @return The new collapsible item
     */
    @Nonnull
    @CheckReturnValue
    static CollapsibleItem of(
            @Nonnull String label, @Nonnull Collection<? extends CollapsibleItemChildComponent> components) {
        return of(label, null, false, components);
    }

    /**
     * Creates a new collapsible item with the provided label and components.
     *
     * @param  label
     *         The label
     * @param  component
     *         The first component forming this item
     * @param  components
     *         The other components forming this item, limitless
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the label is {@code null}, blank, or longer than {@value #LABEL_MAX_LENGTH} characters</li>
     *             <li>If a component is {@code null}</li>
     *         </ul>
     *
     * @return The new collapsible item
     */
    @Nonnull
    @CheckReturnValue
    static CollapsibleItem of(
            @Nonnull String label,
            @Nonnull CollapsibleItemChildComponent component,
            @Nonnull CollapsibleItemChildComponent... components) {
        return of(label, null, false, component, components);
    }

    /**
     * Creates a new collapsible item with the provided label, description, expanded hint and components.
     *
     * @param  label
     *         The label
     * @param  description
     *         The description, can be {@code null}
     * @param  components
     *         The components forming this item, limitless
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the label is {@code null}, blank, or longer than {@value #LABEL_MAX_LENGTH} characters</li>
     *             <li>If the description is blank or longer than {@value #DESCRIPTION_MAX_LENGTH} characters</li>
     *             <li>If the collection is or contains {@code null}, or is empty</li>
     *         </ul>
     *
     * @return The new collapsible item
     */
    @Nonnull
    @CheckReturnValue
    static CollapsibleItem of(
            @Nonnull String label,
            @Nullable String description,
            @Nonnull Collection<? extends CollapsibleItemChildComponent> components) {
        return of(label, description, false, components);
    }

    /**
     * Creates a new collapsible item with the provided label, description and components.
     *
     * @param  label
     *         The label
     * @param  description
     *         The description, can be {@code null}
     * @param  component
     *         The first component forming this item
     * @param  components
     *         The other components forming this item, limitless
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the label is {@code null}, blank, or longer than {@value #LABEL_MAX_LENGTH} characters</li>
     *             <li>If the description is blank or longer than {@value #DESCRIPTION_MAX_LENGTH} characters</li>
     *             <li>If a component is {@code null}</li>
     *         </ul>
     *
     * @return The new collapsible item
     */
    @Nonnull
    @CheckReturnValue
    static CollapsibleItem of(
            @Nonnull String label,
            @Nullable String description,
            @Nonnull CollapsibleItemChildComponent component,
            @Nonnull CollapsibleItemChildComponent... components) {
        return of(label, description, false, component, components);
    }

    /**
     * Creates a new collapsible item with the provided label, description, expanded hint and components.
     *
     * @param  label
     *         The label
     * @param  description
     *         The description, can be {@code null}
     * @param  expanded
     *         Whether the item should be expanded <em>by default</em>, {@code false} by default
     * @param  components
     *         The components forming this item, limitless
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the label is {@code null}, blank, or longer than {@value #LABEL_MAX_LENGTH} characters</li>
     *             <li>If the description is blank or longer than {@value #DESCRIPTION_MAX_LENGTH} characters</li>
     *             <li>If the collection is or contains {@code null}, or is empty</li>
     *         </ul>
     *
     * @return The new collapsible item
     */
    @Nonnull
    @CheckReturnValue
    static CollapsibleItem of(
            @Nonnull String label,
            @Nullable String description,
            boolean expanded,
            @Nonnull Collection<? extends CollapsibleItemChildComponent> components) {
        Checks.notBlank(label, "Label");
        Checks.notLonger(label, LABEL_MAX_LENGTH, "Label");
        if (description != null) {
            Checks.notBlank(description, "Description");
            Checks.notLonger(description, DESCRIPTION_MAX_LENGTH, "Description");
        }
        Checks.noneNull(components, "Components");
        Checks.notEmpty(components, "Components");
        return new CollapsibleItemImpl(
                label,
                description,
                expanded,
                ComponentsUtil.membersToUnion(components, CollapsibleItemChildComponentUnion.class));
    }

    /**
     * Creates a new collapsible item with the provided label, description, expanded hint and components.
     *
     * @param  label
     *         The label
     * @param  description
     *         The description, can be {@code null}
     * @param  expanded
     *         Whether the item should be expanded <em>by default</em>, {@code false} by default
     * @param  component
     *         The first component forming this item
     * @param  components
     *         The other components forming this item, limitless
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the label is {@code null}, blank, or longer than {@value #LABEL_MAX_LENGTH} characters</li>
     *             <li>If the description is blank or longer than {@value #DESCRIPTION_MAX_LENGTH} characters</li>
     *             <li>If a component is {@code null}</li>
     *         </ul>
     *
     * @return The new collapsible item
     */
    @Nonnull
    @CheckReturnValue
    static CollapsibleItem of(
            @Nonnull String label,
            @Nullable String description,
            boolean expanded,
            @Nonnull CollapsibleItemChildComponent component,
            @Nonnull CollapsibleItemChildComponent... components) {
        Checks.notNull(component, "Component");
        Checks.noneNull(components, "Components");
        return of(label, description, expanded, Helpers.mergeVararg(component, components));
    }

    /**
     * Creates a new collapsible with the provided label.
     *
     * @param  label
     *         The new label
     *
     * @throws IllegalArgumentException
     *         If the label is {@code null}, blank, or longer than {@value #LABEL_MAX_LENGTH} characters
     *
     * @return The new collapsible
     */
    @Nonnull
    @CheckReturnValue
    CollapsibleItem withLabel(@Nonnull String label);

    /**
     * Creates a new collapsible with the provided description.
     *
     * @param  description
     *         The new description
     *
     * @throws IllegalArgumentException
     *         If the description is blank or longer than {@value #DESCRIPTION_MAX_LENGTH} characters
     *
     * @return The new collapsible
     */
    @Nonnull
    @CheckReturnValue
    CollapsibleItem withDescription(@Nullable String description);

    /**
     * Creates a new collapsible with the provided <em>default</em> expanded status.
     *
     * @param  expanded
     *         Whether the new collapsible should be expanded by default, {@code false} by default
     *
     * @return The new collapsible
     */
    @Nonnull
    @CheckReturnValue
    CollapsibleItem withExpanded(boolean expanded);

    /**
     * Creates a new collapsible that's expanded <em>by default</em>.
     *
     * @return The new collapsible
     */
    @Nonnull
    @CheckReturnValue
    default CollapsibleItem asExpanded() {
        return withExpanded(true);
    }

    /**
     * Creates a new collapsible that's collapsed <em>by default</em>.
     *
     * @return The new collapsible
     */
    @Nonnull
    @CheckReturnValue
    default CollapsibleItem asCollapsed() {
        return withExpanded(false);
    }

    /**
     * Creates a new collapsible with the provided components.
     *
     * @param  components
     *         The new components, limitless
     *
     * @throws IllegalArgumentException
     *         If the collection is or contains {@code null}, or is empty
     *
     * @return The new collapsible
     */
    @Nonnull
    @CheckReturnValue
    CollapsibleItem withComponents(@Nonnull Collection<? extends CollapsibleItemChildComponent> components);

    /**
     * Creates a new collapsible with the provided components.
     *
     * @param  component
     *         The first new component
     * @param  components
     *         The other new components, limitless
     *
     * @throws IllegalArgumentException
     *         If {@code null} is passed
     *
     * @return The new collapsible
     */
    @Nonnull
    @CheckReturnValue
    default CollapsibleItem withComponents(
            @Nonnull CollapsibleItemChildComponent component, @Nonnull CollapsibleItemChildComponent... components) {
        Checks.notNull(component, "Component");
        Checks.noneNull(components, "Components");
        return withComponents(Helpers.mergeVararg(component, components));
    }

    /**
     * The label of the collapsible item.
     *
     * @return The label
     */
    @Nonnull
    String getLabel();

    /**
     * The description of the collapsible item, if set.
     *
     * @return The description or {@code null}
     */
    @Nullable
    String getDescription();

    /**
     * Whether this collapsible item should be expanded <em>by default</em>.
     *
     * @return {@code true} if this item is expanded by default
     */
    boolean isExpanded();

    /**
     * The <b>immutable</b> list of components in this collapsible item.
     *
     * @return Immutable {@link List} of {@link CollapsibleItemChildComponentUnion}
     */
    @Nonnull
    @Unmodifiable
    List<CollapsibleItemChildComponentUnion> getComponents();
}
