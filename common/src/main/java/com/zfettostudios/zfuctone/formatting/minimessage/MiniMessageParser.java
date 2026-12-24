package com.zfettostudios.zfuctone.formatting.minimessage;

import lombok.experimental.UtilityClass;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.formatting.format.TextColor;
import com.zfettostudios.zfuctone.formatting.format.TextDecoration;
import com.zfettostudios.zfuctone.formatting.minimessage.effect.GradientEffect;
import com.zfettostudios.zfuctone.formatting.minimessage.state.ParseState;
import com.zfettostudios.zfuctone.formatting.minimessage.state.StyleState;
import com.zfettostudios.zfuctone.model.value.text.ClickEvent;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.model.value.text.ComponentContent;
import com.zfettostudios.zfuctone.model.value.text.HoverEvent;

import java.util.ArrayList;
import java.util.List;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@UtilityClass
public class MiniMessageParser {
    public @NonNull Component parse(@NonNull String input) {
        requireNonNull(input, "input");
        if (input.isEmpty()) return Component.empty();

        if (input.indexOf('<') == -1 && input.indexOf('\\') == -1) return Component.build(input);

        ParseState state = new ParseState(input.length());
        StringBuilder buffer = state.getBuffer();
        int length = input.length();
        int textStart = 0;
        boolean modified = false;
        int i = 0;

        while (i < length) {
            char c = input.charAt(i);

            if (c == '\\' && i + 1 < length) {
                char next = input.charAt(i + 1);
                if (next == '<' || next == '\\') {
                    if (textStart < i) buffer.append(input, textStart, i);
                    buffer.append(next);
                    i += 2;
                    textStart = i;
                    modified = true;
                    continue;
                }
            }

            if (c == '<') {
                int close = findTagClose(input, i + 1, length);
                if (close != -1) {
                    if (textStart < i) buffer.append(input, textStart, i);
                    if (handleTag(input, i + 1, close, state)) {
                        i = close + 1;
                        textStart = i;
                        modified = true;
                        continue;
                    }
                    buffer.append(input, i, close + 1);
                    i = close + 1;
                    textStart = i;
                    continue;
                }
            }

            i++;
        }

        if (!modified) return Component.build(input);

        if (textStart < length) buffer.append(input, textStart, length);
        state.flushBuffer();

        List<Component> children = state.getChildren();
        if (children.isEmpty()) return Component.empty();
        if (children.size() == 1) return children.getFirst();
        return Component.builder().children(children).build();
    }

    public @NonNull Component buildComponent(@NonNull String text, TextColor color, StyleState style) {
        if (color == null && style.isPlain()) return Component.build(text);

        Component.Builder builder = Component.builder().text(text);
        applyStyle(builder, color, style);
        return builder.build();
    }

    public @NonNull Component buildContentComponent(@NonNull ComponentContent content, StyleState style) {
        Component.Builder builder = Component.builder().content(content);
        applyStyle(builder, style.color, style);
        return builder.build();
    }

    private void applyStyle(Component.Builder builder, TextColor color, StyleState style) {
        if (color != null) builder.color(color);
        if (style.decorations != 0) {
            for (int i = 0; i < TextDecoration.VALUES.size(); i++) {
                if ((style.decorations & (1 << i)) != 0) builder.decoration(TextDecoration.VALUES.get(i));
            }
        }
        if (style.clickEvent != null) builder.clickEvent(style.clickEvent);
        if (style.hoverEvent != null) builder.hoverEvent(style.hoverEvent);
        if (style.insertion != null) builder.insertion(style.insertion);
        if (style.font != null) builder.font(style.font);
        if (style.shadowColor != null) builder.shadowColor(style.shadowColor);
    }

    private int findTagClose(String input, int start, int len) {
        char quote = 0;

        for (int i = start; i < len; i++) {
            char c = input.charAt(i);
            if (quote != 0) {
                if (c == '\\' && i + 1 < len) i++;
                else if (c == quote) quote = 0;
            }
            else {
                if (c == '"' || c == '\'') quote = c;
                else if (c == '>') return i;
                else if (c == '<') return -1;
            }
        }

        return -1;
    }

