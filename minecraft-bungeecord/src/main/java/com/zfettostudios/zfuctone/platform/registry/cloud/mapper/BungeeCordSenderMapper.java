package com.zfettostudios.zfuctone.platform.registry.cloud.mapper;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import org.incendo.cloud.SenderMapper;
import org.jspecify.annotations.NonNull;

public class BungeeCordSenderMapper implements SenderMapper<CommandSender, PlatformPlayer> {
    @Override
    public @NonNull PlatformPlayer map(@NonNull CommandSender base) {
        if (!(base instanceof ProxiedPlayer player)) return ZFuctoneProvider.get().logger();

        PlatformPlayer platformPlayer = ZFuctoneProvider.get().playerService().getPlatformPlayer(player.getUniqueId());
        if (platformPlayer == null) return ZFuctoneProvider.get().logger();

        return platformPlayer;
    }

    @Override
    public @NonNull CommandSender reverse(@NonNull PlatformPlayer mapped) {
        if (mapped.isConsole()) return ProxyServer.getInstance().getConsole();

        return mapped.getRawPlayer(ProxiedPlayer.class);
    }
}