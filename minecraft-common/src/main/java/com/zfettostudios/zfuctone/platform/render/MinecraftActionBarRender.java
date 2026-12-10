package com.zfettostudios.zfuctone.platform.render;

import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.chat.ChatTypes;
import com.github.retrooper.packetevents.protocol.chat.message.ChatMessageLegacy;
import com.github.retrooper.packetevents.protocol.chat.message.ChatMessage_v1_16;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerActionBar;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChatMessage;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSystemChatMessage;
import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.platform.entity.MinecraftPlatformPlayer;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.MinecraftPacketProvider;
import com.zfettostudios.zfuctone.scheduler.TaskScheduler;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

public class MinecraftActionBarRender implements ActionBarRender {
    private final LazyInstance<TaskScheduler> taskScheduler = LazyInstance.builder(TaskScheduler.class).get(ZFuctone::taskScheduler).build();

    @Override
    public @NonNull ActionBarRender render(@NonNull PlatformPlayer recipient, @NonNull Component component, long stay) {
        if (!recipient.isPlayer() || ((MinecraftPlatformPlayer) recipient).user().getChannel() == null) return this;

        User user = ((MinecraftPlatformPlayer) recipient).user();

        if (MinecraftPacketProvider.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_19))
            user.sendPacket(new WrapperPlayServerSystemChatMessage(true, component));
        else if (MinecraftPacketProvider.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_17))
            user.sendPacket(new WrapperPlayServerActionBar(component));
        else if (MinecraftPacketProvider.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_16))
            user.sendPacket(new WrapperPlayServerChatMessage(
                new ChatMessage_v1_16(component, ChatTypes.GAME_INFO, recipient.uuid())));
        else user.sendPacket(new WrapperPlayServerChatMessage(new ChatMessageLegacy(component, ChatTypes.GAME_INFO)));

        if (stay <= 30) return this;

        long remainingStay = stay - 30;
        long delay = Math.min(30, remainingStay);

        taskScheduler.get().runAsyncLater(() -> render(recipient, component, remainingStay), delay);

        return this;
    }
}
