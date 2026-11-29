package com.zfettostudios.zfuctone.library.maven;

import org.w3c.dom.Element;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Optional;

public final class MavenMetadata {
    private static final String SNAPSHOT_SUFFIX = "-SNAPSHOT";

    private MavenMetadata() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Resolves the timestamped file version of a snapshot from its {@code maven-metadata.xml}.
     *
     * @param metadata the content of {@code maven-metadata.xml}
     * @param version  the requested snapshot version, for example {@code 1.0-SNAPSHOT}
     * @return the timestamped version, for example {@code 1.0-20240101.120000-3}, or the requested version when the
     * metadata describes a local copy
     */
    public static Optional<String> snapshotVersion(byte[] metadata, String version) throws IOException {
        Element root = MavenXml.parse(new ByteArrayInputStream(metadata));
        Optional<Element> snapshot = MavenXml.child(root, "versioning").flatMap(versioning -> MavenXml.child(versioning, "snapshot"));
        if (snapshot.isEmpty()) return Optional.empty();

        if (MavenXml.child(snapshot.get(), "localCopy").isPresent()) return Optional.of(version);

        Optional<String> timestamp = MavenXml.text(snapshot.get(), "timestamp");
        Optional<String> buildNumber = MavenXml.text(snapshot.get(), "buildNumber");
        if (timestamp.isEmpty() || buildNumber.isEmpty()) return Optional.empty();

        String base = version.endsWith(SNAPSHOT_SUFFIX) ? version.substring(0, version.length() - SNAPSHOT_SUFFIX.length()) : version;
        return Optional.of(base + '-' + timestamp.get() + '-' + buildNumber.get());
    }
}
