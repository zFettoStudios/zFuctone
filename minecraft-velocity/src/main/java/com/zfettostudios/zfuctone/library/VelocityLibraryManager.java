package com.zfettostudios.zfuctone.library;

import java.nio.file.Path;

public class VelocityLibraryManager extends LibraryManagerImpl {
    public VelocityLibraryManager(Path dataDirectory) {
        super(dataDirectory);

        cloudArtifacts.add("cloud-velocity");
        packetEventsArtifacts.add("packeteventsmodern-velocity");
    }
}
