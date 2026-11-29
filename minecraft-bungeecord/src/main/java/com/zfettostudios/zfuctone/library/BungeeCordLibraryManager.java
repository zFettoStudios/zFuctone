package com.zfettostudios.zfuctone.library;

import java.nio.file.Path;

public class BungeeCordLibraryManager extends LibraryManagerImpl {
    public BungeeCordLibraryManager(Path dataDirectory) {
        super(dataDirectory, "cloud-bungee", "packeteventsmodern-bungeecord");
    }
}
