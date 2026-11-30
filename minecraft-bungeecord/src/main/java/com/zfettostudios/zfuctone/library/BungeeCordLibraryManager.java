package com.zfettostudios.zfuctone.library;

import com.zfettostudios.zfuctone.model.constant.type.PlatformType;

import java.nio.file.Path;

public class BungeeCordLibraryManager extends LibraryManagerImpl {
    public BungeeCordLibraryManager(Path dataDirectory) {
        super(dataDirectory, PlatformType.BUNGEECORD, "cloud-bungee", "packeteventsmodern-bungeecord");
    }
}
