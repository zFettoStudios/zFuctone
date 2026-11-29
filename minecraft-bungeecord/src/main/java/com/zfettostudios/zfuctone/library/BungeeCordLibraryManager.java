package com.zfettostudios.zfuctone.library;

import java.nio.file.Path;

public class BungeeCordLibraryManager extends LibraryManagerImpl {
    public BungeeCordLibraryManager(Path dataDirectory) {
        super(dataDirectory);

        cloudArtifacts.add("cloud-bungee");
        packetEventsArtifacts.add("packeteventsmodern-spigot");
    }
}
