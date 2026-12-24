package com.zfettostudios.zfuctone.formatting.minimessage.effect;

import lombok.Getter;

import com.zfettostudios.zfuctone.formatting.format.TextColor;
import com.zfettostudios.zfuctone.formatting.minimessage.MiniMessageColors;
import com.zfettostudios.zfuctone.formatting.minimessage.MiniMessageParser;
import com.zfettostudios.zfuctone.formatting.minimessage.state.StyleState;
import com.zfettostudios.zfuctone.model.value.text.Component;

import java.util.List;

public class RainbowEffect {
    @Getter
    private boolean active;
    private boolean reversed;
    private float phase;

    public void copyFrom(RainbowEffect other) {
        if (other == null || !other.active) {
            clear();
            return;
        }
        this.active = true;
        this.reversed = other.reversed;
        this.phase = other.phase;
    }

    public void set(boolean reversed, float phase) {
        this.active = true;
        this.reversed = reversed;
        this.phase = phase;
    }

    public void clear() {
        active = false;
        reversed = false;
        phase = 0f;
    }

    public void appendText(String text, StyleState style, List<Component> out) {
        int len = text.length();
        int totalCodePoints = text.codePointCount(0, len);
        if (totalCodePoints == 0) return;

        int i = 0;
        int cpIdx = 0;

        while (i < len) {
            int cp = text.codePointAt(i);
            int charCount = Character.charCount(cp);

            float progress = totalCodePoints == 1 ? 0f : (float) cpIdx / totalCodePoints;
            if (reversed) progress = 1f - progress;
            float hue = GradientEffect.wrapPhase(progress + phase);

            int hex = hsvToRgb(hue);
            String slice = MiniMessageColors.sliceCodePoint(text, i, cp, charCount);
            out.add(MiniMessageParser.buildComponent(slice, MiniMessageColors.resolveByHex(hex), style));

            i += charCount;
            cpIdx++;
        }
    }

    private static int hsvToRgb(float h) {
        float hue6 = h * 6f;
        int sector = (int) hue6;
        if (sector >= 6) sector = 5;
        float f = hue6 - sector;
        float q = 1f - f;

        float r, g, b;
        switch (sector) {
            case 0 -> { r = 1f; g = f;  b = 0f; }
            case 1 -> { r = q;  g = 1f; b = 0f; }
            case 2 -> { r = 0f; g = 1f; b = f;  }
            case 3 -> { r = 0f; g = q;  b = 1f; }
            case 4 -> { r = f;  g = 0f; b = 1f; }
            default -> { r = 1f; g = 0f; b = q; }
        }
        return TextColor.toHexFrom(Math.round(r * 255f), Math.round(g * 255f), Math.round(b * 255f));
    }
}
