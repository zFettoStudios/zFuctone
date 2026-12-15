package com.zfettostudios.zfuctone.model.context;

import com.zfettostudios.zfuctone.model.constant.context.ContextKey;
import com.zfettostudios.zfuctone.model.constant.context.ContextType;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.FactoryProvider;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.Map;

public interface FormattingContext {
    static @NonNull FormattingContext build() {
        return FactoryProvider.modelFactory().buildFormattingContext();
    }

    @NonNull FormattingContext set(@NonNull ContextKey key, @NonNull Object value);

    @Nullable <T> T get(@NonNull ContextKey key, @NonNull Class<T> target);

    @Nullable Object get(@NonNull ContextKey key);

    @Nullable FormattingContext remove(@NonNull ContextKey key);

    @NonNull FormattingContext setSender(@NonNull PlatformPlayer sender);

    @Nullable PlatformPlayer getSender();

    @NonNull FormattingContext setRecipient(@NonNull PlatformPlayer recipient);

    @Nullable PlatformPlayer getRecipient();

    @NonNull FormattingContext setRawText(@NonNull ValueString rawText);

    @Nullable ValueString getRawText();

    @NonNull Map<String, Object> getRawContext();

    @NonNull ContextType getType();

    @NonNull FormattingContext setType(@NonNull ContextType type);

    @NonNull FormattingContext copy();
}