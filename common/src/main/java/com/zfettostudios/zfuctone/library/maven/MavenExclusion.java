package com.zfettostudios.zfuctone.library.maven;

import org.jspecify.annotations.NonNull;

public record MavenExclusion(@NonNull String groupId, @NonNull String artifactId) {

    public boolean matches(@NonNull String groupId, @NonNull String artifactId) {
        return (this.groupId.equals("*") || this.groupId.equals(groupId))
            && (this.artifactId.equals("*") || this.artifactId.equals(artifactId));
    }
}
