package com.zfettostudios.zfuctone.formatting.format;

import java.util.List;

public enum TextDecoration {
    OBFUSCATED,
    UNDERLINE,
    STRIKETHROUGH,
    ITALIC,
    BOLD;

    public static final List<TextDecoration> VALUES = List.of(values());
}