package com.zfettostudios.zfuctone.formatting.format;

import lombok.Getter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.Locale;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@Getter(onMethod_ = @NonNull)
@Accessors(fluent = true)
public class TextColorImpl implements TextColor {
    private final int hex;
    private final String name;

    public TextColorImpl(int hex, @NonNull String name) {
        this.hex = hex;
        this.name = requireNonNull(name, "name");
    }

    @Override
    public String asHexString() {
        return String.format(Locale.ROOT, "#%06X", this.hex & 0xFFFFFF);
    }

    public static @NonNull TextColor buildPermanent(int hex, @NonNull String name) {
        requireNonNull(name, "name");

        TextColor textColor = new TextColorImpl(hex, name.toLowerCase(Locale.ROOT));

        COLORS.put(textColor.name(), textColor);

        return textColor;
    }
}