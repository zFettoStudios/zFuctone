package com.zfettostudios.zfuctone.library.maven;

import org.jspecify.annotations.NonNull;

public record MavenCoordinates(@NonNull String groupId, @NonNull String artifactId, @NonNull String version) {

    @Override
    public String toString() {
        return groupId + ':' + artifactId + ':' + version;
    }
}
