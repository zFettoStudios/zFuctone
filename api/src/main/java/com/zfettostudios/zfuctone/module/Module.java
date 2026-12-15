package com.zfettostudios.zfuctone.module;

import com.zfettostudios.zfuctone.model.config.setting.EnableSetting;
import com.zfettostudios.zfuctone.model.config.setting.PermissionSetting;
import com.zfettostudios.zfuctone.model.lifecycle.Reloadable;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Module extends Reloadable {
    boolean isEnable();
    boolean isDisable();

    @NonNull EnableSetting config();

    @NonNull PermissionSetting permission();

    @NonNull Class<? extends Module> moduleClass();
}