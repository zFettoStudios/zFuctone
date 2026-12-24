package com.zfettostudios.zfuctone.formatting.minimessage.state;

import com.zfettostudios.zfuctone.formatting.format.TextColor;
import com.zfettostudios.zfuctone.formatting.minimessage.MiniMessageTag;
import com.zfettostudios.zfuctone.formatting.minimessage.effect.GradientEffect;
import com.zfettostudios.zfuctone.formatting.minimessage.effect.RainbowEffect;
import com.zfettostudios.zfuctone.model.value.text.ClickEvent;
import com.zfettostudios.zfuctone.model.value.text.HoverEvent;

public final class StyleState {
    public TextColor color;
    public int decorations;
    public ClickEvent clickEvent;
    public HoverEvent hoverEvent;
    public String insertion;
    public String font;
    public Integer shadowColor;
    public final GradientEffect gradient = new GradientEffect();
    public final RainbowEffect rainbow = new RainbowEffect();
    public int tagKey;

    public void reset() {
        color = null;
        decorations = 0;
        clickEvent = null;
        hoverEvent = null;
        insertion = null;
        font = null;
        shadowColor = null;
        gradient.clear();
        rainbow.clear();
        tagKey = MiniMessageTag.KEY_NONE;
    }

    public void copyFrom(StyleState other) {
        this.color = other.color;
        this.decorations = other.decorations;
        this.clickEvent = other.clickEvent;
        this.hoverEvent = other.hoverEvent;
        this.insertion = other.insertion;
        this.font = other.font;
        this.shadowColor = other.shadowColor;
        this.gradient.copyFrom(other.gradient);
        this.rainbow.copyFrom(other.rainbow);
        this.tagKey = other.tagKey;
    }

    public boolean isPlain() {
        return color == null
            && decorations == 0
            && clickEvent == null
            && hoverEvent == null
            && insertion == null
            && font == null
            && shadowColor == null;
    }
}
