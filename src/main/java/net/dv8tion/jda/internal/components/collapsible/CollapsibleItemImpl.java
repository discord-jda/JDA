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

package net.dv8tion.jda.internal.components.collapsible;

import net.dv8tion.jda.api.components.collapsible.CollapsibleItem;
import net.dv8tion.jda.api.components.collapsible.CollapsibleItemChildComponent;
import net.dv8tion.jda.api.components.collapsible.CollapsibleItemChildComponentUnion;
import net.dv8tion.jda.api.components.utils.ComponentDeserializer;
import net.dv8tion.jda.api.utils.data.DataArray;
import net.dv8tion.jda.api.utils.data.DataObject;
import net.dv8tion.jda.api.utils.data.SerializableData;
import net.dv8tion.jda.internal.components.utils.ComponentsUtil;
import net.dv8tion.jda.internal.utils.Checks;
import net.dv8tion.jda.internal.utils.EntityString;
import net.dv8tion.jda.internal.utils.Helpers;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class CollapsibleItemImpl implements CollapsibleItem, SerializableData {
    private final String label;
    private final String description;
    private final boolean expanded;
    private final List<CollapsibleItemChildComponentUnion> components;

    public CollapsibleItemImpl(ComponentDeserializer deserializer, DataObject data) {
        this(
                data.getString("label"),
                data.getString("description", null),
                data.getBoolean("expanded", false),
                deserializer
                        .deserializeAs(CollapsibleItemChildComponentUnion.class, data.getArray("components"))
                        .collect(Collectors.toList()));
    }

    public CollapsibleItemImpl(
            String label,
            String description,
            boolean expanded,
            Collection<CollapsibleItemChildComponentUnion> components) {
        this.label = label;
        this.description = description;
        this.expanded = expanded;
        this.components = Helpers.copyAsUnmodifiableList(components);
    }

    @Nonnull
    @Override
    public CollapsibleItem withLabel(@Nonnull String label) {
        Checks.notBlank(label, "Label");
        Checks.notLonger(label, LABEL_MAX_LENGTH, "Label");
        return new CollapsibleItemImpl(label, description, expanded, components);
    }

    @Nonnull
    @Override
    public CollapsibleItem withDescription(@Nullable String description) {
        if (description != null) {
            Checks.notBlank(description, "Description");
            Checks.notLonger(description, DESCRIPTION_MAX_LENGTH, "Description");
        }
        return new CollapsibleItemImpl(label, description, expanded, components);
    }

    @Nonnull
    @Override
    public CollapsibleItem withExpanded(boolean expanded) {
        return new CollapsibleItemImpl(label, description, expanded, components);
    }

    @Nonnull
    @Override
    public CollapsibleItem withComponents(@Nonnull Collection<? extends CollapsibleItemChildComponent> components) {
        Checks.noneNull(components, "Components");
        Checks.notEmpty(components, "Components");
        return new CollapsibleItemImpl(
                label,
                description,
                expanded,
                ComponentsUtil.membersToUnion(components, CollapsibleItemChildComponentUnion.class));
    }

    @Nonnull
    @Override
    public String getLabel() {
        return label;
    }

    @Nullable
    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public boolean isExpanded() {
        return expanded;
    }

    @Nonnull
    @Override
    @Unmodifiable
    public List<CollapsibleItemChildComponentUnion> getComponents() {
        return components;
    }

    @Nonnull
    @Override
    public DataObject toData() {
        DataObject object =
                DataObject.empty().put("label", label).put("components", DataArray.fromCollection(components));
        if (description != null) {
            object.put("description", description);
        }
        if (expanded) {
            object.put("expanded", true);
        }

        return object;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof CollapsibleItemImpl)) {
            return false;
        }
        CollapsibleItemImpl that = (CollapsibleItemImpl) o;
        return Objects.equals(label, that.label)
                && Objects.equals(description, that.description)
                && expanded == that.expanded
                && Objects.equals(components, that.components);
    }

    @Override
    public int hashCode() {
        return Objects.hash(label, description, expanded, components);
    }

    @Override
    public String toString() {
        return new EntityString(this)
                .addMetadata("label", label)
                .addMetadata("description", description)
                .addMetadata("expanded", expanded)
                .addMetadata("components", components)
                .toString();
    }
}
