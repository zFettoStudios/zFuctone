package com.zfettostudios.zfuctone.constructor;

import com.zfettostudios.zfuctone.model.lifecycle.Reloadable;
import com.zfettostudios.zfuctone.model.value.command.CommandValue;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface CommandConstructor extends Reloadable<CommandConstructor> {
    @NonNull CommandConstructor register(@NonNull CommandValue command);
    @NonNull CommandConstructor unregister(@NonNull String name);
}