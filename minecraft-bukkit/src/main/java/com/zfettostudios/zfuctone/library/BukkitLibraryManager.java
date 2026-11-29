package com.zfettostudios.zfuctone.library;

import com.zfettostudios.zfuctone.model.constant.type.PlatformType;

import java.nio.file.Path;

public class BukkitLibraryManager extends LibraryManagerImpl {
    public BukkitLibraryManager(Path dataDirectory, PlatformType platformType) {
        super(dataDirectory);

        if (platformType == PlatformType.BUKKIT) cloudArtifacts.add("cloud-bukkit");
        else cloudArtifacts.add("cloud-paper");

        packetEventsArtifacts.add("packeteventsmodern-spigot");
    }
}
