package com.zfettostudios.zfuctone.platform.registry.cloud.mapper;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.SenderMapper;
import org.jspecify.annotations.NonNull;

public class BukkitSenderMapper implements SenderMapper<CommandSender, PlatformPlayer> {
    @Override
    public @NonNull PlatformPlayer map(@NonNull CommandSender base) {
        if (!(base instanceof Player player)) return ZFuctoneProvider.get().logger();

        PlatformPlayer platformPlayer = ZFuctoneProvider.get().playerService().getPlatformPlayer(player.getUniqueId());
        if (platformPlayer == null) return ZFuctoneProvider.get().logger();

        return platformPlayer;
    }

    @Override
    public @NonNull CommandSender reverse(@NonNull PlatformPlayer mapped) {
        if (mapped.isPlayer()) return mapped.getRawPlayer(Player.class);

        return Bukkit.getConsoleSender();
    }
}