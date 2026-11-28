package com.zfettostudios.zfuctone.resolver.library;

import java.nio.file.Path;

public class BungeeCordLibraryResolver extends LibraryResolverImpl {
    public BungeeCordLibraryResolver(Path dataDirectory) {
        super(dataDirectory);

        cloudArtifacts.add("cloud-bungee");
        packetEventsArtifacts.add("packeteventsmodern-spigot");
    }
}
