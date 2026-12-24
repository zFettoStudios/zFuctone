package com.zfettostudios.zfuctone.formatting.minimessage;

import lombok.experimental.UtilityClass;

import com.zfettostudios.zfuctone.formatting.format.TextDecoration;
import com.zfettostudios.zfuctone.model.value.text.ClickEvent;
import com.zfettostudios.zfuctone.model.value.text.HoverEvent;

@UtilityClass
public class MiniMessageTag {
    public final int KEY_NONE = 0;
    public final int KEY_COLOR = 1;
    public final int KEY_GRADIENT = 2;
    public final int KEY_RAINBOW = 3;
    public final int KEY_CLICK = 4;
    public final int KEY_HOVER = 5;
    public final int KEY_INSERTION = 6;
    public final int KEY_FONT = 7;
    public final int KEY_SHADOW = 8;
    public final int KEY_DEC_BASE = 10;

    public final int[] PRIDE_RAINBOW = { 0xE50000, 0xFF8D00, 0xFFEE00, 0x028121, 0x004CFF, 0x770088 };
    private final int[] PRIDE_PROGRESS = { 0xFFFFFF, 0xFFAFC7, 0x73D7EE, 0x613915, 0x000000, 0xE50000, 0xFF8D00, 0xFFEE00, 0x028121, 0x004CFF, 0x770088 };
    private final int[] PRIDE_TRANS = { 0x5BCEFA, 0xF5A9B8, 0xFFFFFF, 0xF5A9B8, 0x5BCEFA };
    private final int[] PRIDE_BI = { 0xD60270, 0x9B4F96, 0x0038A8 };
    private final int[] PRIDE_PAN = { 0xFF218C, 0xFFD800, 0x21B1FF };
    private final int[] PRIDE_NB = { 0xFCF434, 0xFFFFFF, 0x9C59D1, 0x2C2C2C };
    private final int[] PRIDE_LESBIAN = { 0xD52D00, 0xEF7627, 0xFF9A56, 0xFFFFFF, 0xD162A4, 0xB55690, 0xA30262 };
    private final int[] PRIDE_ACE = { 0x000000, 0xA3A3A3, 0xFFFFFF, 0x800080 };
    private final int[] PRIDE_ARO = { 0x3DA542, 0xA7D379, 0xFFFFFF, 0xA9A9A9, 0x000000 };

    public int trimStart(CharSequence input, int start, int end) {
        while (start < end && input.charAt(start) <= ' ') start++;
        return start;
    }

    public int trimEnd(CharSequence input, int start, int end) {
        while (end > start && input.charAt(end - 1) <= ' ') end--;
        return end;
    }

    public boolean equalsIgnoreCaseSlice(CharSequence input, int start, int end, String lowerTarget) {
        return (end - start) == lowerTarget.length()
            && MiniMessageColors.equalsIgnoreCase(input, start, lowerTarget);
    }

    public boolean isColorWrapperName(CharSequence input, int start, int end) {
        int len = end - start;
        return switch (len) {
            case 1 -> {
                char c = input.charAt(start);
                yield c == 'c' || c == 'C';
            }
            case 5 -> MiniMessageColors.equalsIgnoreCase(input, start, "color");
            case 6 -> MiniMessageColors.equalsIgnoreCase(input, start, "colour");
            default -> false;
        };
    }

    public boolean isResetName(CharSequence input, int start, int end) {
        int len = end - start;
        return (len == 1 && (input.charAt(start) == 'r' || input.charAt(start) == 'R'))
            || equalsIgnoreCaseSlice(input, start, end, "reset");
    }

