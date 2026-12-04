package com.zfettostudios.zfuctone.model.value.destination;

public record Times(long fadeIn, long stay, long fadeOut) {
    public static final Times DEFAULT = new Times();

    public Times(long stay) {
        this(0, stay, 0);
    }

    public Times() {
        this(0, 20, 0);
    }
}
