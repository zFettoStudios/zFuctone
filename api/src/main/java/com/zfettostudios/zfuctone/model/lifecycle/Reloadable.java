package com.zfettostudios.zfuctone.model.lifecycle;

import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Reloadable<T> extends Toggleable<T> {
    @NonNull T reload();
}
