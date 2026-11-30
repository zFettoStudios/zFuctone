package com.zfettostudios.zfuctone.model.constant.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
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
    FORGE("Forge", false, true, false),;

    private final String platformName;
    private final boolean isProxy;
    private final boolean isModLoader;
    private final boolean isBackand;
}
