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

package net.dv8tion.jda.api.requests.restaction.pagination;

import net.dv8tion.jda.api.entities.subscription.Subscription;

/**
 * {@link PaginationAction PaginationAction} that paginates over the {@link Subscription Subscriptions} of a user for a SKU.
 * <br>Results are ordered from newest to oldest and support typical pagination
 * parameters such as {@link #limit(int)} and {@link #cache(boolean)}.
 *
 * <p>Only {@link PaginationOrder#BACKWARD} is supported,
 * Discord returns the newest subscriptions even when paginating forward.
 *
 * <p><b>Limits:</b><br>
 * Minimum - 1
 * <br> Maximum - 100
 *
 * @see PaginationAction
 * @see Subscription
 */
public interface SubscriptionPaginationAction extends PaginationAction<Subscription, SubscriptionPaginationAction> {}
