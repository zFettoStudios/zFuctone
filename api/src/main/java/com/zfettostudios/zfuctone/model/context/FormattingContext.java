package com.zfettostudios.zfuctone.model.context;

import com.zfettostudios.zfuctone.model.constant.context.ContextKey;
import com.zfettostudios.zfuctone.model.constant.context.ContextType;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.provider.FactoryProvider;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.Map;

public interface FormattingContext {
    static @NonNull FormattingContext empty() {
        return FactoryProvider.modelFactory().emptyFormattingContext();
    }

    @NonNull FormattingContext set(@NonNull ContextKey key, @NonNull Object value);

    @Nullable <T> T get(@NonNull ContextKey key, @NonNull Class<T> target);

    @Nullable Object get(@NonNull ContextKey key);

    @NonNull FormattingContext remove(@NonNull ContextKey key);

    @NonNull FormattingContext setSender(@NonNull
                                         PlatformUser sender);

    @Nullable
    PlatformUser getSender();

    @NonNull FormattingContext setRecipient(@NonNull
                                            PlatformUser recipient);

    @Nullable
    PlatformUser getRecipient();

    @NonNull FormattingContext setRawText(@NonNull
                                          ListOrString rawText);

    @Nullable
    ListOrString getRawText();

    @NonNull Map<ContextKey, Object> getRawContext();

    @NonNull ContextType getType();

    @NonNull FormattingContext setType(@NonNull ContextType type);

    @NonNull FormattingContext copy();
    @NonNull FormattingContext clear();
}