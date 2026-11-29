package com.zfettostudios.zfuctone.library.maven;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.UnaryOperator;

public record MavenDependency(
    @NonNull String groupId,
    @NonNull String artifactId,
    @Nullable String version,
    @NonNull String type,
    @Nullable String classifier,
    @Nullable String scope,
    boolean optional,
    @NonNull List<MavenExclusion> exclusions
) {

    public @NonNull String conflictKey() {
        return groupId + ':' + artifactId + ':' + type + ':' + (classifier == null ? "" : classifier);
    }

    public @NonNull MavenDependency interpolate(@NonNull UnaryOperator<String> interpolator) {
        return new MavenDependency(
            interpolator.apply(groupId),
            interpolator.apply(artifactId),
            version == null ? null : interpolator.apply(version),
            type,
            classifier == null ? null : interpolator.apply(classifier),
            scope,
            optional,
            exclusions.stream()
                .map(exclusion -> new MavenExclusion(interpolator.apply(exclusion.groupId()), interpolator.apply(exclusion.artifactId())))
                .toList()
        );
    }
}
