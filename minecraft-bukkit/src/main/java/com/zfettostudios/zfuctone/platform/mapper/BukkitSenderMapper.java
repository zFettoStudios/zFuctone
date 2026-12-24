package com.zfettostudios.zfuctone.platform.mapper;

import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.SenderMapper;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class BukkitSenderMapper implements SenderMapper<CommandSender, PlatformUser> {
    @Override
    public @NonNull PlatformUser map(@NonNull CommandSender base) {
        if (!(base instanceof Player player)) return ZFuctoneProvider.get().console();

        PlatformUser user = ZFuctoneProvider.get().playerService().getPlayer(player.getUniqueId());
        if (user == null) return ZFuctoneProvider.get().console();

        return user;
    }

    @Override
    public @NonNull CommandSender reverse(@NonNull
                                          PlatformUser mapped) {
        if (mapped.isConsole()) return mapped.getRawPlayer(Player.class);

        return Bukkit.getConsoleSender();
    }
}