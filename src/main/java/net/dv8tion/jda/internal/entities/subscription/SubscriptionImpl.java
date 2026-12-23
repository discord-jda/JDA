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

package net.dv8tion.jda.internal.entities.subscription;

import net.dv8tion.jda.api.entities.subscription.Subscription;
import net.dv8tion.jda.api.entities.subscription.SubscriptionStatus;
import net.dv8tion.jda.internal.utils.EntityString;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class SubscriptionImpl implements Subscription {
    private final long id;
    private final long subscriberId;
    private final List<Long> skuIds;
    private final List<Long> entitlementIds;
    private final List<Long> renewalSkuIds;
    private final OffsetDateTime currentPeriodStart;
    private final OffsetDateTime currentPeriodEnd;
    private final OffsetDateTime canceledAt;
    private final SubscriptionStatus status;

    public SubscriptionImpl(
            long id,
            long subscriberId,
            @Nonnull List<Long> skuIds,
            @Nonnull List<Long> entitlementIds,
            @Nonnull List<Long> renewalSkuIds,
            @Nonnull OffsetDateTime currentPeriodStart,
            @Nonnull OffsetDateTime currentPeriodEnd,
            @Nullable OffsetDateTime canceledAt,
            @Nonnull SubscriptionStatus status) {

        this.id = id;
        this.subscriberId = subscriberId;
        this.skuIds = Collections.unmodifiableList(skuIds);
        this.entitlementIds = Collections.unmodifiableList(entitlementIds);
        this.renewalSkuIds = Collections.unmodifiableList(renewalSkuIds);
        this.currentPeriodStart = currentPeriodStart;
        this.currentPeriodEnd = currentPeriodEnd;
        this.canceledAt = canceledAt;
        this.status = status;
    }

    @Override
    public long getIdLong() {
        return id;
    }

    @Override
    public long getSubscriberIdLong() {
        return subscriberId;
    }

    @Nonnull
    @Override
    public List<Long> getSkuIdsLong() {
        return skuIds;
    }

    @Nonnull
    @Override
    public List<Long> getEntitlementIdsLong() {
        return entitlementIds;
    }

    @Nonnull
    @Override
    public List<Long> getRenewalSkuIdsLong() {
        return renewalSkuIds;
    }

    @Nonnull
    @Override
    public OffsetDateTime getCurrentPeriodStart() {
        return currentPeriodStart;
    }

    @Nonnull
    @Override
    public OffsetDateTime getCurrentPeriodEnd() {
        return currentPeriodEnd;
    }

    @Nullable
    @Override
    public OffsetDateTime getCanceledAt() {
        return canceledAt;
    }

    @Nonnull
    @Override
    public SubscriptionStatus getStatus() {
        return status;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SubscriptionImpl)) {
            return false;
        }

        SubscriptionImpl other = (SubscriptionImpl) obj;
        return other.id == this.id;
    }

    @Override
    public String toString() {
        return new EntityString(this)
                .addMetadata("subscriber", getSubscriberId())
                .addMetadata("status", getStatus())
                .addMetadata("skus", getSkuIds())
                .addMetadata("periodEndsAt", getCurrentPeriodEnd())
                .toString();
    }
}
