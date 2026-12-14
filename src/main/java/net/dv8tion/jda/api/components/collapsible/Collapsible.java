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

import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.attribute.IDisableable;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.replacer.ComponentReplacer;
import net.dv8tion.jda.api.components.replacer.IReplaceable;
import net.dv8tion.jda.api.utils.messages.MessageRequest;
import net.dv8tion.jda.internal.components.collapsible.CollapsibleImpl;
import net.dv8tion.jda.internal.components.utils.ComponentsUtil;
import net.dv8tion.jda.internal.utils.Checks;
import net.dv8tion.jda.internal.utils.Helpers;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collection;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Component hosting up to {@value #MAX_ITEMS} {@link CollapsibleItem}.
 *
 * <p>They can be placed in a {@link net.dv8tion.jda.api.entities.Message Message} or a {@link net.dv8tion.jda.api.components.container.Container Container},
 * and cannot be nested.
 *
 * <p><b>Requirements:</b> {@linkplain MessageRequest#useComponentsV2() Components V2} needs to be enabled!
 *
 * <h2>Example</h2>
 *
 * {@snippet lang="java":
 * Container.of(
 *         TextDisplay.of("Here is a collapsible inside a container:"),
 *         Collapsible.of(
 *                 CollapsibleItem.of("Getting started", "How to use the collapsible component", true,
 *                         TextDisplay.of("This item is expanded by default. Collapsibles can hold text, media and more.")
 *                 ),
 *                 CollapsibleItem.of("Interactive components",
 *                         TextDisplay.of("Buttons work inside collapsible items:"),
 *                         ActionRow.of(
 *                                 Button.primary("click", "Clicked!")
 *                         )
 *                 )
 *         )
 * )
 * }
 *
 * <img alt="Collapsible example" src="data:image/webp;base64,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" />
 *
 * @see CollapsibleItem
 */
public interface Collapsible extends MessageTopLevelComponent, ContainerChildComponent, IReplaceable, IDisableable {
    /**
     * The maximum number of items a collapsible can have.
     */
    int MAX_ITEMS = 10;

    /**
     * Constructs a new collapsible from the given items.
     *
     * @param  items
     *         The items, up to {@value #MAX_ITEMS}
     *
     * @throws IllegalArgumentException
     *         If {@code null} is passed, the collection is empty, or there is more than {@value #MAX_ITEMS} items
     *
     * @return The new collapsible
     */
    @Nonnull
    static Collapsible of(@Nonnull Collection<? extends CollapsibleItem> items) {
        Checks.noneNull(items, "Items");
        Checks.notEmpty(items, "Items");
        Checks.checkMaxSize(items, "A collapsible can have at most %d items!", MAX_ITEMS);
        return new CollapsibleImpl(items);
    }

    /**
     * Constructs a new collapsible from the given items.
     *
     * @param  item
     *         The first item
     * @param  items
     *         Additional items, up to {@value #MAX_ITEMS} - 1
     *
     * @throws IllegalArgumentException
     *         If {@code null} is passed, or there is more than {@value #MAX_ITEMS} items
     *
     * @return The new collapsible
     */
    @Nonnull
    static Collapsible of(@Nonnull CollapsibleItem item, @Nonnull CollapsibleItem... items) {
        Checks.notNull(item, "Item");
        Checks.noneNull(items, "Items");
        return of(Helpers.mergeVararg(item, items));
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
    Collapsible replace(@Nonnull ComponentReplacer replacer);

    @Nonnull
    @Override
    @CheckReturnValue
    Collapsible withUniqueId(int uniqueId);

    /**
     * Creates a new collapsible with the specified items.
     *
     * @param  items
     *         The new items
     *
     * @throws IllegalArgumentException
     *         If {@code null} is passed, the collection is empty, or there is more than {@value #MAX_ITEMS} items
     *
     * @return The new collapsible
     */
    @Nonnull
    @CheckReturnValue
    Collapsible withItems(@Nonnull Collection<? extends CollapsibleItem> items);

    /**
     * Creates a new collapsible with the specified items.
     *
     * @param  item
     *         The first new item
     * @param  items
     *         Additional new items
     *
     * @throws IllegalArgumentException
     *         If {@code null} is passed, or there is more than {@value #MAX_ITEMS} items
     *
     * @return The new collapsible
     */
    @Nonnull
    @CheckReturnValue
    default Collapsible withItems(@Nonnull CollapsibleItem item, @Nonnull CollapsibleItem... items) {
        Checks.notNull(item, "Item");
        Checks.notNull(items, "Items");
        return withItems(Helpers.mergeVararg(item, items));
    }

    @Nonnull
    @Override
    @CheckReturnValue
    default Collapsible withDisabled(boolean disabled) {
        return replace(ComponentReplacer.of(IDisableable.class, c -> true, c -> c.withDisabled(disabled)));
    }

    @Nonnull
    @Override
    @CheckReturnValue
    default Collapsible asDisabled() {
        return (Collapsible) IDisableable.super.asDisabled();
    }

    @Nonnull
    @Override
    @CheckReturnValue
    default Collapsible asEnabled() {
        return (Collapsible) IDisableable.super.asEnabled();
    }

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

    /**
     * Returns an immutable list with the items contained by this collapsible.
     *
     * @return Immutable {@link List} of {@link CollapsibleItem} in this collapsible
     */
    @Nonnull
    @Unmodifiable
    List<CollapsibleItem> getItems();
}
