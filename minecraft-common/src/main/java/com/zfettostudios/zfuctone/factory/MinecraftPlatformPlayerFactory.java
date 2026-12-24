package com.zfettostudios.zfuctone.factory;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.User;
import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.platform.adapter.PlatformPlayerAdapter;
import com.zfettostudios.zfuctone.platform.user.MinecraftUser;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.UUID;

public class MinecraftPlatformPlayerFactory implements PlatformPlayerFactory {
    private final LazyInstance<PlatformPlayerAdapter> playerAdapter = LazyInstance.build(PlatformPlayerAdapter.class, ZFuctone::playerAdapter);

    @Override
    public @Nullable PlatformUser build(@NonNull UUID uuid) {
        Object receivedPlayer = playerAdapter.get().getPlatformPlayer(uuid);
        if (receivedPlayer == null) return null;

        User receivedUser = PacketEvents.getAPI().getPlayerManager().getUser(receivedPlayer);
        if (receivedUser == null) return null;

        return new MinecraftUser(uuid, receivedPlayer, receivedUser);
    }

    @Override
    public @Nullable PlatformUser build(@NonNull Object rawPlayer) {
        if (!playerAdapter.get().isPlatformPlayer(rawPlayer)) return null;

        UUID uuid = playerAdapter.get().getUUID(rawPlayer);
        if (uuid == null) return null;

        User receivedUser = PacketEvents.getAPI().getPlayerManager().getUser(rawPlayer);
        if (receivedUser == null) return null;

        return new MinecraftUser(uuid, rawPlayer, receivedUser);
    }
}
