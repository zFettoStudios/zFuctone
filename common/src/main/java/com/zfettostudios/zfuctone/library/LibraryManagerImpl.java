package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.RepositoryResolutionMode;
import com.alessiodp.libby.classloader.IsolatedClassLoader;
import com.alessiodp.libby.relocation.Relocation;
import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.exception.LibraryLoadException;
import com.zfettostudios.zfuctone.library.relocation.JarRelocator;
import com.zfettostudios.zfuctone.logging.ZLogger;
import com.zfettostudios.zfuctone.logging.ZLoggerImpl;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;
import com.zfettostudios.zfuctone.resolver.ReflectionResolverImpl;
import com.zfettostudios.zfuctone.util.LazyInstance;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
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

public class LibraryManagerImpl implements LibraryManager {
    private static final String GLOBAL_LOADER_NAME = "global";

    private final Path saveDirectory;
    private final String cloudPlatformArtifact;
    private final String packetEventsPlatformArtifact;

    private final LazyInstance<ZLogger> logger = LazyInstance.builder(ZLogger.class).get(ZFuctone::logger).instance(new ZLoggerImpl()).build();
    private final LibraryDownloader downloader = new LibraryDownloader(logger);
    private final ReflectionResolver reflection = new ReflectionResolverImpl();
    private final InstrumentationProvider instrumentation;
    private final ClassPathAppender appender;

    private final Set<String> repositories = new CopyOnWriteArraySet<>();
    private final Map<Path, CompletableFuture<Path>> pendingDownloads = new ConcurrentHashMap<>();
    private final Map<Path, CompletableFuture<Path>> pendingRawDownloads = new ConcurrentHashMap<>();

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
        repositories.add(repository.endsWith("/") ? repository : repository + '/');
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
    public @NonNull Collection<String> resolveLibrary(@NonNull Library library) {
        Set<String> urls = new LinkedHashSet<>(library.getUrls());
        for (String repository : resolveRepositories(library)) {
            downloader.resolveFileUrl(repository, library.getGroupId(), library.getArtifactId(), library.getVersion(), library.getClassifier(), "jar")
                .ifPresent(urls::add);
        }

        return List.copyOf(urls);
    }

    @Override
    public @NonNull Path relocate(@NonNull Path input, @NonNull String relativeOutput, @NonNull Collection<Relocation> relocations) {
        Path target = safeResolve(relativeOutput);
        if (Files.exists(target)) return target;

        return relocateFile(input, target, relocations);
    }

