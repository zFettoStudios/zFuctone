package com.zfettostudios.zfuctone.formatting.format;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.provider.FactoryProvider;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public interface TextColor {
    Map<String, TextColor> COLORS = new ConcurrentHashMap<>();

    TextColor BLACK        = buildPermanent(0x000000, "black");
    TextColor DARK_BLUE    = buildPermanent(0x0000AA, "dark_blue");
    TextColor DARK_GREEN   = buildPermanent(0x00AA00, "dark_green");
    TextColor DARK_AQUA    = buildPermanent(0x00AAAA, "dark_aqua");
    TextColor DARK_RED     = buildPermanent(0xAA0000, "dark_red");
    TextColor DARK_PURPLE  = buildPermanent(0xAA00AA, "dark_purple");
    TextColor GOLD         = buildPermanent(0xFFAA00, "gold");
    TextColor GRAY         = buildPermanent(0xAAAAAA, "gray");
    TextColor DARK_GRAY    = buildPermanent(0x555555, "dark_gray");
    TextColor BLUE         = buildPermanent(0x5555FF, "blue");
    TextColor GREEN        = buildPermanent(0x55FF55, "green");
    TextColor AQUA         = buildPermanent(0x55FFFF, "aqua");
    TextColor RED          = buildPermanent(0xFF5555, "red");
    TextColor LIGHT_PURPLE = buildPermanent(0xFF55FF, "light_purple");
    TextColor YELLOW       = buildPermanent(0xFFFF55, "yellow");
    TextColor WHITE        = buildPermanent(0xFFFFFF, "white");

    static @NonNull TextColor buildPermanent(int hex, @NonNull String name) {
        return FactoryProvider.generalFactory().buildTextColorPermanent(hex, name);
    }

    static @NonNull TextColor build(int hex, @NonNull String name) {
        return FactoryProvider.generalFactory().buildTextColor(hex, name);
    }

    static int toHexFrom(int red, int green, int blue) {
        return (Math.clamp(red, 0, 255) << 16)
            | (Math.clamp(green, 0, 255) << 8)
            | Math.clamp(blue, 0, 255);
    }

    static int getRedFromHex(int hex) {
        return (hex >> 16) & 0xFF;
    }

    static int getGreenFromHex(int hex) {
        return (hex >> 8) & 0xFF;
    }

    static int getBlueFromHex(int hex) {
        return hex & 0xFF;
    }

    static int parseHex(@NonNull String raw) {
        requireNonNull(raw, "raw");

        String cleaned = raw.trim();

        if (cleaned.startsWith("#")) cleaned = cleaned.substring(1);
        else if (cleaned.regionMatches(true, 0, "0x", 0, 2))
            cleaned = cleaned.substring(2);

        if (cleaned.length() != 6 || !isHexDigits(cleaned))
            throw new IllegalArgumentException("Invalid hex color: " + raw);

        return Integer.parseInt(cleaned, 16);
    }

    static boolean isHexDigits(@NonNull String value) {
        requireNonNull(value, "value");

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean isDigit = c >= '0' && c <= '9';
            boolean isLowerHex = c >= 'a' && c <= 'f';
            boolean isUpperHex = c >= 'A' && c <= 'F';

            if (!isDigit && !isLowerHex && !isUpperHex) return false;
        }

        return true;
    }

    int hex();
    @NonNull String name();
    default int red() {
        return getRedFromHex(hex());
    }
    default int green() {
        return getGreenFromHex(hex());
    }
    default int blue() {
        return getBlueFromHex(hex());
    }

    @NonNull String asHexString();
}