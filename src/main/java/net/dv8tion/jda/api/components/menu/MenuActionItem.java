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

package net.dv8tion.jda.api.components.menu;

import net.dv8tion.jda.api.components.ActionComponent;
import net.dv8tion.jda.api.components.overflowmenu.OverflowMenu;
import net.dv8tion.jda.api.components.overflowmenu.OverflowMenuGroupChildComponent;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.emoji.EmojiUnion;
import net.dv8tion.jda.api.events.interaction.component.MenuActionItemInteractionEvent;
import net.dv8tion.jda.internal.components.menu.MenuActionItemImpl;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Button-like component that can be clicked to trigger an action ({@link MenuActionItemInteractionEvent}) or open a link.
 *
 * <p>The custom ID can be used to carry limited data, which can then be read in an event handler.
 *
 * <h2>Example visual</h2>
 * <img src="data:image/webp;base64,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" />
 *
 * @see OverflowMenu
 */
public interface MenuActionItem extends ActionComponent, OverflowMenuGroupChildComponent {
    /**
     * The maximum length an item ID can be.
     */
    int CUSTOM_ID_MAX_LENGTH = 100;

    /**
     * The maximum length an item label can be.
     */
    int LABEL_MAX_LENGTH = 80;

    /**
     * The maximum length an item URL can be.
     */
    int URL_MAX_LENGTH = 512;

    /**
     * The maximum length an item description can be.
     */
    int DESCRIPTION_MAX_LENGTH = 100;

    /**
     * Creates a new item with the provided style, associated with its custom ID or URL.
     *
     * @param  style
     *         The style of the item
     * @param  customIdOrUrl
     *         The custom ID or URL
     * @param  label
     *         The text to display
     * @param  emoji
     *         The emoji, may be {@code null}
     * @param  description
     *         The description, may be {@code null}
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the style, custom ID/URL or label is {@code null}</li>
     *             <li>If the style is {@link Style#UNKNOWN UNKNOWN}</li>
     *             <li>For action items, if the custom ID is blank or longer than {@value CUSTOM_ID_MAX_LENGTH} characters</li>
     *             <li>For link items, if the URL is blank or longer than {@value URL_MAX_LENGTH} characters</li>
     *             <li>If the label is blank or longer than {@value LABEL_MAX_LENGTH} characters</li>
     *             <li>If the description is blank or longer than {@value DESCRIPTION_MAX_LENGTH} characters</li>
     *         </ul>
     *
     * @return The new item
     */
    @Nonnull
    @CheckReturnValue
    static MenuActionItem of(
            @Nonnull Style style,
            @Nonnull String customIdOrUrl,
            @Nonnull String label,
            @Nullable Emoji emoji,
            @Nullable String description) {
        switch (style) {
            case UNKNOWN:
                throw new IllegalArgumentException("Style cannot be UNKNOWN!");
            case LINK:
                return ofLink(customIdOrUrl, label, emoji, description);
            case DEFAULT:
                return ofDefault(customIdOrUrl, label, emoji, description);
            case DANGER:
                return ofDanger(customIdOrUrl, label, emoji, description);
        }

        // Unreachable, error-prone will fail compilation if a new style is added
        throw new IllegalArgumentException("Unhandled style: " + style);
    }

    /**
     * Creates a new {@linkplain Style#DEFAULT default} item with the provided custom ID.
     *
     * @param  customId
     *         The custom ID
     * @param  label
     *         The text to display
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the custom ID or label is {@code null}</li>
     *             <li>If the custom ID is blank or longer than {@value CUSTOM_ID_MAX_LENGTH} characters</li>
     *             <li>If the label is blank or longer than {@value LABEL_MAX_LENGTH} characters</li>
     *         </ul>
     *
     * @return The new item
     */
    @Nonnull
    @CheckReturnValue
    static MenuActionItem ofDefault(@Nonnull String customId, @Nonnull String label) {
        return ofDefault(customId, label, null, null);
    }

