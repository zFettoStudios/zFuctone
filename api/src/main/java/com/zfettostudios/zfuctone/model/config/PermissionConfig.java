package com.zfettostudios.zfuctone.model.config;

import lombok.Getter;
import lombok.experimental.Accessors;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.zfettostudios.zfuctone.annotation.config.FilePath;
import com.zfettostudios.zfuctone.util.Utils;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Objects.requireNonNull;

@Getter(onMethod_ = {@JsonAnyGetter})
@Accessors(fluent = true)
@FilePath(path = "permission")
public class PermissionConfig {
    private final @NonNull Map<String, Object> values = new ConcurrentHashMap<>();

    public PermissionConfig() {
    }

    @JsonAnySetter
    public void put(@NonNull String key, @NonNull Object value) {
        requireNonNull(key, "key");
        requireNonNull(value, "value");

        values.put(key, value);
    }

    public @Nullable Object get(@NonNull String path) {
        requireNonNull(path, "path");

        return Utils.get(path, values);
    }

    public PermissionConfig set(@NonNull String path, @NonNull Object value) {
        requireNonNull(path, "path");
        requireNonNull(value, "value");

        Utils.set(path, value, values);

        return this;
    }
}
