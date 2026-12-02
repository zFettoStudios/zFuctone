package com.zfettostudios.zfuctone.module.command;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.dispatcher.MessageDispatcher;
import com.zfettostudios.zfuctone.platform.registry.CommandRegistry;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;

public abstract class ModuleCommand {
    protected static final LazyInstance<CommandRegistry> commandRegistry;
    protected static final LazyInstance<MessageDispatcher> messageDispatcher;

    static {
        commandRegistry = LazyInstance.builder(CommandRegistry.class).get(ZFuctone::commandRegistry).build();
        messageDispatcher = LazyInstance.builder(MessageDispatcher.class).get(ZFuctone::messageDispatcher).build();
    }
}
