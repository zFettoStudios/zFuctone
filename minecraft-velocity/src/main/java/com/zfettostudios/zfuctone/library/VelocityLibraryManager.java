package com.zfettostudios.zfuctone.library;

import com.zfettostudios.zfuctone.model.constant.type.PlatformType;

import java.nio.file.Path;

public class VelocityLibraryManager extends LibraryManagerImpl {
    public VelocityLibraryManager(Path dataDirectory) {
        super(dataDirectory, PlatformType.VELOCITY, "cloud-velocity", "packeteventsmodern-velocity");
    }
}
