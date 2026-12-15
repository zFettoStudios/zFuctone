package com.zfettostudios.zfuctone.model.lifecycle;

import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Toggleable {
    @NonNull Toggleable enable();
    @NonNull Toggleable disable();
}
