package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.RepositoryResolutionMode;
import com.alessiodp.libby.classloader.IsolatedClassLoader;
import com.alessiodp.libby.relocation.Relocation;
import com.zfettostudios.zfuctone.exception.LibraryLoadException;
import com.zfettostudios.zfuctone.library.relocation.JarRelocator;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;
import com.zfettostudios.zfuctone.resolver.ReflectionResolverImpl;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.System.Logger.Level;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.locks.ReentrantLock;

import static java.lang.System.Logger.Level.DEBUG;
import static java.lang.System.Logger.Level.INFO;
import static java.lang.System.Logger.Level.WARNING;

public class LibraryManagerImpl implements LibraryManager {
    protected static final String LIBRARIES = BuildConstant.PROJECT_PATH_LIBRARIES;
    private static final String GLOBAL_LOADER_NAME = "global";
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

    private final Path saveDirectory;
    private final String cloudPlatformArtifact;
    private final String packetEventsPlatformArtifact;

    private final LibraryLogger logger = new LibraryLogger();
    private final LibraryDownloader downloader = new LibraryDownloader(logger);
    private final ReflectionResolver reflection = new ReflectionResolverImpl();
    private final InstrumentationProvider instrumentation;
    private final ClassPathAppender appender;

    private final Set<String> repositories = new CopyOnWriteArraySet<>();
    private final Map<Path, CompletableFuture<Path>> pendingDownloads = new ConcurrentHashMap<>();
    private final Map<Path, CompletableFuture<Path>> pendingRawDownloads = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<Void>> pendingLoads = new ConcurrentHashMap<>();

    private final ReentrantLock classPathLock = new ReentrantLock();
    private final Set<Path> classPathEntries = new LinkedHashSet<>();
    private final Map<String, IsolatedGroup> isolatedGroups = new ConcurrentHashMap<>();
    private IsolatedGroup globalGroup;

    private volatile RepositoryResolutionMode resolutionMode = RepositoryResolutionMode.DEFAULT;
    private volatile ExecutorService executor;
    private volatile boolean enabled;

    public LibraryManagerImpl(@NonNull Path dataDirectory, @NonNull String cloudPlatformArtifact, @NonNull String packetEventsPlatformArtifact) {
        this.saveDirectory = dataDirectory.toAbsolutePath().resolve("libraries");
        this.cloudPlatformArtifact = cloudPlatformArtifact;
        this.packetEventsPlatformArtifact = packetEventsPlatformArtifact;
        this.instrumentation = new InstrumentationProvider(saveDirectory, downloader, reflection);
        this.appender = createAppender(getClass().getClassLoader());
    }

    @Override
    public @NonNull Path saveDirectory() {
        return saveDirectory;
    }

    @Override
    public @NonNull Collection<String> repositories() {
        return List.copyOf(repositories);
    }

    @Override
    public @NonNull LibraryManager addRepository(@NonNull String repository) {
        if (!repository.isBlank()) {
            repositories.add(repository.endsWith("/") ? repository : repository + '/');
        }
        return this;
    }

    @Override
    public @NonNull LibraryManager addMavenLocal() {
        return addRepository(Path.of(System.getProperty("user.home"), ".m2", "repository").toUri().toString());
    }

    @Override
    public @NonNull LibraryManager addMavenCentral() {
        return addRepository(BuildConstant.MAVEN_REPOSITORY);
    }

    @Override
    public @NonNull LibraryManager addJitPack() {
        return addRepository(BuildConstant.JITPACK_REPOSITORY);
    }

    @Override
    public @NonNull RepositoryResolutionMode repositoryResolutionMode() {
        return resolutionMode;
    }

    @Override
    public @NonNull LibraryManager repositoryResolutionMode(@NonNull RepositoryResolutionMode mode) {
        this.resolutionMode = mode;
        return this;
    }

    @Override
    public @NonNull Level logLevel() {
        return logger.level();
    }

    @Override
    public @NonNull LibraryManager logLevel(@NonNull Level level) {
        logger.level(level);
        return this;
    }

    @Override
    public @NonNull Collection<String> resolveLibrary(@NonNull Library library) {
        Set<String> urls = new LinkedHashSet<>(library.getUrls());
        for (String repository : resolveRepositories(library)) {
            downloader.resolveFileUrl(repository, library.getGroupId(), library.getArtifactId(),
                    library.getVersion(), library.getClassifier(), "jar")
                .ifPresent(urls::add);
        }

        return List.copyOf(urls);
    }

