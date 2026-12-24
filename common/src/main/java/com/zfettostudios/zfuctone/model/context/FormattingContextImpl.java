package com.zfettostudios.zfuctone.model.context;

import lombok.Getter;
import lombok.NoArgsConstructor;

import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@Getter
@NoArgsConstructor
public class FormattingContextImpl implements FormattingContext {
    private final Map<String, Object> rawContext = new ConcurrentHashMap<>();
    private PlatformUser sender;
    private String rawText;

    public FormattingContextImpl(String rawText) {
        setRawText(rawText);
    }

    public <T> @NonNull T set(@NonNull String key, @NonNull T value) {
        requireNonNull(value, "value");

        rawContext.put(requireNonNull(key, "key"), value);
        return value;
    }

    public @Nullable <T> T get(@NonNull String key, @NonNull Class<T> target) {
        requireNonNull(target, "target");

        Object value = rawContext.get(requireNonNull(key, "key"));
        if (target.isInstance(value)) return target.cast(value);

        return null;
    }

    @Override
    public @Nullable Object get(@NonNull String key) {
        return rawContext.get(requireNonNull(key, "key"));
    }

    public @Nullable <T> T remove(@NonNull String key, @NonNull Class<T> target) {
        requireNonNull(target, "target");

        Object value = rawContext.remove(requireNonNull(key, "key"));
        if (target.isInstance(value)) return target.cast(value);

        return null;
    }

    @Override
    public @Nullable Object remove(@NonNull String key) {
        return rawContext.remove(requireNonNull(key, "key"));
    }

    public @NonNull PlatformUser setSender(@NonNull
                                           PlatformUser sender) {
        return this.sender = requireNonNull(sender, "sender");
    }

    public @Nullable PlatformUser getSender() {
        return sender;
    }

    public @NonNull String setRawText(@NonNull String rawText) {
        return this.rawText = requireNonNull(rawText, "rawText");
    }

    public @Nullable String getRawText() {
        return rawText;
    }
}