package com.zfettostudios.zfuctone.model.lifecycle;

import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Reloadable extends Toggleable {
    @NonNull Reloadable reload();
}