    /**
     * Creates a new {@linkplain Style#DEFAULT default} item with the provided custom ID.
     *
     * @param  customId
     *         The custom ID
     * @param  label
     *         The text to display
     * @param  emoji
     *         The emoji, may be {@code null}
     * @param  description
     *         The description, may be {@code null}
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the custom ID or label is {@code null}</li>
     *             <li>If the custom ID is blank or longer than {@value CUSTOM_ID_MAX_LENGTH} characters</li>
     *             <li>If the label is blank or longer than {@value LABEL_MAX_LENGTH} characters</li>
     *             <li>If the description is blank or longer than {@value DESCRIPTION_MAX_LENGTH} characters</li>
     *         </ul>
     *
     * @return The new item
     */
    @Nonnull
    @CheckReturnValue
    static MenuActionItem ofDefault(
            @Nonnull String customId, @Nonnull String label, @Nullable Emoji emoji, @Nullable String description) {
        return MenuActionItemImpl.validated(Style.DEFAULT, customId, label, emoji, description, null);
    }

    /**
     * Creates a new {@linkplain Style#DANGER danger} item with the provided custom ID.
     *
     * @param  customId
     *         The custom ID
     * @param  label
     *         The text to display
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the custom ID or label is {@code null}</li>
     *             <li>If the custom ID is blank or longer than {@value CUSTOM_ID_MAX_LENGTH} characters</li>
     *             <li>If the label is blank or longer than {@value LABEL_MAX_LENGTH} characters</li>
     *         </ul>
     *
     * @return The new item
     */
    @Nonnull
    @CheckReturnValue
    static MenuActionItem ofDanger(@Nonnull String customId, @Nonnull String label) {
        return ofDanger(customId, label, null, null);
    }

    /**
     * Creates a new {@linkplain Style#DANGER danger} item with the provided custom ID.
     *
     * @param  customId
     *         The custom ID
     * @param  label
     *         The text to display
     * @param  emoji
     *         The emoji, may be {@code null}
     * @param  description
     *         The description, may be {@code null}
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the custom ID or label is {@code null}</li>
     *             <li>If the custom ID is blank or longer than {@value CUSTOM_ID_MAX_LENGTH} characters</li>
     *             <li>If the label is blank or longer than {@value LABEL_MAX_LENGTH} characters</li>
     *             <li>If the description is blank or longer than {@value DESCRIPTION_MAX_LENGTH} characters</li>
     *         </ul>
     *
     * @return The new item
     */
    @Nonnull
    @CheckReturnValue
    static MenuActionItem ofDanger(
            @Nonnull String customId, @Nonnull String label, @Nullable Emoji emoji, @Nullable String description) {
        return MenuActionItemImpl.validated(Style.DANGER, customId, label, emoji, description, null);
    }

    /**
     * Creates a new {@linkplain Style#LINK link} item targeting the provided URL.
     *
     * @param  url
     *         The target URL
     * @param  label
     *         The text to display
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the URL or label is {@code null}</li>
     *             <li>If the URL is blank or longer than {@value URL_MAX_LENGTH} characters</li>
     *             <li>If the label is blank or longer than {@value LABEL_MAX_LENGTH} characters</li>
     *         </ul>
     *
     * @return The new item
     */
    @Nonnull
    @CheckReturnValue
    static MenuActionItem ofLink(@Nonnull String url, @Nonnull String label) {
        return ofLink(url, label, null, null);
    }

    /**
     * Creates a new {@linkplain Style#LINK link} item targeting the provided URL.
     *
     * @param  url
     *         The target URL
     * @param  label
     *         The text to display
     * @param  emoji
     *         The emoji, may be {@code null}
     * @param  description
     *         The description, may be {@code null}
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If the URL or label is {@code null}</li>
     *             <li>If the URL is blank or longer than {@value URL_MAX_LENGTH} characters</li>
     *             <li>If the label is blank or longer than {@value LABEL_MAX_LENGTH} characters</li>
     *             <li>If the description is blank or longer than {@value DESCRIPTION_MAX_LENGTH} characters</li>
     *         </ul>
     *
     * @return The new item
     */
    @Nonnull
    @CheckReturnValue
    static MenuActionItem ofLink(
            @Nonnull String url, @Nonnull String label, @Nullable Emoji emoji, @Nullable String description) {
        return MenuActionItemImpl.validated(Style.LINK, null, label, emoji, description, url);
    }

