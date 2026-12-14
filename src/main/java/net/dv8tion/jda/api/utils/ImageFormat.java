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

package net.dv8tion.jda.api.utils;

import net.dv8tion.jda.internal.utils.Checks;
import net.dv8tion.jda.internal.utils.Helpers;
import okhttp3.HttpUrl;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import javax.annotation.Nonnull;

/**
 * Represents an image format support by Discord's CDNs.
 *
 * <p>Format support varies based on the CDN endpoint.
 *
 * @see <a href="https://discord.com/developers/docs/reference#image-formatting" target="_blank">Discord image formats and CDN endpoint compatibility</a>
 */
public final class ImageFormat {
    /**
     * Lossy static image format.
     * <br>For an old format, it has a good compression ratio,
     * however it is more prone to visual artifacts and doesn't support transparency.
     *
     * <p>It is often recommended to use newer formats like {@link #STATIC_WEBP} or {@link #STATIC_AVIF},
     * providing a more modern feature set, better sizes and quality.
     *
     * <p>Requesting an image with this format should always work.
     *
     * @see <a href="https://en.wikipedia.org/wiki/JPEG#Typical_use" target="_blank">Wikipedia - JPEG - Typical use</a>
     */
    public static final ImageFormat JPG = new ImageFormat("jpg", Collections.emptyList());

    /**
     * Lossless static image format.
     * <br>Content is compressed but larger than other lossy image formats.
     *
     * <p>Requesting an image with this format should always work.
     *
     * @see <a href="https://en.wikipedia.org/wiki/PNG#Advantages" target="_blank">Wikipedia - PNG - Advantages</a>
     */
    public static final ImageFormat PNG = new ImageFormat("png", Collections.emptyList());

    /**
     * Lossless animated image format.
     * <br>Content is very poorly compressed, and only supports up to 255 colors.
     * <br>Using {@link #ANIMATED_WEBP} or {@link #ANIMATED_AVIF} is recommended instead.
     *
     * <p>Requesting an image with this format may fail with an <a href="https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/415" target="_blank">HTTP 415 (Unsupported Media Type)</a>
     * if the image was originally uploaded as a WebP.
     *
     * @see #ANIMATED_WEBP
     * @see #ANIMATED_AVIF
     *
     * @see <a href="https://en.wikipedia.org/wiki/GIF" target="_blank">Wikipedia - GIF</a>
     */
    public static final ImageFormat GIF = new ImageFormat("gif", Collections.emptyList());

    /**
     * Lossy or lossless static image format with a more modern feature set and overall better compression.
     *
     * <p>This is one of the format Discord recommends for static images.
     * Requesting an image with this format should always work.
     *
     * @see <a href="https://en.wikipedia.org/wiki/WebP" target="_blank">Wikipedia - WebP</a>
     */
    public static final ImageFormat STATIC_WEBP = new ImageFormat("webp", Collections.emptyList());

    /**
     * Lossy or lossless animated image format with a more modern feature set and overall better compression.
     * <br>They are <em>considerably</em> smaller than {@link #GIF} and with better quality.
     *
     * <p>This is one of the format Discord recommends for animated images.
     * Requesting an image with this format should always work, including static images.
     *
     * @see <a href="https://en.wikipedia.org/wiki/WebP" target="_blank">Wikipedia - WebP</a>
     */
    public static final ImageFormat ANIMATED_WEBP = new ImageFormat("webp", Arrays.asList("animated", "true"));

    /**
     * Lossy or lossless static image format (AV1 Image Format) with a modern feature set and better compression.
     * <br>They should be smaller compared to {@link #STATIC_WEBP}, with support of 10 and 12-bit colors.
     *
     * <p>This is one of the format Discord recommends for static images.
     * Requesting an image with this format should always work.
     *
     * @see <a href="https://en.wikipedia.org/wiki/AVIF" target="_blank">Wikipedia - AVIF</a>
     */
    public static final ImageFormat STATIC_AVIF = new ImageFormat("avif", Collections.emptyList());

    /**
     * Lossy or lossless animated image format (AV1 Image Format) with a modern feature set and better compression.
     * <br>They are <em>considerably</em> smaller than {@link #GIF} and with better quality.
     * <br>They should also be smaller compared to {@link #ANIMATED_WEBP}, with support for 10 and 12-bit colors.
     *
     * <p>This is one of the format Discord recommends for animated images.
     * Requesting an image with this format should always work, including static images.
     *
     * @see <a href="https://en.wikipedia.org/wiki/AVIF" target="_blank">Wikipedia - AVIF</a>
     */
    public static final ImageFormat ANIMATED_AVIF = new ImageFormat("avif", Arrays.asList("animated", "true"));

    private final String extension;
    private final List<String> queryParameters;

    private ImageFormat(String extension, List<String> queryParameters) {
        this.extension = extension;
        this.queryParameters = Helpers.copyAsUnmodifiableList(queryParameters);
    }

    /**
     * Creates an {@link ImageFormat} using the provided extension.
     *
     * @param  extension
     *         The extension of the image
     *
     * @throws IllegalArgumentException
     *         If the extension is {@code null}
     *
     * @return The new {@link ImageFormat}
     */
    @Nonnull
    public static ImageFormat of(@Nonnull String extension) {
        Checks.notBlank(extension, "Extension");
        return new ImageFormat(extension, Collections.emptyList());
    }

    /**
     * Creates an {@link ImageFormat} using the provided extension.
     *
     * @param  extension
     *         The extension of the image
     * @param  queryParameters
     *         Query parameters to add to URLs, must be a multiple of 2
     *
     * @throws IllegalArgumentException
     *         <ul>
     *             <li>If any argument is {@code null}</li>
     *             <li>If the extension is blank</li>
     *             <li>If the query parameter list's length is not a multiple of 2</li>
     *         </ul>
     *
     * @return The new {@link ImageFormat}
     */
    @Nonnull
    public static ImageFormat of(@Nonnull String extension, @Nonnull List<String> queryParameters) {
        Checks.notBlank(extension, "Extension");
        Checks.notNull(queryParameters, "Query parameters");
        Checks.check((queryParameters.size() & 1) == 0, "Query parameters length must be a multiple of 2");
        return new ImageFormat(extension, queryParameters);
    }

    /**
     * Returns the extension of this image format.
     *
     * @return The extension
     */
    @Nonnull
    public String getExtension() {
        return extension;
    }

    /**
     * Returns the query parameters added to URLs by this image format.
     * <br>The list's size is a multiple of 2, the first item is the key and the second is the value.
     *
     * @return An immutable list of query parameters
     */
    @Nonnull
    @Unmodifiable
    public List<String> getQueryParameters() {
        return queryParameters;
    }

    @Nonnull
    ImageProxy finishProxy(@Nonnull HttpUrl.Builder builder, @Nonnull String lastSegment) {
        builder.addPathSegment(lastSegment + "." + extension);

        for (Iterator<String> it = queryParameters.iterator(); it.hasNext(); ) {
            builder.addQueryParameter(it.next(), it.next());
        }

        return new ImageProxy(builder.toString());
    }
}
