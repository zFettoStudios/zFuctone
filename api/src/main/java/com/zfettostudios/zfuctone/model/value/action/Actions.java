package com.zfettostudios.zfuctone.model.value.action;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class Actions {
    private boolean enable;
    private final List<Action> values;

    public static @NonNull Actions empty() {
        return new Actions(false, new CopyOnWriteArrayList<>());
    }

    public static class ActionsBuilder {
        public @NonNull Actions build() {
            if (values == null) values = new CopyOnWriteArrayList<>();

            return new Actions(enable, values);
        }
    }
}
