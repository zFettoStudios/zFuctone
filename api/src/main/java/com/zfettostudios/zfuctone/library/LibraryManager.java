package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.RepositoryResolutionMode;
import com.alessiodp.libby.classloader.IsolatedClassLoader;
import com.alessiodp.libby.relocation.Relocation;
import com.zfettostudios.zfuctone.model.lifecycle.Toggleable;
import org.jspecify.annotations.NonNull;

import java.io.InputStream;
import java.lang.System.Logger.Level;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Downloads, relocates and loads runtime libraries.
 * <p>
 * All methods are thread-safe. Asynchronous methods run on the manager's worker threads, so libraries and their
 * transitive dependencies are downloaded and loaded in parallel. Blocking methods wait for the same work to finish.
 */
public interface LibraryManager extends Toggleable<LibraryManager> {

    @NonNull Path saveDirectory();

    @NonNull Collection<String> repositories();

    @NonNull LibraryManager addRepository(@NonNull String repository);

    @NonNull LibraryManager addMavenLocal();

    @NonNull LibraryManager addMavenCentral();

    @NonNull LibraryManager addJitPack();

    @NonNull RepositoryResolutionMode repositoryResolutionMode();

    @NonNull LibraryManager repositoryResolutionMode(@NonNull RepositoryResolutionMode mode);

    @NonNull Level logLevel();

    @NonNull LibraryManager logLevel(@NonNull Level level);

    /**
     * Returns every URL a library can be downloaded from: direct URLs first, then one per repository.
     */
    @NonNull Collection<String> resolveLibrary(@NonNull Library library);

    /**
     * Applies relocations to {@code input} and stores the result at {@code relativeOutput} inside {@link #saveDirectory()}.
     * An existing output file is returned without relocating again.
     */
    @NonNull Path relocate(@NonNull Path input, @NonNull String relativeOutput, @NonNull Collection<Relocation> relocations);

    /**
     * Downloads the library if needed and returns the path of the file to load (relocated when relocations are set).
     */
    @NonNull CompletableFuture<Path> downloadAsync(@NonNull Library library);

    @NonNull Path download(@NonNull Library library);

    /**
     * Downloads the library, resolves its transitive dependencies when requested and adds the file to the class path.
     */
    @NonNull CompletableFuture<Void> loadAsync(@NonNull Library library);

    @NonNull CompletableFuture<Void> loadAsync(@NonNull Collection<Library> libraries);

    void load(@NonNull Library library);

    void load(@NonNull Collection<Library> libraries);

    /**
     * Closes the isolated class loader the library was loaded into. Every library sharing that loader is unloaded too.
     *
     * @throws UnsupportedOperationException through the returned future when the library is not loaded isolated
     */
    @NonNull CompletableFuture<Void> unloadAsync(@NonNull Library library);

    @NonNull IsolatedClassLoader globalIsolatedClassLoader();

    @NonNull Optional<IsolatedClassLoader> isolatedClassLoader(@NonNull String loaderId);

    /**
     * Reads a libby-compatible JSON configuration and loads every library it describes.
     */
    void configureFromJSON(@NonNull InputStream json);

    /**
     * Same as {@link #configureFromJSON(String)} with {@code libby.json}.
     */
    void configureFromJSON();

    void configureFromJSON(@NonNull String resourceName);
}
