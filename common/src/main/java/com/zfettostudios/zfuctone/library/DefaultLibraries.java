package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;

import java.util.ArrayList;
import java.util.List;

/**
 * The complete list of libraries downloaded at runtime. Dependencies of the libraries are NOT resolved from their POM
 * files: everything that is needed is listed here explicitly. To add a library, add it to the matching method below.
 *
 * <p>Every library is relocated with the same rules that {@code build.gradle} applies to the plugin classes
 * (see {@link #relocations(PlatformType)}), otherwise the plugin and the libraries would not see each other.
 */
final class DefaultLibraries {
    private DefaultLibraries() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * @param required libraries without which the plugin cannot work; a failed download stops the plugin
     * @param optional libraries that may be provided by the platform or may not exist; a failed download is only logged
     */
    record Plan(List<Library> required, List<Library> optional) {
    }

    static Plan create(PlatformType platform, String cloudPlatformArtifact, String packetEventsPlatformArtifact) {
        List<String[]> relocations = relocations(platform);
        List<Library> required = new ArrayList<>();
        List<Library> optional = new ArrayList<>();

        // zJTime
        required.add(library(relocations, "com{}github{}zfettostudios", "zjtime", BuildConstant.ZJTIME_VERSION, BuildConstant.JITPACK_REPOSITORY, null));

        // Jackson 3 (core, databind, yaml) with its annotations (Jackson 2 group) and the YAML engine
        required.add(library(relocations, "tools{}jackson{}core", "jackson-core", BuildConstant.JACKSON_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        required.add(library(relocations, "tools{}jackson{}core", "jackson-databind", BuildConstant.JACKSON_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        required.add(library(relocations, "com{}fasterxml{}jackson{}core", "jackson-annotations", BuildConstant.JACKSON_ANNOTATIONS_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        required.add(library(relocations, "tools{}jackson{}dataformat", "jackson-dataformat-yaml", BuildConstant.JACKSON_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        required.add(library(relocations, "tools{}jackson{}dataformat", "jackson-dataformat-toml", BuildConstant.JACKSON_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        required.add(library(relocations, "org{}snakeyaml", "snakeyaml-engine", BuildConstant.SNAKEYAML_VERSION, BuildConstant.MAVEN_REPOSITORY, null));

        // used by the plugin (MessageFormatter) and by PacketEvents
        required.add(library(relocations, "org{}slf4j", "slf4j-api", BuildConstant.SLF4J_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        required.add(library(relocations, "com{}google{}code{}gson", "gson", BuildConstant.GSON_VERSION, BuildConstant.MAVEN_REPOSITORY, null));

        // Caffeine
        required.add(library(relocations, "com{}github{}ben-manes{}caffeine", "caffeine", BuildConstant.CAFFEINE_VERSION, BuildConstant.MAVEN_REPOSITORY, null));

        addCloud(required, relocations, platform, cloudPlatformArtifact);

        // PacketEvents
        for (String artifact : List.of("packeteventsmodern-api", "packeteventsmodern-netty-common", packetEventsPlatformArtifact)) {
            required.add(library(relocations, "net{}flectone", artifact, BuildConstant.PACKETEVENTSMODERN_VERSION, BuildConstant.MAVEN_REPOSITORY, BuildConstant.MAVEN_REPOSITORY));
        }

        // PacketEvents needs Adventure NBT, which no platform contains
        required.add(adventure(relocations, "adventure-nbt"));

        addAdventure(required, optional, relocations, platform);

        return new Plan(List.copyOf(required), List.copyOf(optional));
    }

    private static void addCloud(List<Library> required, List<String[]> relocations, PlatformType platform, String platformArtifact) {
        required.add(library(relocations, "org{}incendo", "cloud-core", BuildConstant.CLOUD_CORE_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        required.add(library(relocations, "org{}incendo", "cloud-services", BuildConstant.CLOUD_CORE_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        required.add(library(relocations, "io{}leangen{}geantyref", "geantyref", BuildConstant.GEANTYREF_VERSION, BuildConstant.MAVEN_REPOSITORY, null));

        // Brigadier support of the cloud platform modules (BungeeCord has no Brigadier)
        if (platform != PlatformType.BUNGEECORD) {
            required.add(cloudMinecraft(relocations, "cloud-brigadier"));
        }

        // cloud-paper is built on top of cloud-bukkit
        if (platformArtifact.equals("cloud-paper")) {
            required.add(cloudMinecraft(relocations, "cloud-bukkit"));
        }

        required.add(cloudMinecraft(relocations, platformArtifact));
    }

    private static Library cloudMinecraft(List<String[]> relocations, String artifact) {
        return library(relocations, "org{}incendo", artifact, BuildConstant.CLOUD_MINECRAFT_VERSION, BuildConstant.MAVEN_REPOSITORY, null);
    }

    /**
     * Paper, Folia and Velocity already contain Adventure (except NBT, see {@link #create}), so nothing more is downloaded there.
     * On Bukkit (Spigot) it is added as it is, on BungeeCord it is relocated.
     */
    private static void addAdventure(List<Library> required, List<Library> optional, List<String[]> relocations, PlatformType platform) {
        if (platform != PlatformType.BUKKIT && platform != PlatformType.BUNGEECORD) return;

        for (String artifact : List.of(
            "adventure-api",
            "adventure-key",
            "adventure-text-minimessage",
            "adventure-text-serializer-gson",
            "adventure-text-serializer-legacy",
            "adventure-text-serializer-plain",
            "adventure-text-console-slf4j"
        )) {
            required.add(adventure(relocations, artifact));
        }

        // dependencies of the modules above; they are optional because they do not exist in every Adventure version
        for (String artifact : List.of(
            "adventure-text-serializer-json",
            "adventure-text-serializer-commons",
            "adventure-text-serializer-ansi"
        )) {
            optional.add(adventure(relocations, artifact));
        }

        optional.add(library(relocations, "net{}kyori", "ansi", BuildConstant.ADVENTURE_ANSI_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        optional.add(library(relocations, "net{}kyori", "examination-api", BuildConstant.EXAMINATION_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        optional.add(library(relocations, "net{}kyori", "examination-string", BuildConstant.EXAMINATION_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
        optional.add(library(relocations, "net{}kyori", "option", BuildConstant.OPTION_VERSION, BuildConstant.MAVEN_REPOSITORY, null));
    }

    private static Library adventure(List<String[]> relocations, String artifact) {
        return library(relocations, "net{}kyori", artifact, BuildConstant.ADVENTURE_VERSION, BuildConstant.MAVEN_REPOSITORY, null);
    }

    private static Library library(List<String[]> relocations, String groupId, String artifactId, String version,
                                   String repository, String fallbackRepository) {
        Library.Builder builder = Library.builder()
            .groupId(groupId)
            .artifactId(artifactId)
            .version(version)
            .repository(repository);

        if (fallbackRepository != null) builder.fallbackRepository(fallbackRepository);
        relocations.forEach(rule -> builder.relocate(rule[0], rule[1]));

        return builder.build();
    }

    /**
     * The same relocations as in the {@code shadowJar} block of build.gradle, for the libraries that are downloaded
     * (ASM, NanoJson and Libby are packed into the plugin jar, so they are not listed here).
     * {@code assets.mappings} is intentionally missing: the plugin jar does not contain PacketEvents, and the runtime
     * relocator moves files but cannot rewrite the resource paths inside classes, so moving them would break PacketEvents.
     */
    private static List<String[]> relocations(PlatformType platform) {
        List<String[]> rules = new ArrayList<>(List.of(
            rule("tools{}jackson", relocated("jackson")),
            rule("com{}fasterxml{}jackson", relocated("jackson")),
            rule("org{}snakeyaml{}engine", relocated("snakeyaml")),
            rule("com{}zfettostudios{}zjtime", relocated("zjtime")),
            rule("org{}incendo{}cloud", relocated("cloud")),
            rule("io{}leangen{}geantyref", relocated("cloud")),
            rule("com{}google{}gson", relocated("gson")),
            rule("com{}github{}retrooper{}packetevents", relocated("packetevents")),
            rule("io{}github{}retrooper{}packetevents", relocated("packetevents.impl")),
            rule("org{}slf4j", relocated("slf4j"))
        ));

        // build.gradle does not relocate Adventure in the Bukkit and Velocity modules
        if (platform != PlatformType.BUKKIT && platform != PlatformType.PAPER
            && platform != PlatformType.FOLIA && platform != PlatformType.VELOCITY) {
            rules.add(rule("net{}kyori", BuildConstant.PROJECT_PATH_LIBRARIES));
        }

        return rules;
    }

    private static String[] rule(String pattern, String relocated) {
        return new String[]{pattern, relocated};
    }

    private static String relocated(String name) {
        return BuildConstant.PROJECT_PATH_LIBRARIES + '.' + name;
    }
}
