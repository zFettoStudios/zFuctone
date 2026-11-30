package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;

import java.util.ArrayList;
import java.util.List;

final class DefaultLibraries {
    private static final String LIBRARIES = BuildConstant.PROJECT_PATH_LIBRARIES;
    private static final String MAVEN = BuildConstant.MAVEN_REPOSITORY;
    private static final String CODEMC = BuildConstant.CODEMC_REPOSITORY;

    private static final String GSON = "com{}google{}gson";
    private static final String GOOGLE_COMMON = "com{}google{}common";
    private static final String CLOUD = "org{}incendo{}cloud";
    private static final String GEANTYREF = "io{}leangen{}geantyref";

    private static final List<String> ADVENTURE_ARTIFACTS = List.of(
        "adventure-api",
        "adventure-nbt",
        "adventure-key",
        "adventure-text-minimessage",
        "adventure-text-serializer-ansi",
        "adventure-text-serializer-plain",
        "adventure-text-serializer-legacy",
        "adventure-text-serializer-gson",
        "adventure-text-logger-slf4j"
    );

    private DefaultLibraries() {
        throw new UnsupportedOperationException("Utility class");
    }

    static List<Library> create(String cloudPlatformArtifact, String packetEventsPlatformArtifact) {
        List<Library> libraries = new ArrayList<>();

        libraries.add(Library.builder()
            .groupId("com{}github{}zfettostudios")
            .artifactId("zjtime")
            .version(BuildConstant.ZJTIME_VERSION)
            .repository(BuildConstant.JITPACK_REPOSITORY)
            .relocate("com{}zfettostudios{}zjtime", relocated("zjtime"))
            .build());

        libraries.add(Library.builder()
            .groupId("tools{}jackson{}dataformat")
            .artifactId("jackson-dataformat-yaml")
            .version(BuildConstant.JACKSON_VERSION)
            .repository(MAVEN)
            .resolveTransitiveDependencies(true)
            .relocate("com{}fasterxml{}jackson", relocated("jackson"))
            .relocate("tools{}jackson", relocated("jackson"))
            .relocate("org{}snakeyaml{}engine", relocated("snakeyaml"))
            .relocate(GOOGLE_COMMON, relocated("google.common"))
            .relocate(GSON, relocated("gson"))
            .build());

        libraries.add(Library.builder()
            .groupId("org{}snakeyaml")
            .artifactId("snakeyaml-engine")
            .version(BuildConstant.SNAKEYAML_VERSION)
            .repository(MAVEN)
            .resolveTransitiveDependencies(true)
            .relocate("org{}snakeyaml{}engine", relocated("snakeyaml"))
            .relocate(GOOGLE_COMMON, relocated("google.common"))
            .relocate(GSON, relocated("gson"))
            .build());

        for (String artifact : ADVENTURE_ARTIFACTS) {
            libraries.add(Library.builder()
                .groupId("net{}kyori")
                .artifactId(artifact)
                .version(BuildConstant.ADVENTURE_VERSION)
                .repository(MAVEN)
                .relocate(GSON, relocated("gson"))
                .build());
        }

        libraries.add(cloud("cloud-core", BuildConstant.CLOUD_CORE_VERSION));
        libraries.add(cloud("cloud-brigadier", BuildConstant.CLOUD_MINECRAFT_VERSION));
        libraries.add(cloud(cloudPlatformArtifact, BuildConstant.CLOUD_MINECRAFT_VERSION));

        for (String artifact : List.of("packeteventsmodern-api", "packeteventsmodern-netty-common", packetEventsPlatformArtifact)) {
            libraries.add(packetEvents(artifact));
        }

        return libraries;
    }

    private static Library cloud(String artifact, String version) {
        return Library.builder()
            .groupId("org{}incendo")
            .artifactId(artifact)
            .version(version)
            .repository(MAVEN)
            .resolveTransitiveDependencies(true)
            .relocate(CLOUD, relocated("cloud"))
            .relocate(GEANTYREF, relocated("geantyref"))
            .build();
    }

    private static Library packetEvents(String artifact) {
        return Library.builder()
            .groupId("net{}flectone")
            .artifactId(artifact)
            .version(BuildConstant.PACKETEVENTSMODERN_VERSION)
            .repository(MAVEN)
            .fallbackRepository(CODEMC)
            .relocate("com{}github{}retrooper{}packetevents", relocated("packetevents"))
            .relocate("io{}github{}retrooper{}packetevents", relocated("packetevents.impl"))
            .relocate(GSON, relocated("gson"))
            .relocate("org{}slf4j", relocated("slf4j"))
            .build();
    }

    private static String relocated(String name) {
        return LIBRARIES + '.' + name;
    }
}
