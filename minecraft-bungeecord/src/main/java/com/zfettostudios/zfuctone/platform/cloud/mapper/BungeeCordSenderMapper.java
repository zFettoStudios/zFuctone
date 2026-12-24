package com.zfettostudios.zfuctone.platform.cloud.mapper;

import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import org.incendo.cloud.SenderMapper;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class BungeeCordSenderMapper implements SenderMapper<CommandSender, PlatformUser> {
    @Override
    public @NonNull PlatformUser map(@NonNull CommandSender base) {
        if (!(base instanceof ProxiedPlayer player)) return ZFuctoneProvider.get().console();

        PlatformUser user = ZFuctoneProvider.get().playerService().getPlayer(player.getUniqueId());
        if (user == null) return ZFuctoneProvider.get().console();

        return user;
    }

    @Override
    public @NonNull CommandSender reverse(@NonNull
                                          PlatformUser mapped) {
        if (!mapped.isConsole()) return ProxyServer.getInstance().getConsole();

        return mapped.getRawPlayer(ProxiedPlayer.class);
    }
}