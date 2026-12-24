package com.zfettostudios.zfuctone.model.value.text;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.formatting.format.TextColor;
import com.zfettostudios.zfuctone.formatting.format.TextDecoration;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class ComponentImpl implements Component {
    private List<Component> children;
    private Set<TextDecoration> decorations;
    private TextColor color;
    private String text;
    private ClickEvent clickEvent;
    private HoverEvent hoverEvent;
    private String insertion;
    private String font;
    private Integer shadowColor;
    private ComponentContent content;

    public ComponentImpl(@NonNull String text) {
        this.children = List.of();
        this.decorations = Set.of();
        this.color = TextColor.WHITE;
        this.text = requireNonNull(text, "text");
    }

    public ComponentImpl(
        List<Component> children,
        Set<TextDecoration> decorations,
        TextColor color,
        String text,
        ClickEvent clickEvent,
        HoverEvent hoverEvent,
        String insertion,
        String font,
        Integer shadowColor,
        ComponentContent content
    ) {
        this.children = children != null && !children.isEmpty() ? List.copyOf(children) : List.of();
        this.decorations = decorations != null && !decorations.isEmpty()
            ? Collections.unmodifiableSet(EnumSet.copyOf(decorations))
            : Set.of();
        this.color = color != null ? color : TextColor.WHITE;
        this.text = text != null ? text : "";
        this.clickEvent = clickEvent;
        this.hoverEvent = hoverEvent;
        this.insertion = insertion;
        this.font = font;
        this.shadowColor = shadowColor;
        this.content = content;
    }

    @Override
    public @NonNull List<Component> children() {
        return children;
    }

    @Override
    public @NonNull Set<TextDecoration> decorations() {
        return decorations;
    }

    @Override
    public @NonNull TextColor color() {
        return color;
    }

    @Override
    public @NonNull String text() {
        return text;
    }

    @Override
    public ClickEvent clickEvent() {
        return clickEvent;
    }

    @Override
    public HoverEvent hoverEvent() {
        return hoverEvent;
    }

    @Override
    public String insertion() {
        return insertion;
    }

    @Override
    public String font() {
        return font;
    }

    @Override
    public Integer shadowColor() {
        return shadowColor;
    }

    @Override
    public ComponentContent content() {
        return content;
    }

    @Override
    public @NonNull Component children(@NonNull Collection<Component> children) {
        requireNonNull(children, "children");
        this.children = children.isEmpty() ? List.of() : List.copyOf(children);
        return this;
    }

    @Override
    public @NonNull Component decorations(@NonNull Collection<TextDecoration> decorations) {
        requireNonNull(decorations, "decorations");
        this.decorations = decorations.isEmpty() ? Set.of() : Collections.unmodifiableSet(EnumSet.copyOf(decorations));
        return this;
    }

    @Override
    public @NonNull Component children(@NonNull Component... children) {
        requireNonNull(children, "children");
        this.children = children.length == 0 ? List.of() : List.of(children);
        return this;
    }

    @Override
    public @NonNull Component decorations(@NonNull TextDecoration... decorations) {
        requireNonNull(decorations, "decorations");
        if (decorations.length == 0) {
            this.decorations = Set.of();
        } else {
            EnumSet<TextDecoration> set = EnumSet.noneOf(TextDecoration.class);
            Collections.addAll(set, decorations);
            this.decorations = Collections.unmodifiableSet(set);
        }
        return this;
    }

    @Override
    public @NonNull Component color(@NonNull TextColor color) {
        this.color = requireNonNull(color, "color");
        return this;
    }

    @Override
    public @NonNull Component text(@NonNull String text) {
        this.text = requireNonNull(text, "text");
        return this;
    }

    @Override
    public @NonNull Component clickEvent(ClickEvent clickEvent) {
        this.clickEvent = clickEvent;
        return this;
    }

    @Override
    public @NonNull Component hoverEvent(HoverEvent hoverEvent) {
        this.hoverEvent = hoverEvent;
        return this;
    }

    @Override
    public @NonNull Component insertion(String insertion) {
        this.insertion = insertion;
        return this;
    }

    @Override
    public @NonNull Component font(String font) {
        this.font = font;
        return this;
    }

    @Override
    public @NonNull Component shadowColor(Integer shadowColor) {
        this.shadowColor = shadowColor;
        return this;
    }

    @Override
    public @NonNull Component content(ComponentContent content) {
        this.content = content;
        return this;
    }

    @Override
    public @NonNull Component append(@NonNull Component component) {
        requireNonNull(component, "component");
        if (this.children.isEmpty()) {
            this.children = List.of(component);
        } else {
            List<Component> next = new ArrayList<>(this.children.size() + 1);
            next.addAll(this.children);
            next.add(component);
            this.children = Collections.unmodifiableList(next);
        }
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComponentImpl other)) return false;
        return Objects.equals(text, other.text)
            && Objects.equals(color, other.color)
            && Objects.equals(decorations, other.decorations)
            && Objects.equals(children, other.children)
            && Objects.equals(clickEvent, other.clickEvent)
            && Objects.equals(hoverEvent, other.hoverEvent)
            && Objects.equals(insertion, other.insertion)
            && Objects.equals(font, other.font)
            && Objects.equals(shadowColor, other.shadowColor)
            && Objects.equals(content, other.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, color, decorations, children, clickEvent, hoverEvent, insertion, font, shadowColor, content);
    }

    @Override
    public String toString() {
        return "ComponentImpl{" +
            "text='" + text + '\'' +
            ", color=" + color +
            ", decorations=" + decorations +
            ", children=" + children +
            (clickEvent != null ? ", clickEvent=" + clickEvent : "") +
            (hoverEvent != null ? ", hoverEvent=" + hoverEvent : "") +
            (insertion != null ? ", insertion='" + insertion + '\'' : "") +
            (font != null ? ", font='" + font + '\'' : "") +
            (shadowColor != null ? ", shadowColor=" + shadowColor : "") +
            (content != null ? ", content=" + content : "") +
            '}';
    }

    public static class ComponentBuilder implements Component.Builder {
        private List<Component> children;
        private EnumSet<TextDecoration> decorations;
        private TextColor color;
        private String text;
        private ClickEvent clickEvent;
        private HoverEvent hoverEvent;
        private String insertion;
        private String font;
        private Integer shadowColor;
        private ComponentContent content;

        @Override
        public @NonNull Builder children(@NonNull Collection<Component> children) {
            requireNonNull(children, "children");
            this.children = children.isEmpty() ? null : new ArrayList<>(children);
            return this;
        }

        @Override
        public @NonNull Builder decorations(@NonNull Collection<TextDecoration> decorations) {
            requireNonNull(decorations, "decorations");
            this.decorations = decorations.isEmpty() ? null : EnumSet.copyOf(decorations);
            return this;
        }

        @Override
        public @NonNull Builder children(@NonNull Component... children) {
            requireNonNull(children, "children");
            if (children.length == 0) {
                this.children = null;
            } else {
                this.children = new ArrayList<>(children.length);
                Collections.addAll(this.children, children);
            }
            return this;
        }

        @Override
        public @NonNull Builder decorations(@NonNull TextDecoration... decorations) {
            requireNonNull(decorations, "decorations");
            if (decorations.length == 0) {
                this.decorations = null;
            } else {
                this.decorations = EnumSet.noneOf(TextDecoration.class);
                Collections.addAll(this.decorations, decorations);
            }
            return this;
        }

        @Override
        public @NonNull Builder color(@NonNull TextColor color) {
            this.color = requireNonNull(color, "color");
            return this;
        }

        @Override
        public @NonNull Builder text(@NonNull String text) {
            this.text = requireNonNull(text, "text");
            return this;
        }

        @Override
        public @NonNull Builder clickEvent(ClickEvent clickEvent) {
            this.clickEvent = clickEvent;
            return this;
        }

        @Override
        public @NonNull Builder hoverEvent(HoverEvent hoverEvent) {
            this.hoverEvent = hoverEvent;
            return this;
        }

        @Override
        public @NonNull Builder insertion(String insertion) {
            this.insertion = insertion;
            return this;
        }

        @Override
        public @NonNull Builder font(String font) {
            this.font = font;
            return this;
        }

        @Override
        public @NonNull Builder shadowColor(Integer shadowColor) {
            this.shadowColor = shadowColor;
            return this;
        }

        @Override
        public @NonNull Builder content(ComponentContent content) {
            this.content = content;
            return this;
        }

        @Override
        public @NonNull Builder decoration(@NonNull TextDecoration decoration) {
            requireNonNull(decoration, "decoration");
            if (this.decorations == null) this.decorations = EnumSet.noneOf(TextDecoration.class);
            this.decorations.add(decoration);
            return this;
        }

        @Override
        public @NonNull Builder child(@NonNull Component child) {
            return append(child);
        }

        @Override
        public @NonNull Builder append(@NonNull Component component) {
            requireNonNull(component, "component");
            if (this.children == null) this.children = new ArrayList<>();
            this.children.add(component);
            return this;
        }

        @Override
        public @NonNull Component build() {
            if ((children == null || children.isEmpty())
                && (decorations == null || decorations.isEmpty())
                && (color == null || color.equals(TextColor.WHITE))
                && (text == null || text.isEmpty())
                && clickEvent == null
                && hoverEvent == null
                && insertion == null
                && font == null
                && shadowColor == null
                && content == null) {
                return new ComponentImpl("");
            }
            return new ComponentImpl(
                children,
                decorations,
                color,
                text,
                clickEvent,
                hoverEvent,
                insertion,
                font,
                shadowColor,
                content
            );
        }
    }
}