    public boolean isNewlineName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "br")
            || equalsIgnoreCaseSlice(input, start, end, "newline");
    }

    public boolean isGradientName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "gradient");
    }

    public boolean isRainbowName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "rainbow");
    }

    public boolean isTransitionName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "transition");
    }

    public boolean isPrideName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "pride");
    }

    public boolean isClickName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "click");
    }

    public boolean isHoverName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "hover");
    }

    public boolean isInsertionName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "insertion");
    }

    public boolean isFontName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "font");
    }

    public boolean isShadowName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "shadow");
    }

    public boolean isKeybindName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "keybind")
            || equalsIgnoreCaseSlice(input, start, end, "key");
    }

    public boolean isTranslatableName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "translatable")
            || equalsIgnoreCaseSlice(input, start, end, "lang")
            || equalsIgnoreCaseSlice(input, start, end, "tr");
    }

    public boolean isScoreName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "score");
    }

    public boolean isSelectorName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "selector")
            || equalsIgnoreCaseSlice(input, start, end, "sel");
    }

    public boolean isNbtName(CharSequence input, int start, int end) {
        return equalsIgnoreCaseSlice(input, start, end, "nbt");
    }

    public ClickEvent.Action resolveClickAction(CharSequence input, int start, int end) {
        start = trimStart(input, start, end);
        end = trimEnd(input, start, end);
        if (equalsIgnoreCaseSlice(input, start, end, "open_url")) return ClickEvent.Action.OPEN_URL;
        if (equalsIgnoreCaseSlice(input, start, end, "open_file")) return ClickEvent.Action.OPEN_FILE;
        if (equalsIgnoreCaseSlice(input, start, end, "run_command")) return ClickEvent.Action.RUN_COMMAND;
        if (equalsIgnoreCaseSlice(input, start, end, "suggest_command")) return ClickEvent.Action.SUGGEST_COMMAND;
        if (equalsIgnoreCaseSlice(input, start, end, "change_page")) return ClickEvent.Action.CHANGE_PAGE;
        if (equalsIgnoreCaseSlice(input, start, end, "copy_to_clipboard")) return ClickEvent.Action.COPY_TO_CLIPBOARD;
        return null;
    }

    public HoverEvent.Action resolveHoverAction(CharSequence input, int start, int end) {
        start = trimStart(input, start, end);
        end = trimEnd(input, start, end);
        if (equalsIgnoreCaseSlice(input, start, end, "show_text")) return HoverEvent.Action.SHOW_TEXT;
        if (equalsIgnoreCaseSlice(input, start, end, "show_item")) return HoverEvent.Action.SHOW_ITEM;
        if (equalsIgnoreCaseSlice(input, start, end, "show_entity")) return HoverEvent.Action.SHOW_ENTITY;
        return null;
    }

    public int[] resolvePrideStops(CharSequence input, int start, int end) {
        if (equalsIgnoreCaseSlice(input, start, end, "pride")) return PRIDE_RAINBOW;
        if (equalsIgnoreCaseSlice(input, start, end, "progress")) return PRIDE_PROGRESS;
        if (equalsIgnoreCaseSlice(input, start, end, "trans")) return PRIDE_TRANS;
        if (equalsIgnoreCaseSlice(input, start, end, "bi")) return PRIDE_BI;
        if (equalsIgnoreCaseSlice(input, start, end, "pan")) return PRIDE_PAN;
        if (equalsIgnoreCaseSlice(input, start, end, "nb")) return PRIDE_NB;
        if (equalsIgnoreCaseSlice(input, start, end, "lesbian")) return PRIDE_LESBIAN;
        if (equalsIgnoreCaseSlice(input, start, end, "ace")) return PRIDE_ACE;
        if (equalsIgnoreCaseSlice(input, start, end, "aro")) return PRIDE_ARO;
        return null;
    }

    public TextDecoration resolveDecoration(CharSequence input, int start, int end) {
        int len = end - start;
        return switch (len) {
            case 1 -> {
                char c = toLowerAscii(input.charAt(start));
                yield switch (c) {
                    case 'b' -> TextDecoration.BOLD;
                    case 'i' -> TextDecoration.ITALIC;
                    case 'u' -> TextDecoration.UNDERLINE;
                    default -> null;
                };
            }
            case 2 -> {
                char c0 = toLowerAscii(input.charAt(start));
                char c1 = toLowerAscii(input.charAt(start + 1));
                if (c0 == 'e' && c1 == 'm') yield TextDecoration.ITALIC;
                if (c0 == 's' && c1 == 't') yield TextDecoration.STRIKETHROUGH;
                yield null;
            }
            case 3 -> MiniMessageColors.equalsIgnoreCase(input, start, "obf") ? TextDecoration.OBFUSCATED : null;
            case 4 -> MiniMessageColors.equalsIgnoreCase(input, start, "bold") ? TextDecoration.BOLD : null;
            case 6 -> MiniMessageColors.equalsIgnoreCase(input, start, "italic") ? TextDecoration.ITALIC : null;
            case 9 -> MiniMessageColors.equalsIgnoreCase(input, start, "underline") ? TextDecoration.UNDERLINE : null;
            case 10 -> {
                if (MiniMessageColors.equalsIgnoreCase(input, start, "underlined")) yield TextDecoration.UNDERLINE;
                if (MiniMessageColors.equalsIgnoreCase(input, start, "obfuscated")) yield TextDecoration.OBFUSCATED;
                yield null;
            }
            case 13 -> MiniMessageColors.equalsIgnoreCase(input, start, "strikethrough") ? TextDecoration.STRIKETHROUGH : null;
            default -> null;
        };
    }

    public int decorationKey(TextDecoration dec) {
        return KEY_DEC_BASE + dec.ordinal();
    }

    public boolean isColorTagName(CharSequence input, int start, int end) {
        return isColorWrapperName(input, start, end)
            || (start < end && input.charAt(start) == '#')
            || MiniMessageColors.parseNamed(input, start, end) != null;
    }

    public int resolveCloseKey(CharSequence input, int start, int end) {
        start = trimStart(input, start, end);
        end = trimEnd(input, start, end);
        if (start >= end) return KEY_NONE;

        for (int i = start; i < end; i++) {
            if (input.charAt(i) == ':') {
                end = trimEnd(input, start, i);
                break;
            }
        }
        if (start >= end) return KEY_NONE;

        if (isColorTagName(input, start, end) || isTransitionName(input, start, end)) return KEY_COLOR;
        TextDecoration dec = resolveDecoration(input, start, end);
        if (dec != null) return decorationKey(dec);
        if (isGradientName(input, start, end) || isPrideName(input, start, end)) return KEY_GRADIENT;
        if (isRainbowName(input, start, end)) return KEY_RAINBOW;
        if (isClickName(input, start, end)) return KEY_CLICK;
        if (isHoverName(input, start, end)) return KEY_HOVER;
        if (isInsertionName(input, start, end)) return KEY_INSERTION;
        if (isFontName(input, start, end)) return KEY_FONT;
        if (isShadowName(input, start, end)) return KEY_SHADOW;
        if (isResetName(input, start, end)) return -1;
        return KEY_NONE;
    }

    public boolean tryParseFloat(CharSequence input, int start, int end, float[] out) {
        start = trimStart(input, start, end);
        end = trimEnd(input, start, end);
        if (start >= end) return false;

        int i = start;
        boolean neg = false;
        char first = input.charAt(i);
        if (first == '-' || first == '+') {
            neg = first == '-';
            i++;
            if (i >= end) return false;
        }

        double result = 0.0;
        boolean hasDigit = false;
        while (i < end) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') {
                result = result * 10.0 + (c - '0');
                hasDigit = true;
                i++;
            } else {
                break;
            }
        }

        if (i < end && input.charAt(i) == '.') {
            i++;
            double frac = 0.1;
            while (i < end) {
                char c = input.charAt(i);
                if (c >= '0' && c <= '9') {
                    result += (c - '0') * frac;
                    frac *= 0.1;
                    hasDigit = true;
                    i++;
                } else {
                    return false;
                }
            }
        }

        if (!hasDigit || i != end) return false;
        float val = (float) (neg ? -result : result);
        if (!Float.isFinite(val)) return false;
        out[0] = val;
        return true;
    }

    private char toLowerAscii(char c) {
        return (c >= 'A' && c <= 'Z') ? (char) (c + 32) : c;
    }
}
