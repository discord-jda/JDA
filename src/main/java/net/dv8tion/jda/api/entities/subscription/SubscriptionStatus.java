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

import javax.annotation.Nonnull;

/**
 * Representation of a Discord Subscription Status
 *
 * <p>The status should not be used to grant perks. Use {@link net.dv8tion.jda.api.entities.Entitlement entitlements}
 * as an indication of whether a user should have access to a specific SKU.
 *
 * <p>Subscriptions can start and change between any of these statuses within the current period.
 * A subscription can be {@link #ACTIVE} outside its current period or {@link #INACTIVE} within its current period.
 * <br>Some examples of this behavior include:
 * <ul>
 *     <li>While a failed payment is being retried, the subscription remains {@code ACTIVE}
 *         until it succeeds or Discord determines the payment is not recoverable.</li>
 *     <li>A refund or chargeback during the current period makes the subscription {@code INACTIVE}.</li>
 * </ul>
 *
 * @see Subscription
 * @see <a href="https://discord.com/developers/docs/resources/subscription#subscription-statuses" target="_blank">Discord Docs about Subscription Statuses</a>
 */
public enum SubscriptionStatus {
    /** Subscription is active and scheduled to renew. */
    ACTIVE(0),
    /** Subscription is inactive and not being charged. */
    INACTIVE(1),
    /** Subscription is active but will not renew. */
    ENDING(2),
    /** Placeholder for unsupported types */
    UNKNOWN(-1),
    ;

    private final int value;

    SubscriptionStatus(int value) {
        this.value = value;
    }

    /**
     * Gets the Subscription status related to the provided value.
     * <br>If an unknown value is provided, this returns {@link #UNKNOWN}.
     *
     * @param  value
     *         The Discord value referencing a Subscription status.
     *
     * @return The Subscription status that has the value provided, or {@link #UNKNOWN} for unknown values
     */
    @Nonnull
    public static SubscriptionStatus fromValue(int value) {
        for (SubscriptionStatus status : values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        return UNKNOWN;
    }

    /**
     * The value Discord uses for this status.
     *
     * @return The value of this status, or {@code -1} for {@link #UNKNOWN}
     */
    public int getValue() {
        return value;
    }
}
