package com.zfettostudios.zfuctone.model.value.command.sub;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.command.PermissionCommand;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.text.ValueString;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor(onConstructor_ = @NonNull)
public class SubCommand {
    private boolean enable;
    private boolean isInput;
    private InputType inputType;
    private Range range;
    private ValueString aliases;
    private boolean displayInTab;
    private ValueString description;
    private PermissionCommand permission;
    private Actions actions;
    private SubCommands subCommands;

    public static @NonNull Builder builder() {
        return new Builder();
    }

    public static @NonNull SubCommand empty() {
        return new SubCommand(false, false, InputType.STRING, Range.empty(), ValueString.build(),
            false, ValueString.build(), PermissionCommand.empty(), Actions.empty(), SubCommands.empty());
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = true)
    public static class Builder {
        private boolean enable;
        private boolean isInput;
        private InputType inputType;
        private Range range;
        private ValueString aliases;
        private boolean displayInTab;
        private ValueString description;
        private PermissionCommand permission;
        private Actions actions;
        private SubCommands subCommands;

        public @NonNull SubCommand build() {
            if (inputType == null) inputType = InputType.STRING;
            if (range == null) range = Range.builder().build();
            if (aliases == null) aliases = ValueString.build();
            if (description == null) description = ValueString.build();
            if (permission == null) permission = PermissionCommand.builder().build();
            if (actions == null) actions = Actions.builder().build();
            if (subCommands == null) subCommands = SubCommands.builder().build();

            return new SubCommand(enable, isInput, inputType, range, aliases,
                displayInTab, description, permission, actions, subCommands);
        }
    }

    public enum InputType {
        STRING,
        STRING_LINE,
        INTEGER,
        DOUBLE,
        LONG,
        FLOAT,
        BOOLEAN,
        PLAYER,
        WORLD,
        UUID
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = true)
    @AllArgsConstructor(onConstructor_ = @NonNull)
    public static class Range {
        private boolean enable;
        private Number min;
        private Number max;

        public static @NonNull Builder builder() {
            return new Builder();
        }

        public static @NonNull Range empty() {
            return new Range(false, 0, 0);
        }

        @Getter(onMethod_ = @NonNull)
        @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
        @Accessors(fluent = true)
        public static class Builder {
            private boolean enable;
            private Number min;
            private Number max;

            public @NonNull Range build() {
                if (min == null) min = 0;
                if (max == null) max = 0;

                return new Range(enable, min, max);
            }
        }
    }
}
