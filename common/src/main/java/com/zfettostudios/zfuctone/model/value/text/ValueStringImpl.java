package com.zfettostudios.zfuctone.model.value.text;

import lombok.Getter;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.List;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@Getter
public class ValueStringImpl implements ValueString {
    private String string;
    private List<String> list;

    public ValueStringImpl() {
    }

    public ValueStringImpl(String string) {
        this.string = string;
    }

    public ValueStringImpl(List<String> list) {
        this.list = list;
    }

    @Override
    public @NonNull String setString(@NonNull String input) {
        this.list = null;

        return this.string = requireNonNull(input, "input");
    }

    @Override
    public @NonNull List<String> setList(@NonNull List<String> list) {
        this.string = null;

        return this.list = requireNonNull(list);
    }

    @Override
    public boolean isList() {
        return list != null;
    }

    @Override
    public boolean isString() {
        return string != null;
    }

    @Override
    public @Nullable List<String> getList() {
        return list;
    }

    @Override
    public @Nullable String getString() {
        return string;
    }

    @Override
    public @NonNull List<String> asList() {
        if (list != null) return list;
        return string == null ? List.of() : List.of(string);
    }

    @Override
    public @NonNull ValueString set(@NonNull ValueString valueString) {
        requireNonNull(valueString, "valueString");

        this.string = valueString.getString();
        this.list = valueString.getList();

        return this;
    }

    @Override
    public @NonNull String asString() {
        if (string != null) return string;
        if (list == null) return "";

        StringBuilder sb = new StringBuilder();
        for (String element : list) if (element != null) sb.append(element);

        return sb.toString();
    }
}