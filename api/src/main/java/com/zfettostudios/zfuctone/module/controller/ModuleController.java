package com.zfettostudios.zfuctone.module.controller;

import com.zfettostudios.zfuctone.model.lifecycle.Reloadable;
import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.Map;

public interface ModuleController extends Reloadable {
    @NonNull <T extends Module> T register(@NonNull Class<T> moduleClass, Module module);
    @Nullable <T extends Module> T unregister(@NonNull Class<T> moduleClass);

    <T extends Module> T get(@NonNull Class<T> moduleClass);

    @NonNull Map<Class<? extends Module>, Module> modules();
}