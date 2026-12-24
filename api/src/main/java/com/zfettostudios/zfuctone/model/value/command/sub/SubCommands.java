package com.zfettostudios.zfuctone.model.value.command.sub;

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
public class SubCommands {
    private boolean enable;
    private final List<SubCommand> values;

    public static @NonNull SubCommands empty() {
        return new SubCommands(false, new CopyOnWriteArrayList<>());
    }

    public static class SubCommandsBuilder {
        public @NonNull SubCommands build() {
            if (values == null) values = new CopyOnWriteArrayList<>();

            return new SubCommands(enable, values);
        }
    }
}
