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

package net.dv8tion.jda.internal.interactions;

import net.dv8tion.jda.api.entities.Entitlement;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.Channel;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.interactions.DiscordLocale;
import net.dv8tion.jda.api.interactions.IntegrationOwners;
import net.dv8tion.jda.api.interactions.Interaction;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.utils.data.DataArray;
import net.dv8tion.jda.api.utils.data.DataObject;
import net.dv8tion.jda.internal.JDAImpl;
import net.dv8tion.jda.internal.entities.InteractionEntityBuilder;
import net.dv8tion.jda.internal.entities.MemberImpl;
import net.dv8tion.jda.internal.utils.Helpers;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class InteractionImpl implements Interaction {
    protected final long id;
    protected final long channelId;
    protected final int interactionType;
    protected final String token;
    protected final Guild guild;
    protected final Member member;
    protected final User user;
    protected final Channel channel;
    protected final DiscordLocale userLocale;
    protected final List<Entitlement> entitlements;
    protected final InteractionContextType context;
    protected final IntegrationOwners integrationOwners;
    protected final JDAImpl api;
    protected final InteractionEntityBuilder interactionEntityBuilder;

    // This is used to give a proper error when an interaction is ack'd twice
    // By default, discord only responds with "unknown interaction"
    // which is horrible UX so we add a check manually here
    private boolean isAck;

    public InteractionImpl(JDAImpl jda, DataObject data) {
        DataObject userObj = data.optObject("member").orElse(data).getObject("user");
        this.api = jda;
        this.interactionEntityBuilder =
                new InteractionEntityBuilder(jda, data.getLong("channel_id"), userObj.getUnsignedLong("id"));
        this.id = data.getUnsignedLong("id");
        this.token = data.getString("token");
        this.interactionType = data.getInt("type");
        this.guild = data.optObject("guild")
                .map(guildJson -> {
                    if (!guildJson.hasKey("preferred_locale")) {
                        guildJson.put("preferred_locale", data.getString("guild_locale", "en-US"));
                    }
                    return interactionEntityBuilder.getOrCreateGuild(guildJson);
                })
                .orElse(null);
        this.channelId = data.getUnsignedLong("channel_id", 0L);
        this.userLocale = DiscordLocale.from(data.getString("locale", "en-US"));
        this.context = InteractionContextType.fromKey(data.getString("context"));
        this.integrationOwners = new IntegrationOwnersImpl(data.getObject("authorizing_integration_owners"));

        DataObject channelJson = data.getObject("channel");
        ChannelType channelType = ChannelType.fromId(channelJson.getInt("type"));

        if (this.guild != null) {
            this.member = interactionEntityBuilder.createMember(guild, data.getObject("member"));
            this.user = member.getUser();

            if (!this.guild.isDetached() && this.member instanceof MemberImpl) {
                jda.getEntityBuilder().updateMemberCache((MemberImpl) this.member);
            }

            this.channel = channelType.isThread()
                    ? interactionEntityBuilder.createThreadChannel(guild, channelJson)
                    : interactionEntityBuilder.createGuildChannel(guild, channelJson);
        } else {
            user = jda.getEntityBuilder().createUser(userObj);
            member = null;
            switch (channelType) {
                case PRIVATE:
                    this.channel = interactionEntityBuilder.createPrivateChannel(channelJson, user);
                    break;
                case GROUP:
                    this.channel = interactionEntityBuilder.createGroupChannel(channelJson);
                    break;
                default:
                    throw new IllegalArgumentException("Received interaction in unexpected channel type! Type "
                            + channelType + " is not supported yet!");
            }
        }

        if (channel == null) {
            throw new IllegalStateException(
                    "Failed to create channel instance for interaction! Channel Type: " + channelJson.getInt("type"));
        }

        this.entitlements = data.optArray("entitlements").orElseGet(DataArray::empty).stream(DataArray::getObject)
                .map(jda.getEntityBuilder()::createEntitlement)
                .collect(Helpers.toUnmodifiableList());
    }

    // Used to allow interaction hook to send messages after acknowledgements
    // This is implemented only in DeferrableInteractionImpl where a hook is present!
    public synchronized void releaseHook(boolean success) {}

    // Ensures that one cannot acknowledge an interaction twice
    public synchronized <R> AckResult<R> tryAcknowledgeAfter(Supplier<R> action) {
        if (!isAcknowledged()) {
            R result = action.get();
            // Ack after the request was validated (but before it is sent) so we don't ack on malformed messages
            this.isAck = true;
            return new AckResult<>(result);
        }

        // Failure
        return new AckResult<>();
    }

    @Override
    public synchronized boolean isAcknowledged() {
        return isAck;
    }

    @Override
    public long getIdLong() {
        return id;
    }

    @Override
    public int getTypeRaw() {
        return interactionType;
    }

    @Nonnull
    @Override
    public String getToken() {
        return token;
    }

    @Nullable
    @Override
    public Guild getGuild() {
        return guild;
    }

    @Nullable
    @Override
    public Channel getChannel() {
        return channel;
    }

    @Override
    public long getChannelIdLong() {
        return channelId;
    }

    @Override
    @Nonnull
    public DiscordLocale getUserLocale() {
        return userLocale;
    }

    @Nonnull
    @Override
    public InteractionContextType getContext() {
        return context;
    }

    @Nonnull
    @Override
    public IntegrationOwners getIntegrationOwners() {
        return integrationOwners;
    }

    @Nonnull
    @Override
    public User getUser() {
        return user;
    }

    @Nullable
    @Override
    public Member getMember() {
        return member;
    }

    @Nonnull
    @Override
    public List<Entitlement> getEntitlements() {
        return entitlements;
    }

    @Nonnull
    @Override
    public JDAImpl getJDA() {
        return api;
    }

    @Nonnull
    public InteractionEntityBuilder getInteractionEntityBuilder() {
        return interactionEntityBuilder;
    }

    public static class AckResult<R> {
        private final R result;
        private final boolean success;

        public AckResult() {
            this.result = null;
            this.success = false;
        }

        public AckResult(R result) {
            this.result = result;
            this.success = true;
        }

        public boolean isSuccess() {
            return success;
        }

        @Nonnull
        @SuppressWarnings("DataFlowIssue")
        public R getResult() {
            if (!success) {
                throw new IllegalStateException("Interaction was not successfully acknowledged!");
            }
            return result;
        }
    }
}
