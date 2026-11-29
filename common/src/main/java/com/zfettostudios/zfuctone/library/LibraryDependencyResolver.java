package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.Util;
import com.zfettostudios.zfuctone.library.maven.MavenCoordinates;
import com.zfettostudios.zfuctone.library.maven.MavenDependency;
import com.zfettostudios.zfuctone.library.maven.MavenExclusion;
import com.zfettostudios.zfuctone.library.maven.MavenPom;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.lang.System.Logger.Level.WARNING;

/**
 * Resolves the transitive dependencies of a library from its POM files, following Maven's rules: parents and imported
 * BOMs are merged, the nearest declaration wins, optional and test-like scopes are skipped and exclusions prune their
 * subtree. Exclusions configured on the library filter the result, as they do in Libby.
 */
final class LibraryDependencyResolver {
    private static final int MAX_POM_DEPTH = 16;
    private static final int MAX_INTERPOLATION_PASSES = 8;
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}]+)}");

    private final Path saveDirectory;
    private final LibraryDownloader downloader;
    private final LibraryLogger logger;
    private final Executor executor;

    LibraryDependencyResolver(Path saveDirectory, LibraryDownloader downloader, LibraryLogger logger, Executor executor) {
        this.saveDirectory = saveDirectory;
        this.downloader = downloader;
        this.logger = logger;
        this.executor = executor;
    }

    List<Library> resolve(Library root, Collection<String> repositories) {
        Session session = new Session(repositories);
        Optional<Effective> rootPom = effective(session, new MavenCoordinates(root.getGroupId(), root.getArtifactId(), root.getVersion()), 0);
        if (rootPom.isEmpty()) {
            logger.log(WARNING, "Cannot resolve transitive dependencies of " + root + ": its POM was not found");
            return List.of();
        }

        Map<String, String> rootVersions = new HashMap<>();
        rootPom.get().managed().forEach((key, managed) -> {
            if (managed.version() != null) rootVersions.put(key, managed.version());
        });

        Set<String> visited = new HashSet<>();
        List<Node> selected = new ArrayList<>();
        List<Node> level = children(rootPom.get(), Set.of(), rootVersions, true);

        while (!level.isEmpty()) {
            List<Node> accepted = new ArrayList<>();
            for (Node node : level) {
                boolean isRoot = node.coordinates().groupId().equals(root.getGroupId()) && node.coordinates().artifactId().equals(root.getArtifactId());
                if (!isRoot && visited.add(node.conflictKey())) accepted.add(node);
            }

            List<CompletableFuture<Optional<Effective>>> loaded = accepted.stream()
                .map(node -> CompletableFuture.supplyAsync(() -> effective(session, node.coordinates(), 0), executor))
                .toList();

            List<Node> next = new ArrayList<>();
            for (int i = 0; i < accepted.size(); i++) {
                Node node = accepted.get(i);
                Optional<Effective> pom = loaded.get(i).join();
                if (pom.isEmpty()) {
                    logger.log(WARNING, "Skipping " + node.coordinates() + " because its POM was not found");
                    continue;
                }

                selected.add(node);
                next.addAll(children(pom.get(), node.excludedChildren(), rootVersions, false));
            }

            level = next;
        }

        return selected.stream()
            .filter(node -> node.type().equals("jar") || node.type().equals("bundle"))
            .filter(node -> root.getExcludedTransitiveDependencies().stream()
                .noneMatch(excluded -> excluded.getGroupId().equals(node.coordinates().groupId())
                    && excluded.getArtifactId().equals(node.coordinates().artifactId())))
            .map(node -> toLibrary(root, node))
            .toList();
    }

    private Library toLibrary(Library root, Node node) {
        Library.Builder builder = Library.builder()
            .groupId(node.coordinates().groupId())
            .artifactId(node.coordinates().artifactId())
            .version(node.coordinates().version())
            .classifier(node.classifier())
            .isolatedLoad(root.isIsolatedLoad())
            .loaderId(root.getLoaderId());

        root.getRepositories().forEach(builder::repository);
        root.getFallbackRepositories().forEach(builder::fallbackRepository);
        root.getRelocations().forEach(builder::relocate);

        return builder.build();
    }

    private List<Node> children(Effective pom, Set<MavenExclusion> parentExclusions, Map<String, String> rootVersions, boolean rootLevel) {
        List<Node> nodes = new ArrayList<>();
        for (MavenDependency dependency : pom.dependencies()) {
            if (dependency.optional() || !isTransitiveScope(dependency.scope())) continue;
            if (isExcluded(parentExclusions, dependency.groupId(), dependency.artifactId())) continue;

            String key = dependency.conflictKey();
            String version = rootLevel ? null : rootVersions.get(key);
            if (version == null) version = dependency.version() != null ? dependency.version() : managedVersion(pom, key);
            if (version == null || version.isBlank() || version.contains("${")) {
                logger.log(WARNING, "Skipping " + dependency.groupId() + ':' + dependency.artifactId() + " because its version is unresolved");
                continue;
            }

            Set<MavenExclusion> excludedChildren = new HashSet<>(parentExclusions);
            excludedChildren.addAll(dependency.exclusions());
            nodes.add(new Node(
                new MavenCoordinates(dependency.groupId(), dependency.artifactId(), version),
                dependency.type(),
                dependency.classifier(),
                Set.copyOf(excludedChildren)
            ));
        }

        return nodes;
    }

    private Optional<Effective> effective(Session session, MavenCoordinates coordinates, int depth) {
        if (depth > MAX_POM_DEPTH) {
            logger.log(WARNING, "The POM hierarchy of " + coordinates + " is deeper than " + MAX_POM_DEPTH);
            return Optional.empty();
        }

        Optional<MavenPom> loaded = pom(session, coordinates);
        if (loaded.isEmpty()) return Optional.empty();

        MavenPom pom = loaded.get();
        Effective parent = null;
        if (pom.parent() != null) {
            parent = effective(session, pom.parent(), depth + 1).orElse(null);
            if (parent == null) return Optional.empty();
        }

        String groupId = pom.groupId() != null ? pom.groupId() : parent != null ? parent.groupId() : null;
        String version = pom.version() != null ? pom.version() : parent != null ? parent.version() : null;
        if (groupId == null || version == null) {
            logger.log(WARNING, "The POM " + coordinates + " does not declare its groupId or version");
            return Optional.empty();
        }

        Map<String, String> properties = new HashMap<>();
        if (parent != null) properties.putAll(parent.properties());
        properties.putAll(pom.properties());

        Map<String, String> lookup = new HashMap<>(properties);
        lookup.put("project.groupId", groupId);
        lookup.put("pom.groupId", groupId);
        lookup.put("project.artifactId", pom.artifactId());
        lookup.put("pom.artifactId", pom.artifactId());
        lookup.put("project.version", version);
        lookup.put("pom.version", version);
        lookup.put("version", version);
        if (pom.parent() != null) {
            lookup.put("project.parent.groupId", pom.parent().groupId());
            lookup.put("project.parent.artifactId", pom.parent().artifactId());
            lookup.put("project.parent.version", pom.parent().version());
        }

        Map<String, MavenDependency> managed = new LinkedHashMap<>();
        if (parent != null) managed.putAll(parent.managed());

        List<MavenDependency> imports = new ArrayList<>();
        for (MavenDependency declared : pom.managedDependencies()) {
            MavenDependency dependency = declared.interpolate(value -> interpolate(value, lookup));
            if ("import".equals(dependency.scope()) && "pom".equals(dependency.type())) {
                imports.add(dependency);
            } else {
                managed.put(dependency.conflictKey(), dependency);
            }
        }

        for (MavenDependency bom : imports) {
            if (bom.version() == null) continue;

            effective(session, new MavenCoordinates(bom.groupId(), bom.artifactId(), bom.version()), depth + 1)
                .ifPresent(imported -> imported.managed().forEach(managed::putIfAbsent));
        }

        Map<String, MavenDependency> dependencies = new LinkedHashMap<>();
        if (parent != null) parent.dependencies().forEach(dependency -> dependencies.put(dependency.conflictKey(), dependency));
        for (MavenDependency declared : pom.dependencies()) {
            MavenDependency dependency = declared.interpolate(value -> interpolate(value, lookup));
            dependencies.put(dependency.conflictKey(), dependency);
        }

        return Optional.of(new Effective(groupId, version, Map.copyOf(properties), Map.copyOf(managed), List.copyOf(dependencies.values())));
    }

    private Optional<MavenPom> pom(Session session, MavenCoordinates coordinates) {
        CompletableFuture<Optional<MavenPom>> future = new CompletableFuture<>();
        CompletableFuture<Optional<MavenPom>> existing = session.poms.putIfAbsent(coordinates, future);
        if (existing != null) return existing.join();

        future.complete(loadPom(session, coordinates));
        return future.join();
    }

    private Optional<MavenPom> loadPom(Session session, MavenCoordinates coordinates) {
        boolean snapshot = coordinates.version().endsWith("-SNAPSHOT");
        Path cache = saveDirectory.resolve(Util.craftPartialPath(coordinates.artifactId(), coordinates.groupId(), coordinates.version())
            + coordinates.artifactId() + '-' + coordinates.version() + ".pom");

        if (!snapshot && Files.isRegularFile(cache)) {
            Optional<MavenPom> cached = read(cache);
            if (cached.isPresent()) return cached;
        }

        List<String> urls = session.repositories.stream()
            .map(repository -> downloader.resolveFileUrl(repository, coordinates.groupId(), coordinates.artifactId(), coordinates.version(), null, "pom"))
            .flatMap(Optional::stream)
            .toList();

        return downloader.tryDownload(coordinates + " POM", urls, cache, null).flatMap(this::read);
    }

    private Optional<MavenPom> read(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            return Optional.of(MavenPom.read(in));
        } catch (IOException e) {
            logger.log(WARNING, "Invalid POM " + file + ", it will be downloaded again", e);
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
                // The corrupt file is replaced by the next download anyway.
            }
            return Optional.empty();
        }
    }

    private static boolean isTransitiveScope(@Nullable String scope) {
        return scope == null || scope.equals("compile") || scope.equals("runtime");
    }

    private static boolean isExcluded(Set<MavenExclusion> exclusions, String groupId, String artifactId) {
        return exclusions.stream().anyMatch(exclusion -> exclusion.matches(groupId, artifactId));
    }

    private static @Nullable String managedVersion(Effective pom, String key) {
        MavenDependency managed = pom.managed().get(key);
        return managed == null ? null : managed.version();
    }

    private static String interpolate(String value, Map<String, String> lookup) {
        String current = value;
        for (int pass = 0; pass < MAX_INTERPOLATION_PASSES && current.contains("${"); pass++) {
            Matcher matcher = PLACEHOLDER.matcher(current);
            StringBuilder result = new StringBuilder();
            boolean replaced = false;
            while (matcher.find()) {
                String replacement = lookup.get(matcher.group(1));
                if (replacement == null) {
                    replacement = matcher.group(0);
                } else {
                    replaced = true;
                }
                matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
            }
            matcher.appendTail(result);

            current = result.toString();
            if (!replaced) break;
        }

        return current;
    }

    private record Effective(String groupId, String version, Map<String, String> properties,
                             Map<String, MavenDependency> managed, List<MavenDependency> dependencies) {
    }

    private record Node(MavenCoordinates coordinates, String type, @Nullable String classifier, Set<MavenExclusion> excludedChildren) {

        String conflictKey() {
            return coordinates.groupId() + ':' + coordinates.artifactId() + ':' + type + ':' + (classifier == null ? "" : classifier);
        }
    }

    private static final class Session {
        private final List<String> repositories;
        private final ConcurrentHashMap<MavenCoordinates, CompletableFuture<Optional<MavenPom>>> poms = new ConcurrentHashMap<>();

        private Session(Collection<String> repositories) {
            this.repositories = List.copyOf(repositories);
        }
    }
}
