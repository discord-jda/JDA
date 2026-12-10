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

package net.dv8tion.jda.api.components.colorpicker;

import net.dv8tion.jda.api.components.attribute.ICustomId;
import net.dv8tion.jda.api.components.label.LabelChildComponent;
import net.dv8tion.jda.internal.components.colorpicker.ColorPickerImpl;
import net.dv8tion.jda.internal.utils.Checks;

import java.awt.*;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Component that lets users pick a color. Does not support alpha channel.
 *
 * <p>Must be used inside {@link net.dv8tion.jda.api.components.label.Label Labels} only!
 *
 * @see #of(String)
 */
public interface ColorPicker extends ICustomId, LabelChildComponent {
    /**
     * The maximum length a color picker id can have
     */
    int CUSTOM_ID_MAX_LENGTH = 100;

    /**
     * Creates a new color picker with the provided ID. By default, a selection is required before submission.
     *
     * @param  customId
     *         The custom ID, can be used to pass data to handlers
     *
     * @throws IllegalArgumentException
     *         If the ID is {@code null}, blank, or longer than {@value #CUSTOM_ID_MAX_LENGTH} characters
     *
     * @return The new color picker
     */
    @Nonnull
    @CheckReturnValue
    static ColorPicker of(@Nonnull String customId) {
        Checks.notBlank(customId, "Custom ID");
        Checks.notLonger(customId, CUSTOM_ID_MAX_LENGTH, "Custom ID");
        return new ColorPickerImpl(customId);
    }

    @Nonnull
    @Override
    @CheckReturnValue
    ColorPicker withUniqueId(int uniqueId);

    /**
     * Creates a new instance with the provided custom ID.
     * <br>This is typically used to carry data between the modal creator and the modal handler.
     *
     * @param  customId
     *         The custom ID to use
     *
     * @throws IllegalArgumentException
     *         If the provided custom ID is {@code null}, blank, or longer than {@value #CUSTOM_ID_MAX_LENGTH} characters
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    ColorPicker withCustomId(@Nonnull String customId);

    /**
     * Creates a new instance with the provided requirement status.
     *
     * <p>By default, color pickers require a selection from the user.
     *
     * @param  required
     *         {@code true} to require a color
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    ColorPicker withRequired(boolean required);

    /**
     * Creates a new instance with the provided default color.
     * The Alpha channel will be stripped when sent.
     *
     * @param  defaultColor
     *         The new default color, can be {@code null}
     *
     * @throws IllegalArgumentException
     *         If the integer is negative
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    ColorPicker withDefault(@Nullable Integer defaultColor);

    /**
     * Creates a new instance with the provided default color.
     * The Alpha channel will be stripped when sent.
     *
     * @param  defaultColor
     *         The new default color, can be {@code null}
     *
     * @return The new, updated instance
     */
    @Nonnull
    @CheckReturnValue
    default ColorPicker withDefault(@Nullable Color defaultColor) {
        return withDefault(defaultColor != null ? defaultColor.getRGB() : null);
    }

    @Nonnull
    @Override
    String getCustomId();

    /**
     * Whether the user must choose a color before submitting.
     *
     * @return {@code true} if a color must be chosen, {@code false} otherwise
     */
    boolean isRequired();

    /**
     * The default color to be presented, if present.
     *
     * @return Default color as a {@link Color}, or {@code null}
     */
    @Nullable
    default Color getDefault() {
        Integer raw = getDefaultRaw();
        return raw == null ? null : new Color(raw);
    }

    /**
     * The default color to be presented, if present.
     *
     * @return Default color as a {@link Integer}, or {@code null}
     */
    @Nullable
    Integer getDefaultRaw();
}