    private boolean handleTag(String input, int start, int end, ParseState state) {
        if (start >= end) return false;

        char first = input.charAt(start);

        if (first == '/') {
            int key = MiniMessageTag.resolveCloseKey(input, start + 1, end);
            if (key == MiniMessageTag.KEY_NONE) return false;

            state.flushBuffer();

            if (key == -1) state.popTop();
            else state.popMatching(key);

            return true;
        }

        if (first == '!') {
            int ns = MiniMessageTag.trimStart(input, start + 1, end);
            int ne = MiniMessageTag.trimEnd(input, ns, end);
            TextDecoration dec = MiniMessageTag.resolveDecoration(input, ns, ne);
            if (dec == null) return false;

            state.flushBuffer();
            StyleState next = state.pushCopy(MiniMessageTag.decorationKey(dec));
            next.decorations &= ~MiniMessageColors.decorationBit(dec);
            return true;
        }

        if (first == '#') {
            TextColor hexColor = MiniMessageColors.parseHexColor(input, start, end);
            return applyColor(state, hexColor);
        }

        int argCount = splitTagParts(input, start, end, state);
        int nameStart = MiniMessageTag.trimStart(input, state.getArgBounds()[0], state.getArgBounds()[1]);
        int nameEnd = MiniMessageTag.trimEnd(input, nameStart, state.getArgBounds()[1]);
        if (nameStart >= nameEnd) return false;

        if (MiniMessageTag.isResetName(input, nameStart, nameEnd)) {
            state.flushBuffer();
            state.resetStyle();
            return true;
        }
        if (MiniMessageTag.isNewlineName(input, nameStart, nameEnd)) {
            state.getBuffer().append('\n');
            return true;
        }

        if (argCount >= 2 && MiniMessageTag.isColorWrapperName(input, nameStart, nameEnd)) {
            TextColor color = MiniMessageColors.parseColor(input, state.getArgBounds()[2], state.getArgBounds()[3]);
            return applyColor(state, color);
        }

        if (MiniMessageTag.isGradientName(input, nameStart, nameEnd)) {
            return applyGradient(input, argCount, state);
        }

        if (MiniMessageTag.isTransitionName(input, nameStart, nameEnd)) {
            return applyTransition(input, argCount, state);
        }

        if (MiniMessageTag.isPrideName(input, nameStart, nameEnd)) {
            return applyPride(input, argCount, state);
        }

        if (MiniMessageTag.isRainbowName(input, nameStart, nameEnd)) {
            return applyRainbow(input, argCount, state);
        }

        if (MiniMessageTag.isClickName(input, nameStart, nameEnd)) {
            return applyClick(input, argCount, state);
        }

        if (MiniMessageTag.isHoverName(input, nameStart, nameEnd)) {
            return applyHover(input, argCount, state);
        }

        if (MiniMessageTag.isInsertionName(input, nameStart, nameEnd)) {
            return applyInsertion(input, argCount, state);
        }

        if (MiniMessageTag.isFontName(input, nameStart, nameEnd)) {
            return applyFont(input, argCount, state);
        }

        if (MiniMessageTag.isShadowName(input, nameStart, nameEnd)) {
            return applyShadow(input, argCount, state);
        }

        if (MiniMessageTag.isKeybindName(input, nameStart, nameEnd)) {
            return applyKeybind(input, argCount, state);
        }

        if (MiniMessageTag.isTranslatableName(input, nameStart, nameEnd)) {
            return applyTranslatable(input, argCount, state);
        }

        if (MiniMessageTag.isScoreName(input, nameStart, nameEnd)) {
            return applyScore(input, argCount, state);
        }

        if (MiniMessageTag.isSelectorName(input, nameStart, nameEnd)) {
            return applySelector(input, argCount, state);
        }

        if (MiniMessageTag.isNbtName(input, nameStart, nameEnd)) {
            return applyNbt(input, argCount, state);
        }

        TextDecoration dec = MiniMessageTag.resolveDecoration(input, nameStart, nameEnd);
        if (dec != null) {
            boolean enabled = true;
            if (argCount >= 2) {
                int as = MiniMessageTag.trimStart(input, state.getArgBounds()[2], state.getArgBounds()[3]);
                int ae = MiniMessageTag.trimEnd(input, as, state.getArgBounds()[3]);
                if (MiniMessageTag.equalsIgnoreCaseSlice(input, as, ae, "false")) enabled = false;
                else if (!MiniMessageTag.equalsIgnoreCaseSlice(input, as, ae, "true")) return false;
            }

            state.flushBuffer();
            StyleState next = state.pushCopy(MiniMessageTag.decorationKey(dec));
            int bit = MiniMessageColors.decorationBit(dec);
            if (enabled) next.decorations |= bit;
            else next.decorations &= ~bit;
            return true;
        }

        if (argCount == 1) {
            return applyColor(state, MiniMessageColors.parseNamed(input, nameStart, nameEnd));
        }

        return false;
    }

