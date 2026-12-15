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

import net.dv8tion.jda.api.components.MessageTopLevelComponentUnion;
import net.dv8tion.jda.api.components.attribute.IDisableable;
import net.dv8tion.jda.api.components.collapsible.Collapsible;
import net.dv8tion.jda.api.components.collapsible.CollapsibleItem;
import net.dv8tion.jda.api.components.collapsible.CollapsibleItemChildComponent;
import net.dv8tion.jda.api.components.collapsible.CollapsibleItemChildComponentUnion;
import net.dv8tion.jda.api.components.container.ContainerChildComponentUnion;
import net.dv8tion.jda.api.components.replacer.ComponentReplacer;
import net.dv8tion.jda.api.components.utils.ComponentDeserializer;
import net.dv8tion.jda.api.utils.data.DataArray;
import net.dv8tion.jda.api.utils.data.DataObject;
import net.dv8tion.jda.internal.components.AbstractComponentImpl;
import net.dv8tion.jda.internal.components.utils.ComponentsUtil;
import net.dv8tion.jda.internal.utils.Checks;
import net.dv8tion.jda.internal.utils.EntityString;
import net.dv8tion.jda.internal.utils.Helpers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.annotation.Nonnull;

public class CollapsibleImpl extends AbstractComponentImpl
        implements Collapsible, MessageTopLevelComponentUnion, ContainerChildComponentUnion {

    private final int uniqueId;
    private final List<CollapsibleItem> items;

    public CollapsibleImpl(ComponentDeserializer deserializer, DataObject data) {
        this(
                data.getInt("id", -1),
                data.getArray("items").stream(DataArray::getObject)
                        .map(o -> new CollapsibleItemImpl(deserializer, o))
                        .collect(Collectors.toList()));
    }

    public CollapsibleImpl(Collection<? extends CollapsibleItem> items) {
        this(-1, items);
    }

    private CollapsibleImpl(int uniqueId, Collection<? extends CollapsibleItem> items) {
        this.uniqueId = uniqueId;
        this.items = Helpers.copyAsUnmodifiableList(items);
    }

    @Nonnull
    @Override
    public Type getType() {
        return Type.COLLAPSIBLE;
    }

    @Nonnull
    @Override
    public CollapsibleImpl withUniqueId(int uniqueId) {
        Checks.positive(uniqueId, "Unique ID");
        return new CollapsibleImpl(uniqueId, items);
    }

    @Nonnull
    @Override
    public Collapsible withItems(@Nonnull Collection<? extends CollapsibleItem> items) {
        Checks.noneNull(items, "Items");
        Checks.notEmpty(items, "Items");
        Checks.checkMaxSize(items, "A collapsible can have at most %d items!", MAX_ITEMS);
        return new CollapsibleImpl(uniqueId, items);
    }

    @Nonnull
    @Override
    public Collapsible replace(@Nonnull ComponentReplacer replacer) {
        List<CollapsibleItem> newItems = new ArrayList<>(items.size());
        for (CollapsibleItem item : items) {
            List<CollapsibleItemChildComponentUnion> newComponents = ComponentsUtil.doReplace(
                    CollapsibleItemChildComponent.class, item.getComponents(), replacer, Function.identity());
            newItems.add(item.withComponents(newComponents));
        }

        return new CollapsibleImpl(uniqueId, newItems);
    }

    @Override
    public boolean isDisabled() {
        return items.stream()
                .flatMap(item -> item.getComponents().stream())
                .filter(IDisableable.class::isInstance)
                .map(IDisableable.class::cast)
                .allMatch(IDisableable::isDisabled);
    }

    @Override
    public boolean isEnabled() {
        return items.stream()
                .flatMap(item -> item.getComponents().stream())
                .filter(IDisableable.class::isInstance)
                .map(IDisableable.class::cast)
                .allMatch(IDisableable::isEnabled);
    }

    @Override
    public int getUniqueId() {
        return uniqueId;
    }

    @Nonnull
    @Override
    public List<CollapsibleItem> getItems() {
        return items;
    }

    @Nonnull
    @Override
    public DataObject toData() {
        DataObject json =
                DataObject.empty().put("type", getType().getKey()).put("items", DataArray.fromCollection(getItems()));
        if (uniqueId >= 0) {
            json.put("id", uniqueId);
        }
        return json;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof CollapsibleImpl)) {
            return false;
        }
        CollapsibleImpl that = (CollapsibleImpl) o;
        return uniqueId == that.uniqueId && Objects.equals(items, that.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uniqueId, items);
    }

    @Override
    public String toString() {
        return new EntityString(this)
                .addMetadata("id", uniqueId)
                .addMetadata("items", items)
                .toString();
    }
}
