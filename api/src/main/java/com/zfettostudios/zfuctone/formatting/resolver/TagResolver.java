package com.zfettostudios.zfuctone.formatting.resolver;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.provider.FactoryProvider;

import java.util.Collection;
import java.util.Set;
import java.util.function.Function;

public interface TagResolver {
    static @NonNull TagResolver resolve(@NonNull TagResolver... resolvers) {
        TagResolver tagResolver = build();

        for (TagResolver resolver : resolvers) tagResolver.resolvers().addAll(resolver.resolvers());

        return tagResolver;
    }

    static @NonNull TagResolver resolve(@NonNull Collection<TagResolver> resolvers) {
        TagResolver tagResolver = build();

        for (TagResolver resolver : resolvers) tagResolver.resolvers().addAll(resolver.resolvers());

        return tagResolver;
    }

    static @NonNull TagResolver build(@NonNull Function<@NonNull FormattingContext, @Nullable String> getMessage) {
        return FactoryProvider.modelFactory().buildTagResolver(getMessage);
    }

    static @NonNull TagResolver build() {
        return FactoryProvider.modelFactory().buildTagResolver();
    }

    @NonNull Set<Function<@NonNull FormattingContext, @Nullable String>> resolvers();
}