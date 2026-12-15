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

package net.dv8tion.jda.internal.requests.restaction;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.entities.sticker.GuildSticker;
import net.dv8tion.jda.api.requests.Request;
import net.dv8tion.jda.api.requests.Response;
import net.dv8tion.jda.internal.utils.Checks;

public class MessageCreateActionImpl extends AbstractMessageCreateActionImpl {

    private final MessageChannel channel;

    public MessageCreateActionImpl(MessageChannel channel) {
        super(channel.getJDA(), channel.getId());
        this.channel = channel;
    }

    @Nonnull
    @Override
    public MessageChannel getChannel() {
        return channel;
    }

    @Override
    protected void handleSuccess(Response response, Request<Message> request) {
        request.onSuccess(api.getEntityBuilder().createMessageWithChannel(response.getObject(), channel, false));
    }

    @Override
    protected void requireGuildChannel(String message) {
        if (!channel.getType().isGuild()) {
            throw new IllegalStateException(message);
        }
    }

    @Override
    protected void checkStickerProvenance(GuildSticker sticker) {
        GuildChannel guildChannel = (GuildChannel) channel;

        Checks.check(
                sticker.getGuildIdLong() == guildChannel.getGuild().getIdLong(),
                "Sticker must be from the same guild. Cross-guild sticker posting is not supported!");
    }
}
