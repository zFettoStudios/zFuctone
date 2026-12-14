package com.zfettostudios.zfuctone.constructor.listener;

import lombok.RequiredArgsConstructor;

import com.zfettostudios.zfuctone.annotation.event.EventHandler;
import com.zfettostudios.zfuctone.constructor.CommandConstructorImpl;
import com.zfettostudios.zfuctone.model.event.player.PlayerCommandSendEvent;

import java.util.List;

@RequiredArgsConstructor
public class CommandConstructorListener {
    private final CommandConstructorImpl commandConstructor;

    @EventHandler
    public void onCommandSend(PlayerCommandSendEvent event) {
        for (List<String> aliases : commandConstructor.getNotDisplayInTabAliases()) event.commands().removeAll(aliases);
    }
}
