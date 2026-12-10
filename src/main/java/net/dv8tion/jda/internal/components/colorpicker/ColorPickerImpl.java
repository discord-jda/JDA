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

package net.dv8tion.jda.internal.components.colorpicker;

import net.dv8tion.jda.api.components.colorpicker.ColorPicker;
import net.dv8tion.jda.api.components.label.LabelChildComponentUnion;
import net.dv8tion.jda.api.utils.data.DataObject;
import net.dv8tion.jda.internal.components.AbstractComponentImpl;
import net.dv8tion.jda.internal.utils.Checks;
import net.dv8tion.jda.internal.utils.EntityString;

import java.util.Objects;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ColorPickerImpl extends AbstractComponentImpl implements ColorPicker, LabelChildComponentUnion {
    private final int uniqueId;
    private final String customId;
    private final boolean required;

    @Nullable
    private final Integer defaultColor;

    public ColorPickerImpl(DataObject data) {
        this(data.getInt("id", -1), data.getString("custom_id"), data.getBoolean("required", true), (Integer)
                data.opt("default").orElse(null));
    }

    public ColorPickerImpl(String customId) {
        this(-1, customId, true, null);
    }

    private ColorPickerImpl(int uniqueId, String customId, boolean required, @Nullable Integer defaultColor) {
        this.uniqueId = uniqueId;
        this.customId = customId;
        this.required = required;
        this.defaultColor = defaultColor;
    }

    @Nonnull
    @Override
    public Type getType() {
        return Type.COLOR_PICKER;
    }

    @Nonnull
    @Override
    public ColorPickerImpl withUniqueId(int uniqueId) {
        Checks.positive(uniqueId, "Unique ID");
        return new ColorPickerImpl(uniqueId, customId, required, defaultColor);
    }

    @Nonnull
    @Override
    public ColorPicker withCustomId(@Nonnull String customId) {
        Checks.notBlank(customId, "Custom ID");
        Checks.notLonger(customId, CUSTOM_ID_MAX_LENGTH, "Custom ID");
        return new ColorPickerImpl(uniqueId, customId, required, defaultColor);
    }

    @Nonnull
    @Override
    public ColorPicker withRequired(boolean required) {
        return new ColorPickerImpl(uniqueId, customId, required, defaultColor);
    }

    @Nonnull
    @Override
    public ColorPicker withDefault(@Nullable Integer defaultColor) {
        if (defaultColor != null) {
            Checks.notNegative(defaultColor, "Default color");
        }
        return new ColorPickerImpl(uniqueId, customId, required, defaultColor);
    }

    @Override
    public int getUniqueId() {
        return uniqueId;
    }

    @Nonnull
    @Override
    public String getCustomId() {
        return customId;
    }

    @Override
    public boolean isRequired() {
        return required;
    }

    @Nullable
    @Override
    public Integer getDefaultRaw() {
        return defaultColor;
    }

    @Nonnull
    @Override
    public DataObject toData() {
        DataObject object = DataObject.empty().put("type", getType().getKey()).put("custom_id", customId);
        if (uniqueId != -1) {
            object.put("id", uniqueId);
        }
        if (!required) {
            object.put("required", false);
        }
        if (defaultColor != null) {
            object.put("default", defaultColor & 0xFFFFFF);
        }

        return object;
    }

    @Override
    public final boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ColorPickerImpl)) {
            return false;
        }
        ColorPickerImpl that = (ColorPickerImpl) o;
        return uniqueId == that.uniqueId
                && customId.equals(that.customId)
                && required == that.required
                && Objects.equals(defaultColor, that.defaultColor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uniqueId, customId, required, defaultColor);
    }

    @Override
    public String toString() {
        return new EntityString(this)
                .addMetadata("custom_id", customId)
                .addMetadata("required", required)
                .addMetadata("default", defaultColor)
                .toString();
    }
}
