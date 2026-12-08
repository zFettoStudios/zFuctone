package com.zfettostudios.zfuctone.constructor;

import com.zfettostudios.zfuctone.model.lifecycle.Reloadable;
import com.zfettostudios.zfuctone.model.value.command.Command;
import org.jspecify.annotations.NonNull;

public interface CommandConstructor extends Reloadable<CommandConstructor> {
    @NonNull CommandConstructor register(@NonNull Command command);
}