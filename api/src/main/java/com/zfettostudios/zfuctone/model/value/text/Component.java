package com.zfettostudios.zfuctone.model.value.text;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.formatting.format.TextColor;
import com.zfettostudios.zfuctone.formatting.format.TextDecoration;
import com.zfettostudios.zfuctone.provider.FactoryProvider;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface Component {
    static @NonNull Builder builder() {
        return FactoryProvider.modelFactory().builderComponent();
    }

    static @NonNull Component build() {
        return builder().build();
    }

    @NonNull List<Component> children();
    @NonNull Set<TextDecoration> decorations();
    @NonNull TextColor color();
    @NonNull String text();

    @NonNull Component children(@NonNull Collection<Component> children);
    @NonNull Component decorations(@NonNull Collection<TextDecoration> decorations);
    @NonNull Component color(@NonNull TextColor color);
    @NonNull Component text(@NonNull String text);

    @NonNull Component append(@NonNull Component component);

    interface Builder {
        @NonNull Builder children(@NonNull Collection<Component> children);
        @NonNull Builder decorations(@NonNull Collection<TextDecoration> decorations);
        @NonNull Builder color(@NonNull TextColor color);
        @NonNull Builder text(@NonNull String text);

        @NonNull Builder decoration(@NonNull TextDecoration decoration);
        @NonNull Builder child(@NonNull Component child);
        @NonNull Builder append(@NonNull Component component);

        @NonNull Component build();
    }
}