    @Override
    public @NonNull Path relocate(@NonNull Path input, @NonNull String relativeOutput, @NonNull Collection<Relocation> relocations) {
        Path target = saveDirectory.resolve(relativeOutput).normalize();
        if (Files.exists(target)) return target;

        return relocateFile(input, target, relocations);
    }

    @Override
    public synchronized @NonNull LibraryManager enable() {
        if (enabled) return this;

        executor = Executors.newVirtualThreadPerTaskExecutor();
        enabled = true;

        try {
            try {
                Files.createDirectories(saveDirectory);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            registerDefaultRepositories();

            long start = System.nanoTime();
            List<Library> libraries = new ArrayList<>();
            libraries.addAll(defaultLibraries());
            libraries.addAll(platformLibraries());

            load(libraries);
            logger.log(INFO, "Loaded default libraries in " + Duration.ofNanos(System.nanoTime() - start).toMillis() + " ms");
        } catch (RuntimeException e) {
            disable();
            throw e;
        }

        return this;
    }

    @Override
    public synchronized @NonNull LibraryManager disable() {
        if (!enabled) return this;

        enabled = false;
        ExecutorService currentExecutor = this.executor;
        this.executor = null;
        if (currentExecutor != null) {
            currentExecutor.shutdownNow();
        }

        pendingDownloads.clear();
        pendingRawDownloads.clear();
        pendingLoads.clear();
        downloader.clearCaches();

        classPathLock.lock();
        try {
            classPathEntries.clear();
            closeIsolatedGroup(GLOBAL_LOADER_NAME, globalGroup);
            globalGroup = null;

            for (Map.Entry<String, IsolatedGroup> entry : isolatedGroups.entrySet()) {
                closeIsolatedGroup(entry.getKey(), entry.getValue());
            }
            isolatedGroups.clear();
        } finally {
            classPathLock.unlock();
        }

        return this;
    }

    @Override
    public @NonNull CompletableFuture<Path> downloadAsync(@NonNull Library library) {
        if (!enabled) return notEnabled();

        Path target = targetPath(library);
        if (!library.isSnapshot() && Files.exists(target)) return CompletableFuture.completedFuture(target);

        return submit(pendingDownloads, target, () -> materializeAsync(library, target));
    }

    @Override
    public @NonNull Path download(@NonNull Library library) {
        return await(downloadAsync(library));
    }

    @Override
    public @NonNull CompletableFuture<Void> loadAsync(@NonNull Library library) {
        if (!enabled) return notEnabled();

        String loadKey = loadKey(library);
        CompletableFuture<Void> existing = pendingLoads.get(loadKey);
        if (existing != null) return existing;

        CompletableFuture<Void> created = new CompletableFuture<>();
        CompletableFuture<Void> raced = pendingLoads.putIfAbsent(loadKey, created);
        if (raced != null) return raced;

        downloadAsync(library)
            .thenCompose(file -> {
                CompletableFuture<Void> dependencies = library.resolveTransitiveDependencies()
                    ? resolveTransitiveAsync(library).thenCompose(this::loadAsync)
                    : CompletableFuture.completedFuture(null);

                return dependencies.thenRunAsync(() -> attach(library, file), executor);
            })
            .whenComplete((unused, throwable) -> {
                pendingLoads.remove(loadKey, created);
                if (throwable != null) {
                    created.completeExceptionally(throwable);
                } else {
                    created.complete(null);
                }
            });

        return created;
    }

    @Override
    public @NonNull CompletableFuture<Void> loadAsync(@NonNull Collection<Library> libraries) {
        if (libraries.isEmpty()) return CompletableFuture.completedFuture(null);

        List<CompletableFuture<Void>> futures = libraries.stream()
            .map(this::loadAsync)
            .toList();

        return CompletableFuture.allOf(futures.toArray(CompletableFuture<?>[]::new));
    }

    @Override
    public void load(@NonNull Library library) {
        await(loadAsync(library));
    }

    @Override
    public void load(@NonNull Collection<Library> libraries) {
        await(loadAsync(libraries));
    }

    @Override
    public @NonNull CompletableFuture<Void> unloadAsync(@NonNull Library library) {
        if (!library.isIsolatedLoad()) {
            return CompletableFuture.failedFuture(new UnsupportedOperationException("Only isolated libraries can be unloaded: " + library));
        }
        if (!enabled) return notEnabled();

        return CompletableFuture.runAsync(() -> unloadIsolated(library.getLoaderId()), executor);
    }

    @Override
    public @NonNull IsolatedClassLoader globalIsolatedClassLoader() {
        classPathLock.lock();
        try {
            return isolatedGroup(null).loader;
        } finally {
            classPathLock.unlock();
        }
    }

    @Override
    public @NonNull Optional<IsolatedClassLoader> isolatedClassLoader(@NonNull String loaderId) {
        return Optional.ofNullable(isolatedGroups.get(loaderId)).map(group -> group.loader);
    }

    @Override
    public void configureFromJSON(@NonNull InputStream json) {
        LibraryConfiguration configuration = LibraryConfigurationReader.read(json);
        configuration.repositories().forEach(this::addRepository);
        load(configuration.libraries());
    }

    @Override
    public void configureFromJSON() {
        configureFromJSON("libby.json");
    }

    @Override
    public void configureFromJSON(@NonNull String resourceName) {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (stream == null) throw new IllegalArgumentException("Resource " + resourceName + " was not found");

            configureFromJSON(stream);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    protected void registerDefaultRepositories() {
        addMavenCentral();
        addRepository(BuildConstant.CODEMC_REPOSITORY);
        addJitPack();
        addRepository(BuildConstant.OPENCOLLAB_REPOSITORY);
        addRepository(BuildConstant.SPIGOTMC_REPOSITORY);
        addRepository(BuildConstant.PAPERMC_REPOSITORY);
    }

    protected @NonNull List<Library> platformLibraries() {
        return List.of();
    }

    protected @NonNull List<Library> defaultLibraries() {
        List<Library> libraries = new ArrayList<>();

        libraries.add(Library.builder()
            .groupId("com{}github{}zfettostudios")
            .artifactId("zjtime")
            .version(BuildConstant.ZJTIME_VERSION)
            .repository(BuildConstant.JITPACK_REPOSITORY)
            .relocate("com{}zfettostudios{}zjtime", LIBRARIES + ".zjtime")
            .build());

        libraries.add(Library.builder()
            .groupId("tools{}jackson{}dataformat")
            .artifactId("jackson-dataformat-yaml")
            .version(BuildConstant.JACKSON_VERSION)
            .repository(BuildConstant.MAVEN_REPOSITORY)
            .resolveTransitiveDependencies(true)
            .relocate("com{}fasterxml{}jackson", LIBRARIES + ".jackson")
            .relocate("tools{}jackson", LIBRARIES + ".jackson")
            .relocate("org{}snakeyaml{}engine", LIBRARIES + ".snakeyaml")
            .relocate("com{}google{}common", LIBRARIES + ".google.common")
            .build());

        libraries.add(Library.builder()
            .groupId("org{}snakeyaml")
            .artifactId("snakeyaml-engine")
            .version(BuildConstant.SNAKEYAML_VERSION)
            .repository(BuildConstant.MAVEN_REPOSITORY)
            .resolveTransitiveDependencies(true)
            .relocate("org{}snakeyaml{}engine", LIBRARIES + ".snakeyaml")
            .relocate("com{}google{}common", LIBRARIES + ".google.common")
            .build());

        for (String artifact : ADVENTURE_ARTIFACTS) {
            libraries.add(Library.builder()
                .groupId("net{}kyori")
                .artifactId(artifact)
                .version(BuildConstant.ADVENTURE_VERSION)
                .repository(BuildConstant.MAVEN_REPOSITORY)
                .build());
        }

        libraries.add(Library.builder()
            .groupId("org{}incendo")
            .artifactId("cloud-core")
            .version(BuildConstant.CLOUD_CORE_VERSION)
            .repository(BuildConstant.MAVEN_REPOSITORY)
            .resolveTransitiveDependencies(true)
            .relocate("org{}incendo{}cloud", LIBRARIES + ".cloud")
            .relocate("io{}leangen{}geantyref", LIBRARIES + ".geantyref")
            .build());

        for (String artifact : List.of("cloud-brigadier", cloudPlatformArtifact)) {
            libraries.add(Library.builder()
                .groupId("org{}incendo")
                .artifactId(artifact)
                .version(BuildConstant.CLOUD_MINECRAFT_VERSION)
                .repository(BuildConstant.MAVEN_REPOSITORY)
                .resolveTransitiveDependencies(true)
                .relocate("org{}incendo{}cloud", LIBRARIES + ".cloud")
                .relocate("io{}leangen{}geantyref", LIBRARIES + ".geantyref")
                .build());
        }

        for (String artifact : List.of("packeteventsmodern-api", "packeteventsmodern-netty-common", packetEventsPlatformArtifact)) {
            libraries.add(Library.builder()
                .groupId("net{}flectone")
                .artifactId(artifact)
                .version(BuildConstant.PACKETEVENTSMODERN_VERSION)
                .repository(BuildConstant.MAVEN_REPOSITORY)
                .fallbackRepository(BuildConstant.CODEMC_REPOSITORY)
                .relocate("com{}github{}retrooper{}packetevents", LIBRARIES + ".packetevents")
                .relocate("io{}github{}retrooper{}packetevents", LIBRARIES + ".packetevents.impl")
                .relocate("org{}slf4j", LIBRARIES + ".slf4j")
                .build());
        }

        return libraries;
    }

    private ClassPathAppender createAppender(ClassLoader classLoader) {
        if (classLoader instanceof URLClassLoader urlClassLoader) {
            return new UrlClassPathAppender(urlClassLoader, instrumentation, reflection);
        }
        if (classLoader == ClassLoader.getSystemClassLoader()) {
            return new SystemClassPathAppender(instrumentation);
        }

        throw new LibraryLoadException("Unsupported class loader: " + classLoader.getClass().getName());
    }

    private CompletableFuture<Path> materializeAsync(Library library, Path target) {
        Path raw = rawPath(library);
        CompletableFuture<Path> rawFuture = (!library.isSnapshot() && Files.exists(raw))
            ? CompletableFuture.completedFuture(raw)
            : submit(pendingRawDownloads, raw, () -> CompletableFuture.supplyAsync(() -> downloadRaw(library, raw), executor));

        return rawFuture.thenApplyAsync(downloadedRaw -> {
            if (!library.hasRelocations()) return downloadedRaw;
            if (!library.isSnapshot() && Files.exists(target)) return target;

            return relocateFile(downloadedRaw, target, library.getRelocations());
        }, executor);
    }

    private Path downloadRaw(Library library, Path raw) {
        Path downloaded = downloader.download(library, resolveLibrary(library), raw);
        logger.log(INFO, "Downloaded " + library);
        return downloaded;
    }

    private Path relocateFile(Path input, Path target, Collection<Relocation> relocations) {
        Path temporary = LibraryDownloader.temporary(target);
        try {
            Files.createDirectories(target.getParent());
            JarRelocator.relocate(input, temporary, relocations);
            LibraryDownloader.moveAtomically(temporary, target);
            logger.log(INFO, "Relocated " + input.getFileName() + " to " + target.getFileName());
            return target;
        } catch (IOException e) {
            throw new LibraryLoadException("Could not relocate " + input + " to " + target, e);
        } finally {
            deleteQuietly(temporary);
        }
    }

    private CompletableFuture<List<Library>> resolveTransitiveAsync(Library library) {
        List<String> libraryRepositories = resolveRepositories(library);
        ExecutorService workers = executor;
        if (workers == null) return notEnabled();

        return CompletableFuture.supplyAsync(() -> new LibraryDependencyResolver(saveDirectory, downloader, logger, workers)
            .resolve(library, libraryRepositories), workers);
    }

    private void attach(Library library, Path file) {
        classPathLock.lock();
        try {
            if (library.isIsolatedLoad()) {
                attachIsolated(library, file);
            } else {
                attachToClassPath(file);
            }
        } finally {
            classPathLock.unlock();
        }
    }

    private void attachToClassPath(Path file) {
        if (!classPathEntries.add(file)) return;

        try {
            appender.append(file);
            logger.log(DEBUG, "Added " + file.getFileName() + " to the class path");
        } catch (RuntimeException e) {
            classPathEntries.remove(file);
            throw e;
        }
    }

    private void attachIsolated(Library library, Path file) {
        IsolatedGroup group = isolatedGroup(library.getLoaderId());
        if (!group.files.add(file)) return;

        try {
            group.loader.addPath(file);
            logger.log(DEBUG, "Added " + file.getFileName() + " to the isolated class loader");
        } catch (RuntimeException e) {
            group.files.remove(file);
            throw e;
        }
    }

    private IsolatedGroup isolatedGroup(@Nullable String loaderId) {
        if (loaderId == null) {
            if (globalGroup == null) globalGroup = new IsolatedGroup(new IsolatedClassLoader());
            return globalGroup;
        }

        return isolatedGroups.computeIfAbsent(loaderId, id -> new IsolatedGroup(new IsolatedClassLoader()));
    }

    private void unloadIsolated(@Nullable String loaderId) {
        classPathLock.lock();
        try {
            IsolatedGroup group;
            if (loaderId == null) {
                group = globalGroup;
                globalGroup = null;
            } else {
                group = isolatedGroups.remove(loaderId);
            }
            if (group == null) return;

            closeIsolatedGroup(loaderId == null ? GLOBAL_LOADER_NAME : loaderId, group);
        } finally {
            classPathLock.unlock();
        }
    }

    private void closeIsolatedGroup(String name, @Nullable IsolatedGroup group) {
        if (group == null) return;

        group.files.clear();
        try {
            group.loader.close();
            logger.log(INFO, "Unloaded isolated class loader " + name);
        } catch (IOException e) {
            logger.log(WARNING, "Could not close isolated class loader " + name, e);
        }
    }

    private <T> CompletableFuture<T> submit(Map<Path, CompletableFuture<T>> inFlight,
                                            Path key,
                                            Callable<CompletableFuture<T>> taskFactory) {
        ExecutorService workers = this.executor;
        if (!enabled || workers == null) return notEnabled();

        CompletableFuture<T> future = new CompletableFuture<>();
        CompletableFuture<T> existing = inFlight.putIfAbsent(key, future);
        if (existing != null) return existing;

        try {
            workers.execute(() -> {
                try {
                    taskFactory.call().whenComplete((value, throwable) -> {
                        inFlight.remove(key, future);
                        if (throwable != null) {
                            future.completeExceptionally(throwable);
                        } else {
                            future.complete(value);
                        }
                    });
                } catch (Throwable throwable) {
                    inFlight.remove(key, future);
                    future.completeExceptionally(throwable);
                }
            });
        } catch (RejectedExecutionException e) {
            inFlight.remove(key, future);
            future.completeExceptionally(e);
        }

        return future;
    }

    private String loadKey(Library library) {
        String scope = library.isIsolatedLoad()
            ? (library.getLoaderId() == null ? "isolated:global" : "isolated:" + library.getLoaderId())
            : "classpath";
        return scope + '|' + targetPath(library);
    }

    private List<String> resolveRepositories(Library library) {
        Set<String> ordered = new LinkedHashSet<>();
        switch (resolutionMode) {
            case GLOBAL_FIRST -> {
                ordered.addAll(repositories());
                ordered.addAll(library.getRepositories());
                ordered.addAll(library.getFallbackRepositories());
            }
            case LIBRARY_FIRST -> {
                ordered.addAll(library.getRepositories());
                ordered.addAll(library.getFallbackRepositories());
                ordered.addAll(repositories());
            }
            case DEFAULT -> {
                ordered.addAll(library.getRepositories());
                ordered.addAll(repositories());
                ordered.addAll(library.getFallbackRepositories());
            }
        }

        return List.copyOf(ordered);
    }

    private Path rawPath(Library library) {
        return saveDirectory.resolve(library.getPath()).normalize();
    }

    private Path targetPath(Library library) {
        if (!library.hasRelocations()) return rawPath(library);

        return saveDirectory.resolve(library.getRelocatedPath()).normalize();
    }

    private void deleteQuietly(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            logger.log(DEBUG, "Could not delete " + file, e);
        }
    }

    private static <T> CompletableFuture<T> notEnabled() {
        return CompletableFuture.failedFuture(new IllegalStateException("The library manager is not enabled"));
    }

    private static <T> T await(CompletableFuture<T> future) {
        try {
            return future.join();
        } catch (CompletionException e) {
            if (e.getCause() instanceof LibraryLoadException libraryLoadException) throw libraryLoadException;

            throw new LibraryLoadException("Library operation failed", e.getCause() != null ? e.getCause() : e);
        } catch (CancellationException e) {
            throw new LibraryLoadException("Library operation was cancelled", e);
        }
    }

    private static final class IsolatedGroup {
        private final IsolatedClassLoader loader;
        private final Set<Path> files = new LinkedHashSet<>();

        private IsolatedGroup(IsolatedClassLoader loader) {
            this.loader = loader;
        }
    }
}