    @Override
    public synchronized @NonNull LibraryManager enable() {
        if (enabled) return this;

        executor = Executors.newVirtualThreadPerTaskExecutor();
        enabled = true;

        try {
            addMavenCentral();
            addRepository(BuildConstant.CODEMC_REPOSITORY);
            addJitPack();
            addRepository(BuildConstant.OPENCOLLAB_REPOSITORY);
            addRepository(BuildConstant.SPIGOTMC_REPOSITORY);
            addRepository(BuildConstant.PAPERMC_REPOSITORY);

            long start = System.nanoTime();
            load(DefaultLibraries.create(cloudPlatformArtifact, packetEventsPlatformArtifact));
            logger.get().info("Loaded default libraries in {} ms", Duration.ofNanos(System.nanoTime() - start).toMillis());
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
        ExecutorService current = executor;
        executor = null;
        if (current != null) current.shutdownNow();

        pendingDownloads.clear();
        pendingRawDownloads.clear();
        downloader.clearCaches();

        classPathLock.lock();
        try {
            classPathEntries.clear();
            closeQuietly(globalGroup);
            globalGroup = null;
            isolatedGroups.values().forEach(this::closeQuietly);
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

        return submit(pendingDownloads, target, () -> materialize(library, target));
    }

    @Override
    public @NonNull Path download(@NonNull Library library) {
        return await(downloadAsync(library));
    }

    @Override
    public @NonNull CompletableFuture<Void> loadAsync(@NonNull Library library) {
        ExecutorService workers = executor;
        if (!enabled || workers == null) return notEnabled();

        return downloadAsync(library).thenCompose(file -> {
            CompletableFuture<Void> dependencies = library.resolveTransitiveDependencies()
                ? resolveTransitiveAsync(library, workers).thenCompose(transitive -> loadAsync(transitive))
                : CompletableFuture.completedFuture(null);

            return dependencies.thenRunAsync(() -> attach(library, file), workers);
        });
    }

    @Override
    public @NonNull CompletableFuture<Void> loadAsync(@NonNull Collection<Library> libraries) {
        List<CompletableFuture<Void>> futures = libraries.stream()
            .map(library -> loadAsync(library))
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
        ExecutorService workers = executor;
        if (!enabled || workers == null) return notEnabled();

        return CompletableFuture.runAsync(() -> unloadIsolated(library.getLoaderId()), workers);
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

    private ClassPathAppender createAppender(ClassLoader classLoader) {
        if (classLoader instanceof URLClassLoader urlClassLoader) {
            return new UrlClassPathAppender(urlClassLoader, instrumentation, reflection);
        }
        if (classLoader == ClassLoader.getSystemClassLoader()) {
            return new SystemClassPathAppender(instrumentation);
        }

        throw new LibraryLoadException("Unsupported class loader: " + classLoader.getClass().getName());
    }

    private Path materialize(Library library, Path target) {
        Path raw = rawPath(library);
        if (library.isSnapshot() || !Files.exists(raw)) {
            await(submit(pendingRawDownloads, raw, () -> downloadRaw(library, raw)));
        }

        if (!library.hasRelocations()) return raw;
        if (!library.isSnapshot() && Files.exists(target)) return target;

        return relocateFile(raw, target, library.getRelocations());
    }

    private Path downloadRaw(Library library, Path raw) {
        Path downloaded = downloader.download(library, resolveLibrary(library), raw);
        logger.get().info("Downloaded {}", library);
        return downloaded;
    }

    private Path relocateFile(Path input, Path target, Collection<Relocation> relocations) {
        Path temporary = LibraryDownloader.temporary(target);
        try {
            Files.createDirectories(target.getParent());
            JarRelocator.relocate(input, temporary, relocations);
            LibraryDownloader.moveAtomically(temporary, target);
            logger.get().info("Relocated {} to {}", input.getFileName(), target.getFileName());
            return target;
        } catch (IOException e) {
            throw new LibraryLoadException("Could not relocate " + input + " to " + target, e);
        } finally {
            deleteQuietly(temporary);
        }
    }

    private CompletableFuture<List<Library>> resolveTransitiveAsync(Library library, ExecutorService workers) {
        List<String> libraryRepositories = resolveRepositories(library);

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
            logger.get().info("Added {} to the class path", file.getFileName());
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
            logger.get().info("Added {} to the isolated class loader", file.getFileName());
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

            group.loader.close();
            logger.get().info("Unloaded isolated class loader {}", loaderId == null ? GLOBAL_LOADER_NAME : loaderId);
        } catch (IOException e) {
            throw new LibraryLoadException("Could not close the isolated class loader", e);
        } finally {
            classPathLock.unlock();
        }
    }

    private CompletableFuture<Path> submit(Map<Path, CompletableFuture<Path>> inFlight, Path key, Callable<Path> task) {
        ExecutorService workers = executor;
        if (workers == null) return CompletableFuture.failedFuture(new IllegalStateException("The library manager is not enabled"));

        CompletableFuture<Path> future = new CompletableFuture<>();
        CompletableFuture<Path> existing = inFlight.putIfAbsent(key, future);
        if (existing != null) return existing;

        try {
            workers.execute(() -> {
                try {
                    future.complete(task.call());
                } catch (Throwable throwable) {
                    future.completeExceptionally(throwable);
                } finally {
                    inFlight.remove(key, future);
                }
            });
        } catch (RejectedExecutionException e) {
            inFlight.remove(key, future);
            future.completeExceptionally(e);
        }

        return future;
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
        return safeResolve(library.getPath());
    }

    private Path targetPath(Library library) {
        if (!library.hasRelocations()) return rawPath(library);

        return safeResolve(library.getRelocatedPath());
    }

    private Path safeResolve(String relative) {
        Path base = saveDirectory.normalize();
        Path target = base.resolve(relative).normalize();
        if (!target.startsWith(base)) {
            throw new IllegalArgumentException("Path escapes the library directory: " + relative);
        }

        return target;
    }

    private void closeQuietly(@Nullable IsolatedGroup group) {
        if (group == null) return;

        group.files.clear();
        try {
            group.loader.close();
        } catch (IOException ignored) {
        }
    }

    private void deleteQuietly(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            logger.get().warn("Could not delete {}", file, e);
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
