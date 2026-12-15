package com.zfettostudios.zfuctone.formatting.format;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TextColorImpl {
}

@Getter(onMethod_ = @NonNull)
@Accessors(fluent = true)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class TextColorT {
    public static final Map<String, TextColor> COLORS = new ConcurrentHashMap<>();
    private static final Cache<String, TextColor> COLOR_CACHE = Caffeine.newBuilder().softValues().build();

    public static final TextColor BLACK        = buildPermanent(0x000000, "black");
    public static final TextColor DARK_BLUE    = buildPermanent(0x0000AA, "dark_blue");
    public static final TextColor DARK_GREEN   = buildPermanent(0x00AA00, "dark_green");
    public static final TextColor DARK_AQUA    = buildPermanent(0x00AAAA, "dark_aqua");
    public static final TextColor DARK_RED     = buildPermanent(0xAA0000, "dark_red");
    public static final TextColor DARK_PURPLE  = buildPermanent(0xAA00AA, "dark_purple");
    public static final TextColor GOLD         = buildPermanent(0xFFAA00, "gold");
    public static final TextColor GRAY         = buildPermanent(0xAAAAAA, "gray");
    public static final TextColor DARK_GRAY    = buildPermanent(0x555555, "dark_gray");
    public static final TextColor BLUE         = buildPermanent(0x5555FF, "blue");
    public static final TextColor GREEN        = buildPermanent(0x55FF55, "green");
    public static final TextColor AQUA         = buildPermanent(0x55FFFF, "aqua");
    public static final TextColor RED          = buildPermanent(0xFF5555, "red");
    public static final TextColor LIGHT_PURPLE = buildPermanent(0xFF55FF, "light_purple");
    public static final TextColor YELLOW       = buildPermanent(0xFFFF55, "yellow");
    public static final TextColor WHITE        = buildPermanent(0xFFFFFF, "white");

    private final int hex;
    private final String name;

    public int red() {
        return getRedFromHex(this.hex);
    }

    public int green() {
        return getGreenFromHex(this.hex);
    }

    public int blue() {
        return getBlueFromHex(this.hex);
    }

    public static @NonNull TextColor buildPermanent(int hex, @NonNull String name) {


        TextColor textColor = new TextColor(hex, name.toLowerCase(Locale.ROOT));

        COLORS.put(textColor.name, textColor);

        return textColor;
    }

    public static @NonNull TextColor build(int hex, @NonNull String name) {
        return COLOR_CACHE.get(name.toLowerCase(Locale.ROOT), key -> new TextColor(hex, key));
    }

    public @NonNull String asHexString() {
        return String.format(Locale.ROOT, "#%06X", this.hex & 0xFFFFFF);
    }

    public static int toHexFrom(int red, int green, int blue) {
        return (Math.clamp(red, 0, 255) << 16)
            | (Math.clamp(green, 0, 255) << 8)
            | Math.clamp(blue, 0, 255);
    }

    public static @NonNull TextColor color(int red, int green, int blue) {
        int hex = toHexFrom(red, green, blue);
        return new TextColor(hex, String.format(Locale.ROOT, "#%06x", hex));
    }

    public static int getRedFromHex(int hex) {
        return (hex >> 16) & 0xFF;
    }

    public static int getGreenFromHex(int hex) {
        return (hex >> 8) & 0xFF;
    }

    public static int getBlueFromHex(int hex) {
        return hex & 0xFF;
    }

    public static int parseHex(@NonNull String raw) {
        String cleaned = raw.trim();

        if (cleaned.startsWith("#")) cleaned = cleaned.substring(1);
        else if (cleaned.regionMatches(true, 0, "0x", 0, 2))
            cleaned = cleaned.substring(2);

        if (cleaned.length() != 6 || !isHexDigits(cleaned))
            throw new IllegalArgumentException("Invalid hex color: " + raw);

        return Integer.parseInt(cleaned, 16);
    }

    public static boolean isHexDigits(@NonNull String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean isDigit = c >= '0' && c <= '9';
            boolean isLowerHex = c >= 'a' && c <= 'f';
            boolean isUpperHex = c >= 'A' && c <= 'F';

            if (!isDigit && !isLowerHex && !isUpperHex) return false;
        }

        return true;
    }

    public static @NonNull TextColor fromHexString(@NonNull String raw) {
        int hex = parseHex(raw);
        return new TextColor(hex, String.format(Locale.ROOT, "#%06x", hex));
    }
}