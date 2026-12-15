package com.zfettostudios.zfuctone.model.event;

import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Event {
    boolean cancelled();

    @NonNull Event cancelled(boolean cancelled);

    enum Priority {
        LOWEST,
        LOW,
        NORMAL,
        HIGH,
        HIGHEST,
        MONITOR
    }
}