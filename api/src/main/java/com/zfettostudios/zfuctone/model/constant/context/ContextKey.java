package com.zfettostudios.zfuctone.model.constant.context;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class ContextKey {
    private static final Map<String, ContextKey> VALUES = new ConcurrentHashMap<>();

    public static final ContextKey COMMAND_CONTEXT = of("cloud:command_context");
    public static final ContextKey COMMAND_VALUE = of("zfuctone:command_value");

    public static final ContextKey TAG_RESOLVER = of("zfuctone:formatter:tag_resolver");
    public static final ContextKey TAG_ARGUMENTS = of("zfuctone:formatter:tag_arguments");

    private final String key;

    public static @NonNull ContextKey of(@NonNull String key) {
        return VALUES.computeIfAbsent(requireNonNull(key, "key"), ContextKey::new);
    }

    public static @NonNull Map<String, ContextKey> values() {
        return VALUES;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;

        if (!(obj instanceof ContextKey other)) return false;

        return key.equalsIgnoreCase(other.key);
    }

    @Override
    public int hashCode() {
        return key.toLowerCase(Locale.ROOT).hashCode();
    }
}
