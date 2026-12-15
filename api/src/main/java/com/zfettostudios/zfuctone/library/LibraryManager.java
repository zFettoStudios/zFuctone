package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.RepositoryResolutionMode;
import com.alessiodp.libby.classloader.IsolatedClassLoader;
import com.alessiodp.libby.relocation.Relocation;
import com.zfettostudios.zfuctone.annotation.Nullable;
import com.zfettostudios.zfuctone.model.lifecycle.Toggleable;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public interface LibraryManager extends Toggleable {

    @NonNull Path directoryPath();

    @NonNull Collection<String> repositories();

    @NonNull LibraryManager addRepository(@NonNull String repository);

    @NonNull LibraryManager addMavenLocal();
    @NonNull LibraryManager addMavenCentral();
    @NonNull LibraryManager addJitPack();

    @NonNull RepositoryResolutionMode repositoryResolutionMode();
    @NonNull LibraryManager repositoryResolutionMode(@NonNull RepositoryResolutionMode mode);

    @NonNull Collection<String> resolveLibrary(@NonNull Library library);

    @NonNull LibraryManager relocate(@NonNull Path path, @NonNull String relativeOutput,
                           @NonNull Collection<Relocation> relocations);

    @NonNull CompletableFuture<Path> downloadAsync(@NonNull Library library);

    @NonNull CompletableFuture<Void> loadAsync(@NonNull Library library);
    @NonNull CompletableFuture<Void> loadAsync(@NonNull Collection<Library> libraries);

    @NonNull IsolatedClassLoader isolatedClassLoader();

    @Nullable IsolatedClassLoader isolatedClassLoader(@NonNull String loaderId);

    @NonNull LibraryManager configureFromJSON(@NonNull InputStream json);

    @NonNull LibraryManager configureFromJSON();

    @NonNull LibraryManager configureFromJSON(@NonNull String resourceName);
}
