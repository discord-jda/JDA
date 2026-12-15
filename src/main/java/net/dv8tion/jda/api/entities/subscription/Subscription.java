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

package net.dv8tion.jda.api.entities.subscription;

import net.dv8tion.jda.api.entities.ISnowflake;
import net.dv8tion.jda.internal.utils.Helpers;
import org.jetbrains.annotations.Unmodifiable;

import java.time.OffsetDateTime;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Representation of a Discord Subscription
 *
 * @see <a href="https://discord.com/developers/docs/resources/subscription" target="_blank">Discord Docs about Subscriptions</a>
 */
public interface Subscription extends ISnowflake {
    /**
     * The ID for the user who subscribed
     *
     * @return The ID for the user who subscribed
     */
    long getSubscriberIdLong();

    /**
     * The ID for the user who subscribed
     *
     * @return The ID for the user who subscribed
     */
    @Nonnull
    default String getSubscriberId() {
        return Long.toUnsignedString(getSubscriberIdLong());
    }

    /**
     * The SKU id's related to this Subscription
     *
     * @return The list of sku id's related to this Subscription
     */
    @Nonnull
    @Unmodifiable
    List<Long> getSkuIdsLong();

    /**
     * The SKU id's related to this Subscription
     *
     * @return The list sku id's related to this Subscription
     */
    @Nonnull
    @Unmodifiable
    default List<String> getSkuIds() {
        return getSkuIdsLong().stream().map(Long::toUnsignedString).collect(Helpers.toUnmodifiableList());
    }

    /**
     * The entitlements id's granted for this Subscription
     *
     * @return The entitlements id's granted for this Subscription
     */
    @Nonnull
    @Unmodifiable
    List<Long> getEntitlementIdsLong();

    /**
     * The entitlements id's granted for this Subscription
     *
     * @return The entitlements id's granted for this Subscription
     */
    @Nonnull
    @Unmodifiable
    default List<String> getEntitlementIds() {
        return getEntitlementIdsLong().stream().map(Long::toUnsignedString).collect(Helpers.toUnmodifiableList());
    }

    /**
     * List of SKUs the user will be subscribed to on renewal
     *
     * @return The renewal sku IDs, or an empty list if Discord provides none
     */
    @Nonnull
    @Unmodifiable
    List<Long> getRenewalSkuIdsLong();

    /**
     * List of SKUs the user will be subscribed to on renewal
     *
     * @return The renewal sku IDs, or an empty list if Discord provides none
     */
    @Nonnull
    @Unmodifiable
    default List<String> getRenewalSkuIds() {
        return getRenewalSkuIdsLong().stream().map(Long::toUnsignedString).collect(Helpers.toUnmodifiableList());
    }

    /**
     * Start of the current subscription period
     *
     * @return Start of the current subscription period
     */
    @Nonnull
    OffsetDateTime getCurrentPeriodStart();

    /**
     * End of the current subscription period
     *
     * @return End of the current subscription period
     */
    @Nonnull
    OffsetDateTime getCurrentPeriodEnd();

    /**
     * The time when this subscription was canceled.
     * <br>This is {@code null} if the subscription has not been canceled.
     *
     * @return The time when this subscription was canceled, or {@code null} if this subscription has not been canceled.
     */
    @Nullable
    OffsetDateTime getCanceledAt();

    /**
     * The status of this Subscription
     *
     * @return The status of this Subscription
     */
    @Nonnull
    SubscriptionStatus getStatus();
}
