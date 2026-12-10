package com.zfettostudios.zfuctone.module.message.join.listener;

import lombok.RequiredArgsConstructor;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.annotation.event.EventHandler;
import com.zfettostudios.zfuctone.dispatcher.GetMessage;
import com.zfettostudios.zfuctone.dispatcher.MessageDispatcher;
import com.zfettostudios.zfuctone.model.context.MessageContext;
import com.zfettostudios.zfuctone.model.event.player.PlayerJoinEvent;
import com.zfettostudios.zfuctone.module.message.join.JoinModule;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;

@RequiredArgsConstructor
public class JoinModuleListener {
    private final LazyInstance<MessageDispatcher> messageDispatcher = LazyInstance.builder(MessageDispatcher.class).get(ZFuctone::messageDispatcher).build();
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.builder(PlatformPlayerService.class).get(ZFuctone::playerService).build();
    private final JoinModule joinModule;

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (joinModule.isDisable() || !event.player().hasPermission(joinModule.permission().name())) return;

        event.removeJoinMessage();

        messageDispatcher.get().dispatch(MessageContext.builder()
            .sender(event.player())
            .getMessage(GetMessage.ofLocalization(localization ->
                localization.message().join().format().asString()))
            .destination(joinModule.config().destination())
            .everyone(true)
            .consoleIsRecipient(true)
            .recipients(new PlatformPlayer[0])
            .build());
    }
}