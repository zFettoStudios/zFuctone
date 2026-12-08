package com.zfettostudios.zfuctone.model.value.action;

import org.jspecify.annotations.NonNull;

public interface Action {
    boolean enable();
    @NonNull Action enable(boolean enable);

    @NonNull Type type();

    enum Type {
        SEND_MESSAGE,
        PLAY_SOUND,
        EXECUTE_COMMAND,
        SEND_TO_SERVER,
        GRANT_PERMISSION,
        TAKE_PERMISSION,
        SUDO_MESSAGE,
        RELOAD_CORE_COMPONENT,
        DISABLE_CORE_COMPONENT,
        ENABLE_CORE_COMPONENT
    }
}