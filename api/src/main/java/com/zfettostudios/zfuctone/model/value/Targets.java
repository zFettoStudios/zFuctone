package com.zfettostudios.zfuctone.model.value;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.condition.Condition;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class Targets {
    private ListOrString values;
    private boolean addConsole;
    private boolean addServerPlayers;
    private boolean addProxyPlayers;
    private Condition condition;

    public static @NonNull Targets empty() {
        return new Targets(ListOrString.empty(), false, false, false,
            Condition.empty());
    }

    public static class TargetsBuilder {
        public @NonNull Targets build() {
            if (values == null) values = ListOrString.empty();
            if (condition == null) condition = Condition.empty();

            return new Targets(values, addConsole, addServerPlayers, addProxyPlayers, condition);
        }
    }
}
