package com.zfettostudios.zfuctone.factory;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.User;
import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.platform.adapter.PlatformPlayerAdapter;
import com.zfettostudios.zfuctone.platform.entity.MinecraftPlatformPlayer;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class MinecraftPlatformPlayerFactory implements PlatformPlayerFactory {
    private final LazyInstance<PlatformPlayerAdapter> playerAdapter = LazyInstance.builder(PlatformPlayerAdapter.class).get(ZFuctone::playerAdapter).build();

    @Override
    public @Nullable PlatformPlayer build(@NonNull UUID uuid) {
        Object receivedPlayer = playerAdapter.get().getPlatformPlayer(uuid);
        if (receivedPlayer == null) return null;

        User receivedUser = PacketEvents.getAPI().getPlayerManager().getUser(receivedPlayer);
        if (receivedUser == null) return null;

        return new MinecraftPlatformPlayer(uuid, receivedPlayer, receivedUser);
    }

    @Override
    public @Nullable PlatformPlayer build(@NonNull Object rawPlayer) {
        if (!playerAdapter.get().isPlatformPlayer(rawPlayer)) return null;

        UUID uuid = playerAdapter.get().getUUID(rawPlayer);
        if (uuid == null) return null;

        User receivedUser = PacketEvents.getAPI().getPlayerManager().getUser(rawPlayer);
        if (receivedUser == null) return null;

        return new MinecraftPlatformPlayer(uuid, rawPlayer, receivedUser);
    }
}
