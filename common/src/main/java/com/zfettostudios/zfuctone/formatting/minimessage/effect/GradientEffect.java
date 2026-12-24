package com.zfettostudios.zfuctone.formatting.minimessage.effect;

import com.zfettostudios.zfuctone.formatting.format.TextColor;
import com.zfettostudios.zfuctone.formatting.minimessage.MiniMessageColors;
import com.zfettostudios.zfuctone.formatting.minimessage.MiniMessageParser;
import com.zfettostudios.zfuctone.formatting.minimessage.state.StyleState;
import com.zfettostudios.zfuctone.model.value.text.Component;

import java.util.List;

public class GradientEffect {
    private static final int[] EMPTY_STOPS = new int[0];
    private static final int DEFAULT_CAPACITY = 8;

    private int[] stops = EMPTY_STOPS;
    private int count;
    private float phase;

    public void copyFrom(GradientEffect other) {
        if (other == null || other.count == 0) {
            count = 0;
            phase = 0f;
            return;
        }
        ensureCapacity(other.count);
        System.arraycopy(other.stops, 0, stops, 0, other.count);
        count = other.count;
        phase = other.phase;
    }

    public void set(int[] newStops, int newCount, float newPhase) {
        ensureCapacity(newCount);
        System.arraycopy(newStops, 0, stops, 0, newCount);
        count = newCount;
        phase = newPhase;
    }

    public boolean isActive() {
        return count >= 2;
    }

    public void clear() {
        count = 0;
        phase = 0f;
    }

    public void appendText(String text, StyleState style, List<Component> out) {
        int len = text.length();
        int totalCodePoints = text.codePointCount(0, len);
        if (totalCodePoints == 0) return;

        int segments = count - 1;
        int i = 0;
        int cpIdx = 0;

        while (i < len) {
            int cp = text.codePointAt(i);
            int charCount = Character.charCount(cp);

            float t = totalCodePoints == 1 ? 0f : (float) cpIdx / (totalCodePoints - 1);
            t = wrapPhase(t + phase);

            float scaled = t * segments;
            int seg = Math.min((int) scaled, segments - 1);
            float localT = scaled - seg;

            int hex = lerpColor(stops[seg], stops[seg + 1], localT);
            String slice = MiniMessageColors.sliceCodePoint(text, i, cp, charCount);
            out.add(MiniMessageParser.buildComponent(slice, MiniMessageColors.resolveByHex(hex), style));

            i += charCount;
            cpIdx++;
        }
    }

    public static float wrapPhase(float v) {
        float r = v % 1.0f;
        return r < 0f ? r + 1.0f : r;
    }

    public static int lerpColor(int a, int b, float t) {
        int ar = (a >> 16) & 0xFF;
        int ag = (a >> 8) & 0xFF;
        int ab = a & 0xFF;
        int r = Math.round(ar + (((b >> 16) & 0xFF) - ar) * t);
        int g = Math.round(ag + (((b >> 8) & 0xFF) - ag) * t);
        int bl = Math.round(ab + ((b & 0xFF) - ab) * t);
        return TextColor.toHexFrom(r, g, bl);
    }

    private void ensureCapacity(int needed) {
        if (stops.length < needed) {
            int base = stops.length == 0 ? DEFAULT_CAPACITY : stops.length << 1;
            stops = new int[Math.max(needed, base)];
        }
    }
}