    private boolean applyColor(ParseState state, TextColor color) {
        if (color == null) return false;

        state.flushBuffer();
        StyleState next = state.pushCopy(MiniMessageTag.KEY_COLOR);
        next.color = color;
        next.gradient.clear();
        next.rainbow.clear();

        return true;
    }

    private boolean applyClick(String input, int argCount, ParseState state) {
        if (argCount < 3) return false;
        int[] b = state.getArgBounds();
        ClickEvent.Action action = MiniMessageTag.resolveClickAction(input, b[2], b[3]);
        if (action == null) return false;

        String value = unescapeSlice(input, b[4], b[5]);
        state.flushBuffer();
        StyleState next = state.pushCopy(MiniMessageTag.KEY_CLICK);
        next.clickEvent = new ClickEvent(action, value);
        return true;
    }

    private boolean applyHover(String input, int argCount, ParseState state) {
        if (argCount < 3) return false;
        int[] b = state.getArgBounds();
        HoverEvent.Action action = MiniMessageTag.resolveHoverAction(input, b[2], b[3]);
        if (action == null) return false;

        HoverEvent event = switch (action) {
            case SHOW_TEXT -> HoverEvent.showText(parse(unescapeSlice(input, b[4], b[5])));
            case SHOW_ITEM -> HoverEvent.showItem(unescapeSlice(input, b[4], b[5]));
            case SHOW_ENTITY -> {
                if (argCount < 4) yield null;
                Component name = argCount >= 5 ? parse(unescapeSlice(input, b[8], b[9])) : null;
                yield HoverEvent.showEntity(unescapeSlice(input, b[4], b[5]), unescapeSlice(input, b[6], b[7]), name);
            }
        };
        if (event == null) return false;

        state.flushBuffer();
        StyleState next = state.pushCopy(MiniMessageTag.KEY_HOVER);
        next.hoverEvent = event;
        return true;
    }

    private boolean applyInsertion(String input, int argCount, ParseState state) {
        if (argCount < 2) return false;
        int[] b = state.getArgBounds();
        state.flushBuffer();
        StyleState next = state.pushCopy(MiniMessageTag.KEY_INSERTION);
        next.insertion = unescapeSlice(input, b[2], b[3]);
        return true;
    }

    private boolean applyFont(String input, int argCount, ParseState state) {
        if (argCount < 2) return false;
        int[] b = state.getArgBounds();
        String font = unescapeSlice(input, b[2], b[3]);
        if (font.isEmpty()) return false;

        state.flushBuffer();
        StyleState next = state.pushCopy(MiniMessageTag.KEY_FONT);
        next.font = font;
        return true;
    }

    private boolean applyShadow(String input, int argCount, ParseState state) {
        if (argCount < 2) return false;
        int[] b = state.getArgBounds();
        int as = MiniMessageTag.trimStart(input, b[2], b[3]);
        int ae = MiniMessageTag.trimEnd(input, as, b[3]);
        if (as >= ae) return false;

        Integer argb;
        if (MiniMessageTag.equalsIgnoreCaseSlice(input, as, ae, "none")) {
            argb = 0;
        } else {
            int hex = MiniMessageColors.parseHexValue(input, as, ae);
            if (hex >= 0) {
                argb = 0xFF000000 | hex;
            } else {
                argb = parseArgbHex(input, as, ae);
            }
        }
        if (argb == null) return false;

        state.flushBuffer();
        StyleState next = state.pushCopy(MiniMessageTag.KEY_SHADOW);
        next.shadowColor = argb;
        return true;
    }

    private Integer parseArgbHex(String input, int start, int end) {
        if (input.charAt(start) != '#' || end - start != 9) return null;
        int rgb = 0;
        for (int i = 1; i <= 6; i++) {
            int d = Character.digit(input.charAt(start + i), 16);
            if (d < 0) return null;
            rgb = (rgb << 4) | d;
        }
        int alpha = 0;
        for (int i = 7; i <= 8; i++) {
            int d = Character.digit(input.charAt(start + i), 16);
            if (d < 0) return null;
            alpha = (alpha << 4) | d;
        }
        return (alpha << 24) | rgb;
    }

    private boolean applyKeybind(String input, int argCount, ParseState state) {
        if (argCount < 2) return false;
        int[] b = state.getArgBounds();
        String key = unescapeSlice(input, b[2], b[3]);
        if (key.isEmpty()) return false;

        state.flushContent(new ComponentContent.Keybind(key));
        return true;
    }

