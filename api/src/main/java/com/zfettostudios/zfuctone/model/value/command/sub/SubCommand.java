package com.zfettostudios.zfuctone.model.value.command.sub;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.command.PermissionCommand;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class SubCommand {
    private boolean enable;
    private boolean isInput;
    private InputType inputType;
    private Range range;
    private ListOrString aliases;
    private boolean displayInTab;
    private ListOrString description;
    private PermissionCommand permission;
    private Actions actions;
    private SubCommands subCommands;

    public static @NonNull SubCommand empty() {
        return new SubCommand(false, false, InputType.STRING, Range.empty(), ListOrString.empty(),
            false, ListOrString.empty(), PermissionCommand.empty(), Actions.empty(), SubCommands.empty());
    }

    public static class SubCommandBuilder {
        public @NonNull SubCommand build() {
            if (inputType == null) inputType = InputType.STRING;
            if (range == null) range = Range.empty();
            if (aliases == null) aliases = ListOrString.empty();
            if (description == null) description = ListOrString.empty();
            if (permission == null) permission = PermissionCommand.empty();
            if (actions == null) actions = Actions.empty();
            if (subCommands == null) subCommands = SubCommands.empty();

            return new SubCommand(enable, isInput, inputType, range, aliases,
                displayInTab, description, permission, actions, subCommands);
        }

        public boolean isInput() {
            return isInput;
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

    @Builder
    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = true)
    @AllArgsConstructor
    public static class Range {
        private boolean enable;
        private Number min;
        private Number max;

        public static @NonNull Range empty() {
            return new Range(false, 0, 0);
        }

        public static class RangeBuilder {
            public @NonNull Range build() {
                if (min == null) min = 0;
                if (max == null) max = 0;

                return new Range(enable, min, max);
            }
        }
    }
}
