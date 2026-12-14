package com.zfettostudios.zfuctone.model.constant.type;

import lombok.Getter;
import com.zfettostudios.zfuctone.annotation.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.ZFuctone;

@Getter(onMethod_ = @NonNull)
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum PlatformType {
    BUKKIT("Bukkit", false, false, true),
    PAPER("Paper", false, false, true),
    VELOCITY("Velocity", true, false, false),
    BUNGEECORD("BungeeCord", true, false, false),
    FOLIA("Folia", false, false, true),
    SPONGE("Sponge", false, false, true),
    FABRIC("Fabric", false, true, false),
    NEOFORGE("Neoforge", false, true, false),
    FORGE("Forge", false, true, false),
    HYTALE("Hytale", false, false, false, true);

    private final String platformName;
    private final boolean isProxy;
    private final boolean isModLoader;
    private final boolean isBackend;
    private final boolean isHytale;
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = false)
    private Class<?> platformLoaderClass = ZFuctone.class;

    PlatformType(@NonNull String platformName, boolean isProxy, boolean isModLoader, boolean isBackend) {
        this.platformName = platformName;
        this.isProxy = isProxy;
        this.isModLoader = isModLoader;
        this.isBackend = isBackend;
        this.isHytale = false;
    }
}
