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

package net.dv8tion.jda.internal.components;

import net.dv8tion.jda.api.components.ResolvedMedia;
import net.dv8tion.jda.api.entities.ThumbHashPlaceholder;
import net.dv8tion.jda.api.utils.AttachmentProxy;
import net.dv8tion.jda.api.utils.data.DataObject;
import net.dv8tion.jda.internal.entities.ThumbHashPlaceholderImpl;
import net.dv8tion.jda.internal.utils.EntityString;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ResolvedMediaImpl implements ResolvedMedia {
    private final String attachmentId;
    private final String url;
    private final String proxyUrl;
    private final int width, height;
    private final String contentType;
    private final ThumbHashPlaceholder placeholder;
    private final int flags;

    public ResolvedMediaImpl(DataObject data) {
        this(
                data.getString("attachment_id", null),
                data.getString("url"),
                data.getString("proxy_url"),
                data.getInt("width", 0),
                data.getInt("height", 0),
                data.getString("content_type", null),
                data.getInt("flags", 0),
                ThumbHashPlaceholderImpl.tryFromContainer(data));
    }

    public ResolvedMediaImpl(
            String attachmentId,
            String url,
            String proxyUrl,
            int width,
            int height,
            String contentType,
            int flags,
            ThumbHashPlaceholder placeholder) {
        this.attachmentId = attachmentId;
        this.url = url;
        this.proxyUrl = proxyUrl;
        this.width = width;
        this.height = height;
        this.contentType = contentType;
        this.flags = flags;
        this.placeholder = placeholder;
    }

    @Nullable
    @Override
    public String getAttachmentId() {
        return attachmentId;
    }

    @Nonnull
    @Override
    public String getUrl() {
        return url;
    }

    @Nonnull
    @Override
    public String getProxyUrl() {
        return proxyUrl;
    }

    @Nonnull
    @Override
    public AttachmentProxy getProxy() {
        return new AttachmentProxy(width > 0 && height > 0 ? proxyUrl : url);
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Nullable
    @Override
    public String getContentType() {
        return contentType;
    }

    @Nullable
    @Override
    public ThumbHashPlaceholder getPlaceholder() {
        return placeholder;
    }

    @Override
    public long getFlagsRaw() {
        return flags;
    }

    @Nonnull
    @Override
    @Unmodifiable
    public Set<ResolvedMediaFlag> getFlags() {
        return Collections.unmodifiableSet(ResolvedMediaFlag.fromBitField(flags));
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ResolvedMediaImpl)) {
            return false;
        }
        ResolvedMediaImpl that = (ResolvedMediaImpl) o;
        return Objects.equals(url, that.url);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(url);
    }

    @Override
    public String toString() {
        return new EntityString(this)
                // url is already shown by the classes containing resolved medias
                .addMetadata("proxy_url", url)
                .toString();
    }
}
