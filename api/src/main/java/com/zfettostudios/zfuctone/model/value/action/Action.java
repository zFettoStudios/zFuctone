package com.zfettostudios.zfuctone.model.value.action;

import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Action {
    boolean enable();
    @NonNull Action enable(boolean enable);

    @NonNull Type type();

    enum Type {
        SEND_MESSAGE,
        PLAY_SOUND,
        EXECUTE_COMMAND,
        SEND_TO_SERVER,
        GIVE_PERMISSION,
        TAKE_PERMISSION,
        SUDO_MESSAGE,
        CORE_COMPONENT,
        CONDITION
    }
}