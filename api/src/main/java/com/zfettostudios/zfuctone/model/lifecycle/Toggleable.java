package com.zfettostudios.zfuctone.model.lifecycle;

import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Toggleable<T> {
    @NonNull T enable();
    @NonNull T disable();
}
