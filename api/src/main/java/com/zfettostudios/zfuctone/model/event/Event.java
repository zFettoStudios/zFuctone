package com.zfettostudios.zfuctone.model.event;

import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Event<T> {
    boolean cancelled();

    @NonNull T cancelled(boolean cancelled);

    enum Priority {
        LOWEST,
        LOW,
        NORMAL,
        HIGH,
        HIGHEST,
        MONITOR
    }
}