    @Nonnull
    @Override
    @CheckReturnValue
    default MenuActionItem asDisabled() {
        return (MenuActionItem) ActionComponent.super.asDisabled();
    }

    @Nonnull
    @Override
    @CheckReturnValue
    default MenuActionItem asEnabled() {
        return (MenuActionItem) ActionComponent.super.asEnabled();
    }

    @Nonnull
    @Override
    @CheckReturnValue
    MenuActionItem withUniqueId(int uniqueId);

    /**
     * Creates a new instance with the provided custom ID.
     * <br>This is typically used to carry data between the item creator and the item handler.
     *
     * @param  customId
     *         The custom ID to use
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If this is a not an actionable item</li>
     *             <li>If the provided custom ID is {@code null}, blank, or longer than {@value #CUSTOM_ID_MAX_LENGTH} characters</li>
     *         </ul>
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    MenuActionItem withCustomId(@Nonnull String customId);

    @Nonnull
    @Override
    @CheckReturnValue
    MenuActionItem withDisabled(boolean disabled);

    /**
     * Creates a new instance with the provided style.
     *
     * @param  style
     *         The style to use
     *
     * @throws IllegalArgumentException
     *         If the provided style is {@code null}
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    MenuActionItem withStyle(@Nonnull Style style);

    /**
     * Creates a new instance with the provided label.
     *
     * @param  label
     *         The label to use
     *
     * @throws IllegalArgumentException
     *         If the provided label is {@code null}, blank, or longer than {@value #LABEL_MAX_LENGTH} characters
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    MenuActionItem withLabel(@Nonnull String label);

    /**
     * Creates a new instance with the provided URL.
     *
     * @param  url
     *         The URL to use
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If this is not a {@linkplain Style#LINK link} item</li>
     *             <li>If the provided URL is {@code null}, blank, or longer than {@value #URL_MAX_LENGTH} characters</li>
     *         </ul>
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    MenuActionItem withUrl(@Nonnull String url);

    /**
     * Creates a new instance with the provided emoji.
     *
     * @param  emoji
     *         The emoji to use, can be {@code null}
     *
     * @throws IllegalArgumentException
     *         If the provided emoji is {@code null}
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    MenuActionItem withEmoji(@Nullable Emoji emoji);

    /**
     * Creates a new instance with the provided description.
     *
     * @param  description
     *         The description to use, can be {@code null}
     *
     * @throws IllegalArgumentException
     *         If the provided description is blank, or longer than {@value #DESCRIPTION_MAX_LENGTH} characters
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    MenuActionItem withDescription(@Nullable String description);

    /**
     * The style of this item.
     *
     * @return {@link Style}
     */
    @Nonnull
    Style getStyle();

    /**
     * The label displayed by this item
     *
     * @return The label
     */
    @Nonnull
    String getLabel();

    /**
     * The URL targeted displayed by this item, if it is a link.
     *
     * @return The label or {@code null}
     */
    @Nullable
    String getUrl();

    /**
     * The emoji displayed by this item, if there is one.
     *
     * @return The emoji or {@code null}
     */
    @Nullable
    EmojiUnion getEmoji();

    /**
     * The description of this item, if there is one.
     *
     * @return The description or {@code null}
     */
    @Nullable
    String getDescription();

    /**
     * Styles of menu action items. Some styles have different functionalities.
     */
    enum Style {
        /** Placeholder for future styles. */
        UNKNOWN(-1),
        /** Default item style, typically has a white/black label. */
        DEFAULT(1),
        /** Danger item style, typically has a red label. Should be used for destructive action. */
        DANGER(2),
        /** Link item style, typically has a white/black label and an external link icon */
        LINK(3),
        ;

        private final int key;

        Style(int key) {
            this.key = key;
        }

        /**
         * Returns the raw key Discord expects.
         *
         * @return The raw key
         */
        public int getKey() {
            return key;
        }

        /**
         * Returns the style associated with the provided value
         *
         * @param  key
         *         The key to convert
         *
         * @return The item style or {@link #UNKNOWN}
         */
        @Nonnull
        public static Style fromKey(int key) {
            for (Style style : values()) {
                if (style.key == key) {
                    return style;
                }
            }
            return UNKNOWN;
        }
    }
}
