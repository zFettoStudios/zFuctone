package com.zfettostudios.zfuctone.library;

import lombok.Getter;
import lombok.experimental.Accessors;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.classloader.ClassLoaderHelper;
import com.alessiodp.libby.classloader.IsolatedClassLoader;
import com.alessiodp.libby.classloader.SystemClassLoaderHelper;
import com.alessiodp.libby.classloader.URLClassLoaderHelper;
import com.alessiodp.libby.logging.adapters.JDKLogAdapter;
import com.alessiodp.libby.relocation.Relocation;
import com.zfettostudios.zfuctone.exception.LibraryLoadException;
import com.zfettostudios.zfuctone.logging.ZLogger;
import com.zfettostudios.zfuctone.logging.ZLoggerImpl;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.util.LazyInstance;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.logging.Logger;

@Getter
@Accessors(fluent = true)
public class LibraryManagerImpl implements LibraryManager {
    private static boolean notInitLogger = true;

    protected final static Set<String> adventureArtifacts = new CopyOnWriteArraySet<>();
    protected final static Set<String> packetEventsArtifacts = new CopyOnWriteArraySet<>();
    protected final static Set<String> cloudArtifacts = new CopyOnWriteArraySet<>();

    static {
        adventureArtifacts.add("adventure-api");
        adventureArtifacts.add("adventure-nbt");
        adventureArtifacts.add("adventure-key");
        adventureArtifacts.add("adventure-text-minimessage");
        adventureArtifacts.add("adventure-text-serializer-ansi");
        adventureArtifacts.add("adventure-text-serializer-plain");
        adventureArtifacts.add("adventure-text-serializer-legacy");
        adventureArtifacts.add("adventure-text-serializer-gson");
        adventureArtifacts.add("adventure-text-logger-slf4j");

        packetEventsArtifacts.add("packeteventsmodern-api");
        packetEventsArtifacts.add("packeteventsmodern-netty-common");

        cloudArtifacts.add("cloud-brigadier");
    }

    protected final LazyInstance<ZLogger> logger = LazyInstance.build(zfuctone -> {
        if (notInitLogger) {
            notInitLogger = false;
            return new ZLoggerImpl();
        }

        return zfuctone.logger();
    });
    protected final Path saveDirectory;
    protected final Set<String> repositories = new CopyOnWriteArraySet<>();
    protected final IsolatedClassLoader isolatedClassLoader = new IsolatedClassLoader();
    protected final ClassLoaderHelper classLoaderHelper;
    protected final com.alessiodp.libby.LibraryManager libbyLibraryManager;

    public LibraryManagerImpl(Path dataDirectory) {
        this.saveDirectory = dataDirectory.resolve("libraries");
        libbyLibraryManager = new com.alessiodp.libby.LibraryManager(new JDKLogAdapter(Logger.getGlobal()), dataDirectory, "libraries") {
            @Override
            protected void addToClasspath(@NotNull Path file) {
                classLoaderHelper().addToClasspath(file);
            }
        };

        ClassLoader classLoader = getClass().getClassLoader();
        if (classLoader instanceof URLClassLoader urlClassLoader)
            classLoaderHelper = new URLClassLoaderHelper(urlClassLoader, libbyLibraryManager);
        else if (classLoader == ClassLoader.getSystemClassLoader())
            classLoaderHelper = new SystemClassLoaderHelper(classLoader, libbyLibraryManager);
        else throw new LibraryLoadException("Unsupported class loader: " + classLoader.getClass().getName());
    }

