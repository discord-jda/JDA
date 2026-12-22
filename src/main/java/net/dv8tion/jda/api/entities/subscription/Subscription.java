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

import net.dv8tion.jda.api.entities.Entitlement;
import net.dv8tion.jda.api.entities.ISnowflake;
import net.dv8tion.jda.internal.utils.Helpers;
import org.jetbrains.annotations.Unmodifiable;

import java.time.OffsetDateTime;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Representation of a Discord Subscription, a recurring payment for at least one SKU over an ongoing period.
 *
 * <p>Successful payments grant the subscriber {@link Entitlement entitlements} to the SKUs.
 * <br>Use entitlements to decide whether a user or guild has access to a SKU, not the subscription.
 * Subscriptions are meant for reporting and lifecycle management, such as noticing renewals and cancellations.
 *
 * <p><b>Lifecycle</b>
 * <ul>
 *     <li><b>Purchase:</b> A subscription and an entitlement are created.
 *         The subscription is {@link SubscriptionStatus#ACTIVE ACTIVE} once the entitlement has been granted.</li>
 *     <li><b>Renewal:</b> The current period of the subscription moves forward.
 *         The entitlement has no end date and is not updated.</li>
 *     <li><b>Cancellation:</b> The subscription becomes {@link SubscriptionStatus#ENDING ENDING}
 *         and {@link #getCanceledAt()} is set, without any entitlement event.
 *         Access remains until {@link #getCurrentPeriodEnd()}, and until then the user can resume the subscription.</li>
 *     <li><b>End:</b> The entitlement is updated with an end date, and the subscription becomes
 *         {@link SubscriptionStatus#INACTIVE INACTIVE}, which may not happen immediately.</li>
 *     <li><b>Upgrade:</b> The old entitlement ends and a new one is created,
 *         the subscription gets the new SKUs and a new period.</li>
 *     <li><b>Downgrade:</b> The new SKU is listed in {@link #getRenewalSkuIds()}
 *         and replaces the old one with a new entitlement once the current period ends.</li>
 * </ul>
 *
 * <p>The {@link #getStatus() status} does not strictly follow the current period, see {@link SubscriptionStatus}.
 * <br>For guild subscriptions, the entitlement names the guild while the subscription only names the paying user.
 *
 * @see <a href="https://discord.com/developers/docs/resources/subscription" target="_blank">Discord Docs about Subscriptions</a>
 * @see <a href="https://discord.com/developers/docs/monetization/implementing-app-subscriptions" target="_blank">Discord Docs about Implementing App Subscriptions</a>
 */
public interface Subscription extends ISnowflake {
    /**
     * The ID of the user who subscribed
     *
     * @return The ID of the user who subscribed
     */
    long getSubscriberIdLong();

    /**
     * The ID of the user who subscribed
     *
     * @return The ID of the user who subscribed
     */
    @Nonnull
    default String getSubscriberId() {
        return Long.toUnsignedString(getSubscriberIdLong());
    }

    /**
     * The IDs of the SKUs related to this Subscription
     *
     * @return The SKU IDs related to this Subscription
     */
    @Nonnull
    @Unmodifiable
    List<Long> getSkuIdsLong();

    /**
     * The IDs of the SKUs related to this Subscription
     *
     * @return The SKU IDs related to this Subscription
     */
    @Nonnull
    @Unmodifiable
    default List<String> getSkuIds() {
        return getSkuIdsLong().stream().map(Long::toUnsignedString).collect(Helpers.toUnmodifiableList());
    }

    /**
     * The IDs of the entitlements granted for this Subscription
     *
     * @return The entitlement IDs granted for this Subscription
     */
    @Nonnull
    @Unmodifiable
    List<Long> getEntitlementIdsLong();

    /**
     * The IDs of the entitlements granted for this Subscription
     *
     * @return The entitlement IDs granted for this Subscription
     */
    @Nonnull
    @Unmodifiable
    default List<String> getEntitlementIds() {
        return getEntitlementIdsLong().stream().map(Long::toUnsignedString).collect(Helpers.toUnmodifiableList());
    }

    /**
     * The IDs of the SKUs the user will be subscribed to on renewal.
     * <br>Discord only provides these in some cases, such as after a downgrade,
     * which takes effect at {@link #getCurrentPeriodEnd()}.
     *
     * <p>An empty list does not mean that the subscription will not renew, use {@link #getStatus()} for that.
     *
     * @return The renewal SKU IDs, or an empty list if Discord provides none
     */
    @Nonnull
    @Unmodifiable
    List<Long> getRenewalSkuIdsLong();

    /**
     * The IDs of the SKUs the user will be subscribed to on renewal.
     * <br>Discord only provides these in some cases, such as after a downgrade,
     * which takes effect at {@link #getCurrentPeriodEnd()}.
     *
     * <p>An empty list does not mean that the subscription will not renew, use {@link #getStatus()} for that.
     *
     * @return The renewal SKU IDs, or an empty list if Discord provides none
     */
    @Nonnull
    @Unmodifiable
    default List<String> getRenewalSkuIds() {
        return getRenewalSkuIdsLong().stream().map(Long::toUnsignedString).collect(Helpers.toUnmodifiableList());
    }

    /**
     * When the latest subscription period started. This changes every time the subscription is renewed.
     *
     * <p>"latest" means the current period or the last one before the subscription became inactive.
     *
     * <p>Even if the current time is between this and {@link #getCurrentPeriodEnd()},
     * the subscription might be inactive in certain cases, see the overview on {@link Subscription}.
     *
     * @return {@link OffsetDateTime} of when the latest subscription period started
     */
    @Nonnull
    OffsetDateTime getCurrentPeriodStart();

    /**
     * When the latest subscription period will end or has ended. This changes every time the subscription is renewed.
     *
     * <p>"latest" means the current period or the last one before the subscription became inactive.
     *
     * <p>Even if the returned value is in the past,
     * the subscription might be active in certain cases, see the overview on {@link Subscription}.
     *
     * @return {@link OffsetDateTime} of when the latest subscription period will end or has ended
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
