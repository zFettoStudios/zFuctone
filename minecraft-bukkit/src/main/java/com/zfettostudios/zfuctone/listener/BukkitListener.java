package com.zfettostudios.zfuctone.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ConcurrentModificationException;

public class BukkitListener extends PlatformListener implements Listener {
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        executePlayerJoin(event.getPlayer(), () -> event.setJoinMessage(null));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        executePlayerQuit(event.getPlayer(), () -> event.setQuitMessage(null));
    }

    @EventHandler
    public void onCommandSend(PlayerCommandSendEvent event) {
        executePlayerCommandSend(event.getPlayer(), command -> {
            try {
                event.getCommands().remove(command);
            } catch (ConcurrentModificationException _) {
            }
        });
    }
}
