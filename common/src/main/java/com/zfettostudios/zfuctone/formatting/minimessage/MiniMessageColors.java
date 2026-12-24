package com.zfettostudios.zfuctone.formatting.minimessage;

import lombok.experimental.UtilityClass;

import com.zfettostudios.zfuctone.formatting.format.TextColor;
import com.zfettostudios.zfuctone.formatting.format.TextDecoration;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@UtilityClass
public class MiniMessageColors {
    private final int MAX_HEX_CACHE_SIZE = 2048;
    private final Map<Integer, TextColor> HEX_CACHE = new ConcurrentHashMap<>();
    private final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();
    private final String[] ASCII_CHARS = createAsciiChars();

    public TextColor parseNamed(CharSequence input, int start, int end) {
        int len = end - start;
        return switch (len) {
            case 3 -> equalsIgnoreCase(input, start, "red") ? TextColor.RED : null;
            case 4 -> {
                if (equalsIgnoreCase(input, start, "aqua")) yield TextColor.AQUA;
                if (equalsIgnoreCase(input, start, "blue")) yield TextColor.BLUE;
                if (equalsIgnoreCase(input, start, "gold")) yield TextColor.GOLD;
                if (equalsIgnoreCase(input, start, "gray") || equalsIgnoreCase(input, start, "grey")) yield TextColor.GRAY;
                yield null;
            }
            case 5 -> {
                if (equalsIgnoreCase(input, start, "black")) yield TextColor.BLACK;
                if (equalsIgnoreCase(input, start, "green")) yield TextColor.GREEN;
                if (equalsIgnoreCase(input, start, "white")) yield TextColor.WHITE;
                yield null;
            }
            case 6 -> equalsIgnoreCase(input, start, "yellow") ? TextColor.YELLOW : null;
            case 8 -> equalsIgnoreCase(input, start, "dark_red") ? TextColor.DARK_RED : null;
            case 9 -> {
                if (equalsIgnoreCase(input, start, "dark_aqua")) yield TextColor.DARK_AQUA;
                if (equalsIgnoreCase(input, start, "dark_blue")) yield TextColor.DARK_BLUE;
                if (equalsIgnoreCase(input, start, "dark_gray") || equalsIgnoreCase(input, start, "dark_grey")) yield TextColor.DARK_GRAY;
                yield null;
            }
            case 10 -> equalsIgnoreCase(input, start, "dark_green") ? TextColor.DARK_GREEN : null;
            case 11 -> equalsIgnoreCase(input, start, "dark_purple") ? TextColor.DARK_PURPLE : null;
            case 12 -> equalsIgnoreCase(input, start, "light_purple") ? TextColor.LIGHT_PURPLE : null;
            default -> null;
        };
    }

    public int parseHexValue(CharSequence input, int start, int end) {
        start = MiniMessageTag.trimStart(input, start, end);
        end = MiniMessageTag.trimEnd(input, start, end);
        if (start >= end) return -1;

        TextColor named = parseNamed(input, start, end);
        if (named != null) return named.hex();

        return parseHexDigits(input, start, end);
    }

    public TextColor parseHexColor(CharSequence input, int start, int end) {
        start = MiniMessageTag.trimStart(input, start, end);
        end = MiniMessageTag.trimEnd(input, start, end);
        if (start >= end) return null;

        int hex = parseHexDigits(input, start, end);
        return hex >= 0 ? resolveByHex(hex) : null;
    }

    public TextColor parseColor(CharSequence input, int start, int end) {
        start = MiniMessageTag.trimStart(input, start, end);
        end = MiniMessageTag.trimEnd(input, start, end);
        if (start >= end) return null;

        TextColor named = parseNamed(input, start, end);
        if (named != null) return named;

        int hex = parseHexDigits(input, start, end);
        return hex >= 0 ? resolveByHex(hex) : null;
    }

    private int parseHexDigits(CharSequence input, int start, int end) {
        if (input.charAt(start) != '#') return -1;
        int hexStart = start + 1;
        int hexLen = end - hexStart;

        if (hexLen == 3) {
            int r = hexDigit(input.charAt(hexStart));
            int g = hexDigit(input.charAt(hexStart + 1));
            int b = hexDigit(input.charAt(hexStart + 2));
            if ((r | g | b) < 0) return -1;
            return ((r << 4 | r) << 16) | ((g << 4 | g) << 8) | (b << 4 | b);
        }

        if (hexLen == 6) {
            int value = 0;
            for (int i = 0; i < 6; i++) {
                int d = hexDigit(input.charAt(hexStart + i));
                if (d < 0) return -1;
                value = (value << 4) | d;
            }
            return value;
        }

        return -1;
    }

    public TextColor resolveByHex(int hex) {
        int masked = hex & 0xFFFFFF;
        TextColor cached = HEX_CACHE.get(masked);
        if (cached != null) return cached;

        TextColor resolved = createHexColor(masked);
        if (HEX_CACHE.size() < MAX_HEX_CACHE_SIZE) {
            TextColor prev = HEX_CACHE.putIfAbsent(masked, resolved);
            if (prev != null) return prev;
        }
        return resolved;
    }

    private TextColor createHexColor(int masked) {
        String name = formatHexName(masked);
        TextColor existing = TextColor.COLORS.get(name);
        return existing != null ? existing : TextColor.build(masked, name);
    }

    public String sliceCodePoint(String text, int index, int codePoint, int charCount) {
        if (codePoint < 128) return ASCII_CHARS[codePoint];
        return text.substring(index, index + charCount);
    }

    private String[] createAsciiChars() {
        String[] arr = new String[128];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = String.valueOf((char) i);
        }
        return arr;
    }

    private String formatHexName(int hex) {
        char[] buf = new char[7];
        buf[0] = '#';
        buf[1] = HEX_DIGITS[(hex >>> 20) & 0xF];
        buf[2] = HEX_DIGITS[(hex >>> 16) & 0xF];
        buf[3] = HEX_DIGITS[(hex >>> 12) & 0xF];
        buf[4] = HEX_DIGITS[(hex >>> 8) & 0xF];
        buf[5] = HEX_DIGITS[(hex >>> 4) & 0xF];
        buf[6] = HEX_DIGITS[hex & 0xF];
        return new String(buf);
    }

    private int hexDigit(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        if (c >= 'a' && c <= 'f') return c - 'a' + 10;
        if (c >= 'A' && c <= 'F') return c - 'A' + 10;
        return -1;
    }

    public boolean equalsIgnoreCase(CharSequence input, int start, String lowerTarget) {
        int len = lowerTarget.length();
        for (int i = 0; i < len; i++) {
            char c = input.charAt(start + i);
            if (c >= 'A' && c <= 'Z') c = (char) (c + 32);
            if (c != lowerTarget.charAt(i)) return false;
        }
        return true;
    }

    public int decorationBit(TextDecoration dec) {
        return 1 << dec.ordinal();
    }
}
