package com.zfettostudios.zfuctone.platform.registry.cloud.mapper;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import org.incendo.cloud.SenderMapper;
import org.jspecify.annotations.NonNull;

public class BungeeCordSenderMapper implements SenderMapper<CommandSender, PlatformPlayer> {
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.build(ZFuctone::playerService);

    @Override
    public @NonNull PlatformPlayer map(@NonNull CommandSender base) {
        if (!(base instanceof ProxiedPlayer player)) return ZFuctoneProvider.get().logger();

        PlatformPlayer platformPlayer = playerService.get().getPlatformPlayer(player.getUniqueId());
        if (platformPlayer == null) return ZFuctoneProvider.get().logger();

        return platformPlayer;
    }

    @Override
    public @NonNull CommandSender reverse(@NonNull PlatformPlayer mapped) {
        if (mapped.isConsole()) return ProxyServer.getInstance().getConsole();

        return mapped.getRawPlayer(ProxiedPlayer.class);
    }
}