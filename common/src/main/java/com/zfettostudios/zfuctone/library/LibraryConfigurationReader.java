package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.relocation.Relocation;
import com.grack.nanojson.JsonArray;
import com.grack.nanojson.JsonObject;
import com.grack.nanojson.JsonParser;
import com.grack.nanojson.JsonParserException;
import com.zfettostudios.zfuctone.exception.LibraryLoadException;
import org.jspecify.annotations.Nullable;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the libby-compatible JSON format: {@code repositories}, global {@code relocations} and {@code libraries}.
 */
final class LibraryConfigurationReader {
    private static final int SUPPORTED_VERSION = 0;

    private LibraryConfigurationReader() {
        throw new UnsupportedOperationException("Utility class");
    }

    static LibraryConfiguration read(InputStream input) {
        JsonObject root;
        try {
            root = JsonParser.object().from(input);
        } catch (JsonParserException e) {
            throw new LibraryLoadException("Malformed library configuration: " + e.getMessage(), e);
        }

        Object version = root.get("version");
        if (version != null && (!(version instanceof Number number) || number.intValue() != SUPPORTED_VERSION)) {
            throw new LibraryLoadException("Unsupported library configuration version " + version + ", expected " + SUPPORTED_VERSION);
        }

        List<Relocation> globalRelocations = relocations(array(root, "relocations"));
        List<Library> libraries = libraries(array(root, "libraries"), globalRelocations);

        return new LibraryConfiguration(strings(root, "repositories"), List.copyOf(libraries));
    }

    private static List<Library> libraries(@Nullable JsonArray array, List<Relocation> globalRelocations) {
        List<Library> libraries = new ArrayList<>();
        if (array == null) return libraries;

        for (Object entry : array) {
            JsonObject object = object(entry, "Invalid library: " + entry);

            Library.Builder builder = Library.builder()
                .groupId(required(object, "groupId"))
                .artifactId(required(object, "artifactId"))
                .version(required(object, "version"))
                .classifier(optionalString(object, "classifier"))
                .isolatedLoad(bool(object, "isolatedLoad"))
                .loaderId(optionalString(object, "loaderId"))
                .resolveTransitiveDependencies(bool(object, "resolveTransitiveDependencies"));

            String checksum = optionalString(object, "checksum");
            if (checksum != null) builder.checksum(checksum);

            String checksumFromBase64 = optionalString(object, "checksumFromBase64");
            if (checksumFromBase64 != null) {
                try {
                    builder.checksumFromBase64(checksumFromBase64);
                } catch (IllegalArgumentException e) {
                    throw new LibraryLoadException("The checksumFromBase64 property must be a valid Base64 SHA-256 checksum", e);
                }
            }

            JsonArray excluded = array(object, "excludedTransitiveDependencies");
            if (excluded != null) {
                for (Object dependency : excluded) {
                    JsonObject excludedObject = object(dependency, "Invalid excluded transitive dependency: " + dependency);
                    builder.excludeTransitiveDependency(required(excludedObject, "groupId"), required(excludedObject, "artifactId"));
                }
            }

            strings(object, "repositories").forEach(builder::repository);
            strings(object, "fallbackRepositories").forEach(builder::fallbackRepository);
            relocations(array(object, "relocations")).forEach(builder::relocate);
            globalRelocations.forEach(builder::relocate);

            libraries.add(builder.build());
        }

        return libraries;
    }

    private static List<Relocation> relocations(@Nullable JsonArray array) {
        List<Relocation> relocations = new ArrayList<>();
        if (array == null) return relocations;

        for (Object entry : array) {
            JsonObject object = object(entry, "Invalid relocation: " + entry);
            relocations.add(new Relocation(
                required(object, "pattern"),
                required(object, "relocatedPattern"),
                optionalStrings(object, "includes"),
                optionalStrings(object, "excludes")
            ));
        }

        return relocations;
    }

    private static @Nullable JsonArray array(JsonObject object, String key) {
        Object value = object.get(key);
        if (value == null) return null;
        if (value instanceof JsonArray array) return array;

        throw new LibraryLoadException("The " + key + " property must be an array");
    }

    private static List<String> strings(JsonObject object, String key) {
        List<String> strings = optionalStrings(object, key);
        return strings == null ? List.of() : strings;
    }

    private static @Nullable List<String> optionalStrings(JsonObject object, String key) {
        JsonArray array = array(object, key);
        if (array == null) return null;

        List<String> strings = new ArrayList<>();
        for (Object value : array) {
            strings.add(string(value, "The " + key + " property must contain only strings"));
        }

        return strings;
    }

    private static JsonObject object(Object value, String message) {
        if (value instanceof JsonObject object) return object;

        throw new LibraryLoadException(message);
    }

    private static String string(Object value, String message) {
        if (value instanceof String string) return string;

        throw new LibraryLoadException(message);
    }

    private static String required(JsonObject object, String key) {
        Object value = object.get(key);
        if (value instanceof String string) return string;

        throw new LibraryLoadException("The " + key + " property is required and must be a string");
    }

    private static @Nullable String optionalString(JsonObject object, String key) {
        Object value = object.get(key);
        if (value == null) return null;

        return string(value, "The " + key + " property must be a string");
    }

    private static boolean bool(JsonObject object, String key) {
        Object value = object.get(key);
        if (value == null) return false;
        if (value instanceof Boolean bool) return bool;

        throw new LibraryLoadException("The " + key + " property must be a boolean");
    }
}
