package com.zfettostudios.zfuctone.file;

import lombok.Getter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.annotation.config.FilePath;
import com.zfettostudios.zfuctone.file.mapper.BuilderMapper;
import com.zfettostudios.zfuctone.model.config.Config;
import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.model.config.PlaceholderConfig;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.model.config.MessageConfig;
import com.zfettostudios.zfuctone.model.config.PermissionConfig;
import com.zfettostudios.zfuctone.model.constant.type.LocalizationType;
import com.zfettostudios.zfuctone.model.file.FilePack;
import com.zfettostudios.zfuctone.model.value.command.CommandValue;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.toml.TomlMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@Getter
@Accessors(fluent = true)
public class FileFacadeImpl implements FileFacade {
    private final Path dataDirectoryPath;
    private final Path localizationsPath;
    private final Path commandsPath;

    private final FileLoader loader;
    private final FileWriter writer;
    private final YAMLMapper yamlMapper = BuilderMapper.buildYamlMapper();
    private final TomlMapper tomlMapper = BuilderMapper.buildTomlMapper();
    private final JsonMapper jsonMapper = BuilderMapper.buildJsonMapper();
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final LazyInstance<ReflectionResolver> reflectionResolver = LazyInstance.build(ReflectionResolver.class,
        ZFuctone::reflectionResolver);
    private final FilePack files = new FilePack();

    private Localization localizationPlayerDefault;
    private Localization localizationConsole;
    private Localization localizationCommandBlockDefault;

    public FileFacadeImpl(Path dataDirectoryPath) {
        this.dataDirectoryPath = dataDirectoryPath;
        localizationsPath = dataDirectoryPath.resolve("localizations");
        commandsPath = dataDirectoryPath.resolve("commands");

        loader = new FileLoaderImpl(this);
        writer = new FileWriterImpl(this);
    }

    @Override
    public @NonNull Config config() {
        return files.config();
    }

    @Override
    public @NonNull MessageConfig message() {
        return files.message();
    }

    @Override
    public @NonNull Map<String, CommandValue> commands() {
        return files.commands();
    }

    @Override
    public @NonNull PermissionConfig permission() {
        return files.permission();
    }

    @Override
    public @NonNull IntegrationConfig integration() {
        return files.integration();
    }

    @Override
    public @NonNull PlaceholderConfig placeholder() {
        return files.placeholder();
    }

    @Override
    public @NonNull Map<String, Localization> localizations() {
        return files.localizations();
    }

    @Override
    public Localization localization(@NonNull LocalizationType type) {
        return switch (requireNonNull(type, "type")) {
            case PLAYER -> localizationPlayerDefault;
            case CONSOLE -> localizationConsole;
            case COMMAND_BLOCK -> localizationCommandBlockDefault;
        };
    }

    @Override
    public @Nullable Localization localization(@NonNull String locale) {
        return localizations().get(requireNonNull(locale, "locale"));
    }

    @Override
    public Localization localizationOrDefault(@NonNull String locale, @NonNull LocalizationType type) {
        switch (requireNonNull(type, "type")) {
            case PLAYER -> {
                if (!config().language().player().byPlayer()) return localizationPlayerDefault;
            }
            case CONSOLE -> {
                return localizationConsole;
            }
            case COMMAND_BLOCK -> {
                if (config().language().commandBlock().byConsole()) return localizationConsole;
                else if (!config().language().commandBlock().byPlayer()) return localizationCommandBlockDefault;
            }
        }

        Localization localization = localization(requireNonNull(locale, "locale"));
        if (localization == null) return localizationPlayerDefault;

        return localization;
    }

    @Override
    public @NonNull FileFacade saveFiles() {
        writer.saveAsync(files).join();
        return this;
    }

    @Override
    public @NonNull FileFacade updateFiles() {
        loader.loadAsync(files).join();

        localizationPlayerDefault = localization(config().language().player().type());
        localizationConsole = localization(config().language().console().type());
        localizationCommandBlockDefault = localization(config().language().commandBlock().type());

        saveFiles();

        return this;
    }

    @Override
    public @NonNull Path getFilePath(@NonNull Object config) {
        requireNonNull(config, "config");

        FilePath filePath = reflectionResolver.get().getAnnotation(FilePath.class, config);
        String path = filePath.path();

        switch (filePath.extension()) {
            case YAML -> path = path + ".yml";
            case JSON -> path = path + ".json";
            case TOML -> path = path + ".toml";
        }

        return switch (filePath.directory()) {
            case ROOT -> dataDirectoryPath.resolve(path);
            case LOCALIZATIONS -> localizationsPath.resolve(path);
            case COMMANDS -> commandsPath.resolve(path);
        };
    }

    @Override
    public @NonNull FileFacade enable() {
        return updateFiles();
    }

    @Override
    public @NonNull FileFacade disable() {
        return saveFiles();
    }

    @Override
    public @NonNull FileFacade reload() {
        return updateFiles();
    }
}
