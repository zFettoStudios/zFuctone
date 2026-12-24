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

    static @NonNull Component empty() {
        return FactoryProvider.modelFactory().emptyComponent();
    }

    static @NonNull Component build(@NonNull String text) {
        return FactoryProvider.modelFactory().buildComponent(text);
    }

    @NonNull List<Component> children();
    @NonNull Set<TextDecoration> decorations();
    @NonNull TextColor color();
    @NonNull String text();
    ClickEvent clickEvent();
    HoverEvent hoverEvent();
    String insertion();
    String font();
    Integer shadowColor();
    ComponentContent content();

    @NonNull Component children(@NonNull Collection<Component> children);
    @NonNull Component decorations(@NonNull Collection<TextDecoration> decorations);
    @NonNull Component children(@NonNull Component... children);
    @NonNull Component decorations(@NonNull TextDecoration... decorations);
    @NonNull Component color(@NonNull TextColor color);
    @NonNull Component text(@NonNull String text);
    @NonNull Component clickEvent(ClickEvent clickEvent);
    @NonNull Component hoverEvent(HoverEvent hoverEvent);
    @NonNull Component insertion(String insertion);
    @NonNull Component font(String font);
    @NonNull Component shadowColor(Integer shadowColor);
    @NonNull Component content(ComponentContent content);

    @NonNull Component append(@NonNull Component component);

    interface Builder {
        @NonNull Builder children(@NonNull Collection<Component> children);
        @NonNull Builder decorations(@NonNull Collection<TextDecoration> decorations);
        @NonNull Builder children(@NonNull Component... children);
        @NonNull Builder decorations(@NonNull TextDecoration... decorations);
        @NonNull Builder color(@NonNull TextColor color);
        @NonNull Builder text(@NonNull String text);
        @NonNull Builder clickEvent(ClickEvent clickEvent);
        @NonNull Builder hoverEvent(HoverEvent hoverEvent);
        @NonNull Builder insertion(String insertion);
        @NonNull Builder font(String font);
        @NonNull Builder shadowColor(Integer shadowColor);
        @NonNull Builder content(ComponentContent content);

        @NonNull Builder decoration(@NonNull TextDecoration decoration);
        @NonNull Builder child(@NonNull Component child);
        @NonNull Builder append(@NonNull Component component);

        @NonNull Component build();
    }
}