    @Override
    public @NonNull CompletableFuture<Void> loadAsync(@NonNull Library library) {
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public @NonNull CompletableFuture<Void> unloadAsync(@NonNull Library library) {
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public @NonNull CompletableFuture<Path> downloadAsync(@NonNull Library library) {
        return CompletableFuture.completedFuture(saveDirectory);
    }

    @Override
    public @NonNull LibraryManager addRepository(@NonNull String repository) {
        repositories.add(repository);
        libbyLibraryManager.addRepository(repository);
        return this;
    }

    @Override
    public @NonNull LibraryManager enable() {
        resolveRepositories();
        loadLibraries();
        return this;
    }

    @Override
    public @NonNull LibraryManager disable() {
        return this;
    }

    private void loadLibraries() {
        loadJackson();
        loadAdventure();
        loadCloud();
        loadPacketEvents();
        loadPlatformLibraries();

        libbyLibraryManager.loadLibrary(Library.builder()
            .groupId("com{}github{}zfettostudios")
            .artifactId("zjtime")
            .version(BuildConstant.ZJTIME_VERSION)
            .repository(BuildConstant.JITPACK_REPOSITORY)
            .relocate(Relocation.builder()
                .pattern("com{}zfettostudios{}zjtime")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".zjtime")
                .build()
            )
            .build()
        );
    }

    private void loadJackson() {
        libbyLibraryManager.loadLibrary(Library.builder()
            .groupId("tools{}jackson{}dataformat")
            .artifactId("jackson-dataformat-yaml")
            .version(BuildConstant.JACKSON_VERSION)
            .repository(BuildConstant.MAVEN_REPOSITORY)
            .resolveTransitiveDependencies(true)
            .relocate(Relocation.builder()
                .pattern("com{}fasterxml{}jackson")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".jackson")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("tools{}jackson")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".jackson")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("org{}snakeyaml{}engine")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".snakeyaml")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("com{}google{}common")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".google.common")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("com{}google{}gson")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".gson")
                .build()
            )
            .build()
        );

        libbyLibraryManager.loadLibrary(Library.builder()
            .groupId("org{}snakeyaml")
            .artifactId("snakeyaml-engine")
            .version(BuildConstant.SNAKEYAML_VERSION)
            .repository(BuildConstant.MAVEN_REPOSITORY)
            .resolveTransitiveDependencies(true)
            .relocate(Relocation.builder()
                .pattern("org{}snakeyaml{}engine")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".snakeyaml")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("com{}google{}common")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".google.common")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("com{}google{}gson")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".gson")
                .build()
            )
            .build()
        );
    }
    private void loadAdventure() {
        adventureArtifacts.forEach(artifact -> libbyLibraryManager.loadLibrary(Library.builder()
            .groupId("net{}kyori")
            .artifactId(artifact)
            .version(BuildConstant.ADVENTURE_VERSION)
            .repository(BuildConstant.MAVEN_REPOSITORY)
            .resolveTransitiveDependencies(true)
            .relocate(Relocation.builder()
                .pattern("com{}google{}gson")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".gson")
                .build()
            )
            .build()
        ));
    }
    private void loadCloud() {
        libbyLibraryManager.loadLibrary(Library.builder()
            .groupId("org{}incendo")
            .artifactId("cloud-core")
            .version(BuildConstant.CLOUD_CORE_VERSION)
            .repository(BuildConstant.MAVEN_REPOSITORY)
            .resolveTransitiveDependencies(true)
            .relocate(Relocation.builder()
                .pattern("org{}incendo{}cloud")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".cloud")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("io{}leangen{}geantyref")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".geantyref")
                .build()
            )
            .build());

        cloudArtifacts.forEach(artifact -> libbyLibraryManager.loadLibrary(Library.builder()
            .groupId("org{}incendo")
            .artifactId(artifact)
            .version(BuildConstant.CLOUD_MINECRAFT_VERSION)
            .repository(BuildConstant.MAVEN_REPOSITORY)
            .resolveTransitiveDependencies(true)
            .relocate(Relocation.builder()
                .pattern("org{}incendo{}cloud")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".cloud")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("io{}leangen{}geantyref")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".geantyref")
                .build()
            )
            .build()
        ));
    }
    private void loadPacketEvents() {
        packetEventsArtifacts.forEach(artifact -> libbyLibraryManager.loadLibrary(Library.builder()
            .groupId("net{}flectone")
            .artifactId(artifact)
            .version(BuildConstant.PACKETEVENTSMODERN_VERSION)
            .repository(BuildConstant.MAVEN_REPOSITORY)
            .fallbackRepository(BuildConstant.CODEMC_REPOSITORY)
            .relocate(Relocation.builder()
                .pattern("com{}github{}retrooper{}packetevents")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".packetevents")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("io{}github{}retrooper{}packetevents")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".packetevents.impl")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("com{}google{}gson")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".gson")
                .build()
            )
            .relocate(Relocation.builder()
                .pattern("org{}slf4j")
                .relocatedPattern(BuildConstant.PROJECT_PATH_LIBRARIES + ".slf4j")
                .build()
            )
            .build()
        ));
    }

    protected void loadPlatformLibraries() {
    }

    private void resolveRepositories() {
        addRepository(BuildConstant.MAVEN_REPOSITORY);
        addRepository(BuildConstant.CODEMC_REPOSITORY);
        addRepository(BuildConstant.JITPACK_REPOSITORY);
        addRepository(BuildConstant.OPENCOLLAB_REPOSITORY);
        addRepository(BuildConstant.SPIGOTMC_REPOSITORY);
        addRepository(BuildConstant.PAPERMC_REPOSITORY);
    }
}