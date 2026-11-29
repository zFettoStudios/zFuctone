package com.zfettostudios.zfuctone.library.maven;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Element;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The raw content of a POM file. Values are not interpolated and parents are not merged.
 */
public record MavenPom(
    @Nullable String groupId,
    @NonNull String artifactId,
    @Nullable String version,
    @Nullable MavenCoordinates parent,
    @NonNull Map<String, String> properties,
    @NonNull List<MavenDependency> managedDependencies,
    @NonNull List<MavenDependency> dependencies
) {

    public static @NonNull MavenPom read(@NonNull InputStream input) throws IOException {
        Element project = MavenXml.parse(input);

        String artifactId = MavenXml.text(project, "artifactId")
            .orElseThrow(() -> new IOException("POM does not declare an artifactId"));

        Optional<Element> parentElement = MavenXml.child(project, "parent");
        MavenCoordinates parent = parentElement.isPresent() ? readParent(parentElement.get()) : null;

        Map<String, String> properties = MavenXml.child(project, "properties")
            .map(MavenXml::properties)
            .orElseGet(Map::of);

        List<MavenDependency> managed = new ArrayList<>();
        Optional<Element> management = MavenXml.child(project, "dependencyManagement")
            .flatMap(container -> MavenXml.child(container, "dependencies"));
        if (management.isPresent()) readDependencies(management.get(), managed);

        List<MavenDependency> dependencies = new ArrayList<>();
        Optional<Element> declared = MavenXml.child(project, "dependencies");
        if (declared.isPresent()) readDependencies(declared.get(), dependencies);

        return new MavenPom(
            MavenXml.text(project, "groupId").orElse(null),
            artifactId,
            MavenXml.text(project, "version").orElse(null),
            parent,
            properties,
            List.copyOf(managed),
            List.copyOf(dependencies)
        );
    }

    private static MavenCoordinates readParent(Element parent) throws IOException {
        return new MavenCoordinates(
            MavenXml.text(parent, "groupId").orElseThrow(() -> new IOException("Parent POM has no groupId")),
            MavenXml.text(parent, "artifactId").orElseThrow(() -> new IOException("Parent POM has no artifactId")),
            MavenXml.text(parent, "version").orElseThrow(() -> new IOException("Parent POM has no version"))
        );
    }

    private static void readDependencies(Element container, List<MavenDependency> target) throws IOException {
        for (Element element : MavenXml.children(container, "dependency")) {
            target.add(readDependency(element));
        }
    }

    private static MavenDependency readDependency(Element element) throws IOException {
        List<MavenExclusion> exclusions = new ArrayList<>();
        for (Element container : MavenXml.children(element, "exclusions")) {
            for (Element exclusion : MavenXml.children(container, "exclusion")) {
                exclusions.add(new MavenExclusion(
                    MavenXml.text(exclusion, "groupId").orElseThrow(() -> new IOException("Exclusion has no groupId")),
                    MavenXml.text(exclusion, "artifactId").orElseThrow(() -> new IOException("Exclusion has no artifactId"))
                ));
            }
        }

        return new MavenDependency(
            MavenXml.text(element, "groupId").orElseThrow(() -> new IOException("Dependency has no groupId")),
            MavenXml.text(element, "artifactId").orElseThrow(() -> new IOException("Dependency has no artifactId")),
            MavenXml.text(element, "version").orElse(null),
            MavenXml.text(element, "type").orElse("jar"),
            MavenXml.text(element, "classifier").orElse(null),
            MavenXml.text(element, "scope").orElse(null),
            MavenXml.text(element, "optional").map(Boolean::parseBoolean).orElse(false),
            List.copyOf(exclusions)
        );
    }
}
