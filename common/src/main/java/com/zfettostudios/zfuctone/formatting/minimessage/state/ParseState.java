package com.zfettostudios.zfuctone.formatting.minimessage.state;

import lombok.Getter;

import com.zfettostudios.zfuctone.formatting.minimessage.MiniMessageParser;
import com.zfettostudios.zfuctone.formatting.minimessage.MiniMessageTag;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.model.value.text.ComponentContent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
public class ParseState {
    private final StringBuilder buffer;
    private final List<Component> children = new ArrayList<>(4);
    private final List<StyleState> stack = new ArrayList<>(8);
    private int[] argBounds = new int[16];
    private int[] gradStops = new int[8];
    private final float[] floatOut = new float[1];

    public ParseState(int inputLength) {
        this.buffer = new StringBuilder(Math.min(inputLength, 256));
        this.stack.add(new StyleState());
    }

    public StyleState current() {
        return stack.getLast();
    }

    public StyleState pushCopy(int tagKey) {
        StyleState next = new StyleState();

        next.copyFrom(current());
        next.tagKey = tagKey;
        stack.add(next);

        return next;
    }

    public void resetStyle() {
        StyleState root = stack.getFirst();

        root.reset();
        stack.clear();
        stack.add(root);
    }

    public void popTop() {
        if (stack.size() > 1) stack.removeLast();
    }

    public void popMatching(int tagKey) {
        int depth = stack.size() - 1;
        if (depth == 0) return;

        for (int i = depth; i >= 1; i--) {
            if (stack.get(i).tagKey != tagKey) continue;

            StyleState fallback = stack.get(i - 1);
            boolean overridden = false;

            if (tagKey >= MiniMessageTag.KEY_DEC_BASE) {
                int bit = 1 << (tagKey - MiniMessageTag.KEY_DEC_BASE);
                int fallbackBit = fallback.decorations & bit;
                for (int j = i + 1; j <= depth; j++) {
                    StyleState next = stack.get(j);
                    if (next.tagKey == tagKey) overridden = true;
                    if (!overridden) next.decorations = (next.decorations & ~bit) | fallbackBit;
                }
            }
            else if (isColorLike(tagKey)) {
                for (int j = i + 1; j <= depth; j++) {
                    StyleState next = stack.get(j);
                    if (isColorLike(next.tagKey)) overridden = true;
                    if (!overridden) {
                        next.color = fallback.color;
                        next.gradient.copyFrom(fallback.gradient);
                        next.rainbow.copyFrom(fallback.rainbow);
                    }
                }
            }
            else {
                for (int j = i + 1; j <= depth; j++) {
                    StyleState next = stack.get(j);
                    if (next.tagKey == tagKey) overridden = true;
                    if (!overridden) restoreAttribute(next, fallback, tagKey);
                }
            }

            stack.remove(i);
            return;
        }
    }

    private void restoreAttribute(StyleState target, StyleState fallback, int tagKey) {
        switch (tagKey) {
            case MiniMessageTag.KEY_CLICK -> target.clickEvent = fallback.clickEvent;
            case MiniMessageTag.KEY_HOVER -> target.hoverEvent = fallback.hoverEvent;
            case MiniMessageTag.KEY_INSERTION -> target.insertion = fallback.insertion;
            case MiniMessageTag.KEY_FONT -> target.font = fallback.font;
            case MiniMessageTag.KEY_SHADOW -> target.shadowColor = fallback.shadowColor;
            default -> {}
        }
    }

    private boolean isColorLike(int tagKey) {
        return tagKey == MiniMessageTag.KEY_COLOR
            || tagKey == MiniMessageTag.KEY_GRADIENT
            || tagKey == MiniMessageTag.KEY_RAINBOW;
    }

    public void ensureArgCapacity(int argIndex) {
        int needed = (argIndex << 1) + 2;
        if (needed > argBounds.length)
            argBounds = Arrays.copyOf(argBounds, Math.max(needed, argBounds.length << 1));
    }

    public void ensureStopCapacity(int stopIndex) {
        if (stopIndex >= gradStops.length)
            gradStops = Arrays.copyOf(gradStops, Math.max(stopIndex + 1, gradStops.length << 1));
    }

    public void flushBuffer() {
        if (buffer.isEmpty()) return;

        String text = buffer.toString();
        buffer.setLength(0);

        StyleState style = current();
        if (style.gradient.isActive()) style.gradient.appendText(text, style, children);
        else if (style.rainbow.isActive()) style.rainbow.appendText(text, style, children);
        else children.add(MiniMessageParser.buildComponent(text, style.color, style));
    }

    public void flushContent(ComponentContent content) {
        flushBuffer();
        children.add(MiniMessageParser.buildContentComponent(content, current()));
    }
}
