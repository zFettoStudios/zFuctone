package com.zfettostudios.zfuctone.module.message.quit.listener;

import lombok.RequiredArgsConstructor;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.annotation.event.EventHandler;
import com.zfettostudios.zfuctone.dispatcher.GetMessage;
import com.zfettostudios.zfuctone.dispatcher.MessageDispatcher;
import com.zfettostudios.zfuctone.model.context.MessageContext;
import com.zfettostudios.zfuctone.model.event.player.PlayerQuitEvent;
import com.zfettostudios.zfuctone.module.message.quit.QuitModule;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;

@RequiredArgsConstructor
public class QuitModuleListener {
    private final LazyInstance<MessageDispatcher> messageDispatcher = LazyInstance.builder(MessageDispatcher.class).get(ZFuctone::messageDispatcher).build();
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.builder(PlatformPlayerService.class).get(ZFuctone::playerService).build();
    private final QuitModule quitModule;

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (quitModule.isDisable() || !event.player().hasPermission(quitModule.permission().name())) return;

        event.removeQuitMessage();

        messageDispatcher.get().dispatch(MessageContext.builder()
            .sender(event.player())
            .getMessage(GetMessage.ofLocalization(localization ->
                localization.message().quit().format().asString()))
            .destination(quitModule.config().destination())
            .everyone(true)
            .consoleIsRecipient(false)
            .recipients(new PlatformPlayer[0])
            .build());
    }
}