    private boolean applyTranslatable(String input, int argCount, ParseState state) {
        if (argCount < 2) return false;
        int[] b = state.getArgBounds();
        String key = unescapeSlice(input, b[2], b[3]);
        if (key.isEmpty()) return false;

        List<Component> args;
        if (argCount > 2) {
            args = new ArrayList<>(argCount - 2);
            for (int a = 2; a < argCount; a++) {
                int idx = a << 1;
                args.add(parse(unescapeSlice(input, b[idx], b[idx + 1])));
            }
        } else {
            args = List.of();
        }

        state.flushContent(new ComponentContent.Translatable(key, null, args));
        return true;
    }

    private boolean applyScore(String input, int argCount, ParseState state) {
        if (argCount < 3) return false;
        int[] b = state.getArgBounds();
        String name = unescapeSlice(input, b[2], b[3]);
        String objective = unescapeSlice(input, b[4], b[5]);
        if (name.isEmpty() || objective.isEmpty()) return false;

        state.flushContent(new ComponentContent.Score(name, objective));
        return true;
    }

    private boolean applySelector(String input, int argCount, ParseState state) {
        if (argCount < 2) return false;
        int[] b = state.getArgBounds();
        String pattern = unescapeSlice(input, b[2], b[3]);
        if (pattern.isEmpty()) return false;

        Component separator = argCount >= 3 ? parse(unescapeSlice(input, b[4], b[5])) : null;
        state.flushContent(new ComponentContent.Selector(pattern, separator));
        return true;
    }

    private boolean applyNbt(String input, int argCount, ParseState state) {
        if (argCount < 3) return false;
        int[] b = state.getArgBounds();
        String source = unescapeSlice(input, b[2], b[3]);
        String path = unescapeSlice(input, b[4], b[5]);
        if (source.isEmpty() || path.isEmpty()) return false;

        boolean interpret = false;
        Component separator = null;
        for (int a = 3; a < argCount; a++) {
            int idx = a << 1;
            int as = MiniMessageTag.trimStart(input, b[idx], b[idx + 1]);
            int ae = MiniMessageTag.trimEnd(input, as, b[idx + 1]);
            if (MiniMessageTag.equalsIgnoreCaseSlice(input, as, ae, "interpret")) {
                interpret = true;
            } else if (separator == null) {
                separator = parse(unescapeSlice(input, b[idx], b[idx + 1]));
            }
        }

        state.flushContent(new ComponentContent.Nbt(path, source, interpret, separator));
        return true;
    }

    private boolean applyGradient(String input, int argCount, ParseState state) {
        if (argCount < 2) return false;

        float phase = 0f;
        int stopEndArg = argCount;
        if (argCount > 2) {
            int lastIdx = (argCount - 1) << 1;
            if (MiniMessageTag.tryParseFloat(input, state.getArgBounds()[lastIdx],
                state.getArgBounds()[lastIdx + 1], state.getFloatOut())) {

                phase = state.getFloatOut()[0];
                stopEndArg = argCount - 1;
            }
        }

        int stopCount = 0;
        for (int a = 1; a < stopEndArg; a++) {
            int idx = a << 1;
            int hex = MiniMessageColors.parseHexValue(input, state.getArgBounds()[idx], state.getArgBounds()[idx + 1]);
            if (hex < 0) return false;

            state.ensureStopCapacity(stopCount);
            state.getGradStops()[stopCount++] = hex;
        }

        if (stopCount < 2) return false;

        state.flushBuffer();
        StyleState next = state.pushCopy(MiniMessageTag.KEY_GRADIENT);
        next.color = null;
        next.rainbow.clear();
        next.gradient.set(state.getGradStops(), stopCount, phase);
        return true;
    }

