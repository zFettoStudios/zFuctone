package com.zfettostudios.zfuctone.model.value.action;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.Targets;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;

public interface Action {
    static @NonNull Action empty() {
        return new SendMessageAction(false, Targets.empty(), ListOrString.empty(), Destination.empty());
    }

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