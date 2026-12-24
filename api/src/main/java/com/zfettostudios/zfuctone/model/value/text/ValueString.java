package com.zfettostudios.zfuctone.model.value.text;

import lombok.Getter;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.util.Utils;

import java.util.Arrays;
import java.util.List;

public class ValueString {
    @Getter(onMethod_ = @NonNull)
    private List<String> list;
    private String string;

    public ValueString(@NonNull List<String> list) {
        Utils.requireNonNull(list, "list");

        this.list = list;
        setString();
    }

    public ValueString(@NonNull String... strings) {
        Utils.requireNonNull(strings, "strings");

        this.list = Arrays.asList(strings);
        setString();
    }

    public @NonNull String get() {
        return string;
    }

    public @NonNull ValueString set(@NonNull List<String> list) {
        Utils.requireNonNull(list, "list");

        this.list = list;
        setString();

        return this;
    }

    public @NonNull ValueString set(@NonNull String... strings) {
        Utils.requireNonNull(strings, "strings");

        this.list = Arrays.asList(strings);
        setString();

        return this;
    }

    private void setString() {
        if (list.isEmpty()) this.string = "";
        this.string = String.join("", list);
    }

    public boolean isEmpty() {
        if (list.isEmpty() && !string.isEmpty()) string = "";

        return list.isEmpty();
    }
}