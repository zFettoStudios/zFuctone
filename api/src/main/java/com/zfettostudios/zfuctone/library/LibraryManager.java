package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.RepositoryResolutionMode;
import com.alessiodp.libby.classloader.IsolatedClassLoader;
import com.alessiodp.libby.relocation.Relocation;
import com.zfettostudios.zfuctone.model.lifecycle.Toggleable;
import org.jspecify.annotations.NonNull;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface LibraryManager extends Toggleable<LibraryManager> {
    @NonNull Path saveDirectory();

    @NonNull Collection<String> repositories();

    @NonNull LibraryManager addRepository(@NonNull String repository);

    @NonNull LibraryManager addMavenLocal();

    @NonNull LibraryManager addMavenCentral();

    @NonNull LibraryManager addJitPack();

    @NonNull RepositoryResolutionMode repositoryResolutionMode();

    @NonNull LibraryManager repositoryResolutionMode(@NonNull RepositoryResolutionMode mode);

    @NonNull Collection<String> resolveLibrary(@NonNull Library library);

    @NonNull Path relocate(@NonNull Path input, @NonNull String relativeOutput,
                           @NonNull Collection<Relocation> relocations);

    @NonNull CompletableFuture<Path> downloadAsync(@NonNull Library library);

    @NonNull Path download(@NonNull Library library);

    @NonNull CompletableFuture<Void> loadAsync(@NonNull Library library);

    @NonNull CompletableFuture<Void> loadAsync(@NonNull Collection<Library> libraries);

    @NonNull LibraryManager load(@NonNull Library library);

    @NonNull LibraryManager load(@NonNull Collection<Library> libraries);

    @NonNull CompletableFuture<Void> unloadAsync(@NonNull Library library);

    @NonNull IsolatedClassLoader globalIsolatedClassLoader();

    @NonNull Optional<IsolatedClassLoader> isolatedClassLoader(@NonNull String loaderId);

    @NonNull LibraryManager configureFromJSON(@NonNull InputStream json);

    @NonNull LibraryManager configureFromJSON();

    @NonNull LibraryManager configureFromJSON(@NonNull String resourceName);
}
