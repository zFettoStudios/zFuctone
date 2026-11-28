package com.zfettostudios.zfuctone.listener;

import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class BungeeCordListener extends PlatformListener implements Listener {
    @EventHandler
    public void onPostLogin(PostLoginEvent event) {
        executePlayerJoin(event.getPlayer(), () -> {});
    }

    @EventHandler
    public void onPlayerDisconnect(PlayerDisconnectEvent event) {
        executePlayerQuit(event.getPlayer(), () -> {});
    }
}