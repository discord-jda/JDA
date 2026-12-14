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

package net.dv8tion.jda.api.components;

import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.collapsible.Collapsible;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.filedisplay.FileDisplay;
import net.dv8tion.jda.api.components.mediagallery.MediaGallery;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Represents a union of {@link MessageTopLevelComponent MessageTopLevelComponents} that can be one of:
 * <ul>
 *     <li>{@link ActionRow}</li>
 *     <li>{@link Section}</li>
 *     <li>{@link TextDisplay}</li>
 *     <li>{@link MediaGallery}</li>
 *     <li>{@link Separator}</li>
 *     <li>{@link FileDisplay}</li>
 *     <li>{@link Container}</li>
 *     <li>{@link Collapsible}</li>
 *     <li>{@link UnknownComponent}, detectable via {@link #isUnknownComponent()}</li>
 * </ul>
 */
public interface MessageTopLevelComponentUnion extends MessageTopLevelComponent, IComponentUnion {
    /**
     * Casts this union to a {@link ActionRow}.
     * This method exists for developer discoverability.
     *
     * <p>Note: This is effectively equivalent to using the cast operator:
     * {@snippet lang="java":
     * //These are the same!
     * ActionRow row = union.asActionRow();
     * ActionRow row2 = (ActionRow) union;
     * }
     *
     * You can use {@link #getType()} to see if the component is of type {@link Component.Type#ACTION_ROW} to validate
     * whether you can call this method in addition to normal instanceof checks: <code>component instanceof ActionRow</code>
     *
     * @throws IllegalStateException
     *         If the component represented by this union is not actually a {@link ActionRow}.
     *
     * @return The component as a {@link ActionRow}
     */
    @Nonnull
    ActionRow asActionRow();

    /**
     * Casts this union to a {@link Section}.
     * This method exists for developer discoverability.
     *
     * <p>Note: This is effectively equivalent to using the cast operator:
     * {@snippet lang="java":
     * //These are the same!
     * Section section = union.asSection();
     * Section section2 = (Section) union;
     * }
     *
     * You can use {@link #getType()} to see if the component is of type {@link Component.Type#SECTION} to validate
     * whether you can call this method in addition to normal instanceof checks: <code>component instanceof Section</code>
     *
     * @throws IllegalStateException
     *         If the component represented by this union is not actually a {@link Section}.
     *
     * @return The component as a {@link Section}
     */
    @Nonnull
    Section asSection();

    /**
     * Casts this union to a {@link TextDisplay}.
     * This method exists for developer discoverability.
     *
     * <p>Note: This is effectively equivalent to using the cast operator:
     * {@snippet lang="java":
     * //These are the same!
     * TextDisplay textDisplay = union.asTextDisplay();
     * TextDisplay textDisplay2 = (TextDisplay) union;
     * }
     *
     * You can use {@link #getType()} to see if the component is of type {@link Component.Type#TEXT_DISPLAY} to validate
     * whether you can call this method in addition to normal instanceof checks: <code>component instanceof TextDisplay</code>
     *
     * @throws IllegalStateException
     *         If the component represented by this union is not actually a {@link TextDisplay}.
     *
     * @return The component as a {@link TextDisplay}
     */
    @Nonnull
    TextDisplay asTextDisplay();

    /**
     * Casts this union to a {@link MediaGallery}.
     * This method exists for developer discoverability.
     *
     * <p>Note: This is effectively equivalent to using the cast operator:
     * {@snippet lang="java":
     * //These are the same!
     * MediaGallery mediaGallery = union.asMediaGallery();
     * MediaGallery mediaGallery2 = (MediaGallery) union;
     * }
     *
     * You can use {@link #getType()} to see if the component is of type {@link Component.Type#MEDIA_GALLERY} to validate
     * whether you can call this method in addition to normal instanceof checks: <code>component instanceof MediaGallery</code>
     *
     * @throws IllegalStateException
     *         If the component represented by this union is not actually a {@link MediaGallery}.
     *
     * @return The component as a {@link MediaGallery}
     */
    @Nonnull
    MediaGallery asMediaGallery();

    /**
     * Casts this union to a {@link Separator}.
     * This method exists for developer discoverability.
     *
     * <p>Note: This is effectively equivalent to using the cast operator:
     * {@snippet lang="java":
     * //These are the same!
     * Separator separator = union.asSeparator();
     * Separator separator2 = (Separator) union;
     * }
     *
     * You can use {@link #getType()} to see if the component is of type {@link Component.Type#SEPARATOR} to validate
     * whether you can call this method in addition to normal instanceof checks: <code>component instanceof Separator</code>
     *
     * @throws IllegalStateException
     *         If the component represented by this union is not actually a {@link Separator}.
     *
     * @return The component as a {@link Separator}
     */
    @Nonnull
    Separator asSeparator();

    /**
     * Casts this union to a {@link FileDisplay}.
     * This method exists for developer discoverability.
     *
     * <p>Note: This is effectively equivalent to using the cast operator:
     * {@snippet lang="java":
     * //These are the same!
     * FileDisplay fileDisplay = union.asFileDisplay();
     * FileDisplay fileDisplay2 = (FileDisplay) union;
     * }
     *
     * You can use {@link #getType()} to see if the component is of type {@link Component.Type#FILE_DISPLAY} to validate
     * whether you can call this method in addition to normal instanceof checks: <code>component instanceof FileDisplay</code>
     *
     * @throws IllegalStateException
     *         If the component represented by this union is not actually a {@link FileDisplay}.
     *
     * @return The component as a {@link FileDisplay}
     */
    @Nonnull
    FileDisplay asFileDisplay();

    /**
     * Casts this union to a {@link Container}.
     * This method exists for developer discoverability.
     *
     * <p>Note: This is effectively equivalent to using the cast operator:
     * {@snippet lang="java":
     * //These are the same!
     * Container container = union.asContainer();
     * Container container2 = (Container) union;
     * }
     *
     * You can use {@link #getType()} to see if the component is of type {@link Component.Type#CONTAINER} to validate
     * whether you can call this method in addition to normal instanceof checks: <code>component instanceof Container</code>
     *
     * @throws IllegalStateException
     *         If the component represented by this union is not actually a {@link Container}.
     *
     * @return The component as a {@link Container}
     */
    @Nonnull
    Container asContainer();

    /**
     * Casts this union to a {@link Collapsible}.
     * This method exists for developer discoverability.
     *
     * <p>Note: This is effectively equivalent to using the cast operator:
     * {@snippet lang="java":
     * //These are the same!
     * Collapsible collapsible = union.asCollapsible();
     * Collapsible collapsible2 = (Collapsible) union;
     * }
     *
     * You can use {@link #getType()} to see if the component is of type {@link Component.Type#COLLAPSIBLE} to validate
     * whether you can call this method in addition to normal instanceof checks: <code>component instanceof Collapsible</code>
     *
     * @throws IllegalStateException
     *         If the component represented by this union is not actually a {@link Collapsible}.
     *
     * @return The component as a {@link Collapsible}
     */
    @Nonnull
    Collapsible asCollapsible();

    @Nonnull
    @Override
    @CheckReturnValue
    MessageTopLevelComponentUnion withUniqueId(int uniqueId);
}
