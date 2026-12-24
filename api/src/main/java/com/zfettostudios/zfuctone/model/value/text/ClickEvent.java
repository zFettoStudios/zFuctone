package com.zfettostudios.zfuctone.model.value.text;

import com.zfettostudios.zfuctone.annotation.NonNull;

public record ClickEvent(@NonNull Action action, @NonNull String value) {
    public enum Action {
        OPEN_URL,
        OPEN_FILE,
        RUN_COMMAND,
        SUGGEST_COMMAND,
        CHANGE_PAGE,
        COPY_TO_CLIPBOARD
    }
}
