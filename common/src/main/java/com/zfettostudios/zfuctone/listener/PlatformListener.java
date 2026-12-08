package com.zfettostudios.zfuctone.listener;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.event.player.PlayerCommandSendEvent;
import com.zfettostudios.zfuctone.model.event.player.PlayerJoinEvent;
import com.zfettostudios.zfuctone.model.event.player.PlayerQuitEvent;
import com.zfettostudios.zfuctone.platform.adapter.PlatformPlayerAdapter;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.platform.registry.ListenerRegistry;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;

import java.util.UUID;
import java.util.function.Consumer;

public class PlatformListener {
    protected final LazyInstance<ListenerRegistry> listenerRegistry = LazyInstance.builder(ListenerRegistry.class).get(ZFuctone::listenerRegistry).build();
    protected final LazyInstance<PlatformPlayerAdapter> playerAdapter = LazyInstance.builder(PlatformPlayerAdapter.class).get(ZFuctone::playerAdapter).build();
    protected final LazyInstance<PlatformPlayerService> playerService = LazyInstance.builder(PlatformPlayerService.class).get(ZFuctone::playerService).build();

    protected void executePlayerJoin(Object rawPlayer, Runnable removeJoinMessage) {
        PlatformPlayer player = PlatformPlayer.build(rawPlayer);
        if (player == null) return;

        listenerRegistry.get().run(PlayerJoinEvent.class, new PlayerJoinEvent(player, removeJoinMessage));
    }

    protected void executePlayerQuit(Object rawPlayer, Runnable removeQuitMessage) {
        UUID uuid = playerAdapter.get().getUUID(rawPlayer);
        if (uuid == null) return;

        PlatformPlayer player = playerService.get().getPlatformPlayer(uuid);
        if (player == null) return;

        listenerRegistry.get().run(PlayerQuitEvent.class, new PlayerQuitEvent(player, removeQuitMessage));
    }

    protected void executePlayerCommandSend(Object rawPlayer, Consumer<String> removeCommand) {
        UUID uuid = playerAdapter.get().getUUID(rawPlayer);
        if (uuid == null) return;

        PlatformPlayer player = playerService.get().getPlatformPlayer(uuid);
        if (player == null) return;

        listenerRegistry.get().run(PlayerCommandSendEvent.class, new PlayerCommandSendEvent(player, removeCommand));
    }
}