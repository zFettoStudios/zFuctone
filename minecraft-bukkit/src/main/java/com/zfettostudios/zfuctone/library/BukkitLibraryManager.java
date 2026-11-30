package com.zfettostudios.zfuctone.library;

import com.zfettostudios.zfuctone.model.constant.type.PlatformType;

import java.nio.file.Path;

public class BukkitLibraryManager extends LibraryManagerImpl {
    public BukkitLibraryManager(Path dataDirectory, PlatformType platformType) {
        super(dataDirectory, platformType, platformType == PlatformType.BUKKIT ? "cloud-bukkit" : "cloud-paper", "packeteventsmodern-spigot");
    }
}