    private boolean applyTransition(String input, int argCount, ParseState state) {
        if (argCount < 2) return false;

        float phase = 0f;
        int stopEndArg = argCount;
        if (argCount > 2) {
            int lastIdx = (argCount - 1) << 1;
            if (MiniMessageTag.tryParseFloat(input, state.getArgBounds()[lastIdx],
                state.getArgBounds()[lastIdx + 1], state.getFloatOut())) {

                phase = state.getFloatOut()[0];
                stopEndArg = argCount - 1;
            }
        }

        int stopCount = 0;
        for (int a = 1; a < stopEndArg; a++) {
            int idx = a << 1;
            int hex = MiniMessageColors.parseHexValue(input, state.getArgBounds()[idx], state.getArgBounds()[idx + 1]);
            if (hex < 0) return false;

            state.ensureStopCapacity(stopCount);
            state.getGradStops()[stopCount++] = hex;
        }

        if (stopCount < 2) return false;

        float t = GradientEffect.wrapPhase(phase);
        int segments = stopCount - 1;
        float scaled = t * segments;
        int seg = Math.min((int) scaled, segments - 1);
        float localT = scaled - seg;
        int hex = GradientEffect.lerpColor(state.getGradStops()[seg], state.getGradStops()[seg + 1], localT);

        return applyColor(state, MiniMessageColors.resolveByHex(hex));
    }

    private boolean applyPride(String input, int argCount, ParseState state) {
        int[] stops = MiniMessageTag.PRIDE_RAINBOW;
        float phase = 0f;

        if (argCount >= 2) {
            int as = MiniMessageTag.trimStart(input, state.getArgBounds()[2], state.getArgBounds()[3]);
            int ae = MiniMessageTag.trimEnd(input, as, state.getArgBounds()[3]);

            if (MiniMessageTag.tryParseFloat(input, as, ae, state.getFloatOut())) {
                phase = state.getFloatOut()[0];
            } else {
                int[] flagStops = MiniMessageTag.resolvePrideStops(input, as, ae);
                if (flagStops == null) return false;
                stops = flagStops;

                if (argCount >= 3) {
                    int ps = MiniMessageTag.trimStart(input, state.getArgBounds()[4], state.getArgBounds()[5]);
                    int pe = MiniMessageTag.trimEnd(input, ps, state.getArgBounds()[5]);
                    if (!MiniMessageTag.tryParseFloat(input, ps, pe, state.getFloatOut())) return false;
                    phase = state.getFloatOut()[0];
                }
            }
        }

        state.flushBuffer();
        StyleState next = state.pushCopy(MiniMessageTag.KEY_GRADIENT);
        next.color = null;
        next.rainbow.clear();
        next.gradient.set(stops, stops.length, phase);
        return true;
    }

    private boolean applyRainbow(String input, int argCount, ParseState state) {
        boolean reversed = false;
        float phase = 0f;

        if (argCount >= 2) {
            int as = MiniMessageTag.trimStart(input, state.getArgBounds()[2], state.getArgBounds()[3]);
            int ae = MiniMessageTag.trimEnd(input, as, state.getArgBounds()[3]);
            if (as < ae && input.charAt(as) == '!') {
                reversed = true;
                as++;
            }
            if (as < ae) {
                if (!MiniMessageTag.tryParseFloat(input, as, ae, state.getFloatOut())) return false;
                phase = state.getFloatOut()[0];
            }
        }

        state.flushBuffer();
        StyleState next = state.pushCopy(MiniMessageTag.KEY_RAINBOW);
        next.color = null;
        next.gradient.clear();
        next.rainbow.set(reversed, phase);
        return true;
    }

    private String unescapeSlice(String input, int start, int end) {
        StringBuilder sb = null;
        for (int i = start; i < end; i++) {
            char c = input.charAt(i);
            if (c == '\\' && i + 1 < end) {
                if (sb == null) sb = new StringBuilder(end - start).append(input, start, i);
                sb.append(input.charAt(++i));
            } else if (sb != null) {
                sb.append(c);
            }
        }
        return sb != null ? sb.toString() : input.substring(start, end);
    }

    private int splitTagParts(String input, int start, int end, ParseState state) {
        int argCount = 0;
        int i = start;

        while (true) {
            int partStart;
            int partEnd;

            if (i < end && (input.charAt(i) == '"' || input.charAt(i) == '\'')) {
                char quote = input.charAt(i);
                i++;
                partStart = i;
                while (i < end && input.charAt(i) != quote) {
                    if (input.charAt(i) == '\\' && i + 1 < end) i++;
                    i++;
                }
                partEnd = i;
                if (i < end) i++;
            }
            else {
                partStart = i;
                while (i < end && input.charAt(i) != ':') i++;
                partEnd = i;
            }

            state.ensureArgCapacity(argCount);
            int idx = argCount << 1;
            state.getArgBounds()[idx] = partStart;
            state.getArgBounds()[idx + 1] = partEnd;
            argCount++;

            if (i >= end || input.charAt(i) != ':') break;
            i++;
        }

        return argCount;
    }
}
