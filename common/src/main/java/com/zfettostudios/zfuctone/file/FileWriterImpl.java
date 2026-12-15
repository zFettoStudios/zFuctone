package com.zfettostudios.zfuctone.file;

import com.zfettostudios.zfuctone.exception.FileWriteException;
import com.zfettostudios.zfuctone.model.file.FilePack;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import com.zfettostudios.zfuctone.annotation.NonNull;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@RequiredArgsConstructor
public class FileWriterImpl implements FileWriter {

    private final FileFacadeImpl fileFacade;

    private <T> T save(T file, Path path) {
        try {
            Path parentPath = path.getParent();
            if (parentPath != null) {
                Files.createDirectories(parentPath);
            }

            fileFacade.yamlMapper().writeValue(path.toFile(), file);
            return file;
        } catch (IOException e) {
            throw new FileWriteException(path, e);
        }
    }

    @Override
    public <T> @NonNull CompletableFuture<T> saveAsync(@NonNull T file, @NonNull Path pathToFile) {
        return CompletableFuture.supplyAsync(() -> save(requireNonNull(file, "file"),
            requireNonNull(pathToFile, "pathToFile")), fileFacade.executor());
    }

    @Override
    public <T> @NonNull CompletableFuture<T> saveAsync(@NonNull T file) {
        requireNonNull(file, "file");

        return saveAsync(file, fileFacade.getFilePath(file));
    }

    @Override
    public @NonNull CompletableFuture<FilePack> saveAsync(@NonNull FilePack files) {
        requireNonNull(files, "files");

        return CompletableFuture.allOf(
            saveAsync(files.config()),
            saveAsync(files.integration()),
            saveAsync(files.message()),
            saveAsync(files.permission()),
            saveAsync(files.placeholder()),
            saveMapAsync(files.localizations(), fileFacade.localizationsPath()),
            saveMapAsync(files.commands(), fileFacade.commandsPath())
        ).thenApply(_ -> files);
    }

    private <V> CompletableFuture<Void> saveMapAsync(Map<String, V> entries, Path directory) {
        if (entries == null || entries.isEmpty()) return CompletableFuture.completedFuture(null);

        CompletableFuture<?>[] futures = entries.entrySet().stream()
            .map(entry -> {
                Path filePath = directory.resolve(entry.getKey().toLowerCase(Locale.ROOT) + ".yml");
                if (!Files.exists(filePath)) return CompletableFuture.completedFuture(null);

                return saveAsync(entry.getValue(), filePath);
            })
            .toArray(CompletableFuture[]::new);

        return CompletableFuture.allOf(futures);
    }
}