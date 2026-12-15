package com.zfettostudios.zfuctone.platform.registry;

import com.zfettostudios.zfuctone.model.constant.minecraft.world.PermissionType;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface PermissionRegistry {
    @NonNull PermissionRegistry register(@NonNull Class<?> moduleClass, @NonNull String permission,
                                         @NonNull PermissionType type);

    @NonNull PermissionRegistry unregister(@NonNull String permission);

    @NonNull PermissionRegistry unregister(@NonNull Class<?> moduleClass, @NonNull String permission);

    @NonNull PermissionRegistry unregisterAll(@NonNull Class<?> moduleClass);

    @NonNull PermissionRegistry unregisterAll();
}