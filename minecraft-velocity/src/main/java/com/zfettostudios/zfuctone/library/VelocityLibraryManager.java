package com.zfettostudios.zfuctone.library;

import java.nio.file.Path;

public class VelocityLibraryManager extends LibraryManagerImpl {
    public VelocityLibraryManager(Path dataDirectory) {
        super(dataDirectory, "cloud-velocity", "packeteventsmodern-velocity");
    }
}
