package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.classloader.ClassLoaderHelper;
import com.alessiodp.libby.classloader.IsolatedClassLoader;
import com.zfettostudios.zfuctone.model.lifecycle.Toggleable;
import org.jspecify.annotations.NonNull;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public interface LibraryManager extends Toggleable<LibraryManager> {
    @NonNull CompletableFuture<Void> loadAsync(@NonNull Library library);
    @NonNull CompletableFuture<Void> unloadAsync(@NonNull Library library);

    @NonNull CompletableFuture<Path> downloadAsync(@NonNull Library library);

    @NonNull Path saveDirectory();

    @NonNull LibraryManager addRepository(@NonNull String repository);

    @NonNull IsolatedClassLoader isolatedClassLoader();
    @NonNull ClassLoaderHelper classLoaderHelper();
}