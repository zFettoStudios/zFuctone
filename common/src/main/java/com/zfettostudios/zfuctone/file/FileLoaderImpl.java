package com.zfettostudios.zfuctone.file;

import com.zfettostudios.zfuctone.exception.FileLoadException;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.model.file.FilePack;
import com.zfettostudios.zfuctone.model.value.command.Command;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;

import static java.util.Objects.requireNonNull;

@RequiredArgsConstructor
public class FileLoaderImpl implements FileLoader {

    private final FileFacadeImpl fileFacade;

    private <T> T load(T file, Path path) {
        try {
            Path parentPath = path.getParent();
            if (parentPath != null) Files.createDirectories(parentPath);

            boolean fileExists = Files.exists(path);
            if (!fileExists || Files.size(path) == 0L) fileFacade.yamlMapper().writeValue(path.toFile(), file);

            return fileFacade.yamlMapper().readerForUpdating(file).readValue(path.toFile());
        } catch (IOException e) {
            throw new FileLoadException(path, e);
        }
    }

    @Override
    public <T> @NonNull CompletableFuture<T> loadAsync(@NonNull T file) {
        requireNonNull(file, "file");

        return loadAsync(file, fileFacade.getFilePath(file));
    }

    @Override
    public <T> @NonNull CompletableFuture<T> loadAsync(@NonNull T file, @NonNull Path path) {
        return CompletableFuture.supplyAsync(() -> load(requireNonNull(file, "file"),
            requireNonNull(path, "path")), fileFacade.executor());
    }

    @Override
    public @NonNull CompletableFuture<FilePack> loadAsync(@NonNull FilePack files) {
        requireNonNull(files, "files");

        return CompletableFuture.allOf(
            loadAsync(files.config()),
            loadAsync(files.integration()),
            loadAsync(files.message()),
            loadAsync(files.permission()),
            loadAsync(files.placeholder()),
            loadMapAsync(files.localizations(), fileFacade.localizationsPath(), Localization::new),
            loadMapAsync(files.commands(), fileFacade.commandsPath(), Command::new)
        ).thenApply(_ -> files);
    }

    private <V> CompletableFuture<Void> loadMapAsync(Map<String, V> targetMap, Path directory,
                                                     Supplier<V> fallbackFactory) {
        Map<String, V> initialEntries = new HashMap<>();
        targetMap.forEach((key, value) -> initialEntries.put(key.toLowerCase(Locale.ROOT), value));

        Map<String, V> loadedEntries = new ConcurrentHashMap<>();

        return CompletableFuture.runAsync(() -> createDirectory(directory), fileFacade.executor())
            .thenComposeAsync(_ -> {
                List<CompletableFuture<Void>> futures = new ArrayList<>();

                for (Map.Entry<String, V> entry : initialEntries.entrySet()) {
                    String key = entry.getKey();
                    Path targetPath = findExistingFile(directory, key)
                        .orElseGet(() -> directory.resolve(key + ".yml"));

                    futures.add(
                        loadAsync(entry.getValue(), targetPath)
                            .thenAccept(loaded -> loadedEntries.put(key, loaded))
                    );
                }

                for (Path file : listYamlFiles(directory)) {
                    String key = removeExtension(file.getFileName().toString()).toLowerCase(Locale.ROOT);
                    if (!loadedEntries.containsKey(key) && !initialEntries.containsKey(key)) {
                        futures.add(
                            loadAsync(fallbackFactory.get(), file)
                                .thenAccept(loaded -> loadedEntries.put(key, loaded))
                        );
                    }
                }

                return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
            }, fileFacade.executor())
            .thenRun(() -> {
                targetMap.clear();
                targetMap.putAll(loadedEntries);
            });
    }

    private void createDirectory(Path directory) {
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new FileLoadException(directory, e);
        }
    }

    private List<Path> listYamlFiles(Path directory) {
        if (!Files.isDirectory(directory)) {
            return List.of();
        }
        try (var stream = Files.list(directory)) {
            return stream.filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".yml"))
                .toList();
        } catch (IOException e) {
            throw new FileLoadException(directory, e);
        }
    }

    private Optional<Path> findExistingFile(Path directory, String key) {
        Path yml = directory.resolve(key + ".yml");
        if (Files.exists(yml)) return Optional.of(yml);

        return Optional.empty();
    }

    private String removeExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex > 0 ? fileName.substring(0, dotIndex) : fileName;
    }
}