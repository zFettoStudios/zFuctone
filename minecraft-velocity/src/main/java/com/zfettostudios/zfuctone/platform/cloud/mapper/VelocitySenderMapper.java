package com.zfettostudios.zfuctone.platform.cloud.mapper;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.zfettostudios.zfuctone.VelocityLoader;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import net.kyori.adventure.identity.Identity;
import org.incendo.cloud.SenderMapper;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.Optional;
import java.util.UUID;

public class VelocitySenderMapper implements SenderMapper<CommandSource, PlatformUser> {
    @Override
    public @NonNull PlatformUser map(@NonNull CommandSource base) {
        Optional<UUID> uuid = base.get(Identity.UUID);
        if (uuid.isEmpty()) return ZFuctoneProvider.get().console();

        PlatformUser player = ZFuctoneProvider.get().playerService().getPlayer(uuid.get());
        if (player == null) return ZFuctoneProvider.get().console();

        return player;
    }

    @Override
    public @NonNull CommandSource reverse(@NonNull
                                          PlatformUser mapped) {
        if (!mapped.isConsole()) return ZFuctoneProvider.get().getLoader(VelocityLoader.class).getServer().getConsoleCommandSource();

        return mapped.getRawPlayer(Player.class);
    }
}
