package com.zfettostudios.zfuctone.model.value.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;
import com.zfettostudios.zfuctone.model.constant.EmptyConstant;
import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommands;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;

import java.util.List;

@Builder
@Getter
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class CommandValue {
    private @Nullable List<CommandValue> values;
    private boolean enable;
    private String[] aliases;
    private boolean displayInTab;
    private ListOrString description;
    private PermissionCommand permission;
    private Actions actions;
    private SubCommands subCommands;

    public static @NonNull CommandValue empty() {
        return new CommandValue(null, false, EmptyConstant.ARRAY_STRING, false,
            ListOrString.empty(), PermissionCommand.empty(), Actions.empty(), SubCommands.empty());
    }

    public static class CommandValueBuilder {
        public @NonNull CommandValue build() {
            if (aliases == null) aliases = EmptyConstant.ARRAY_STRING;
            if (description == null) description = ListOrString.empty();
            if (permission == null) permission = PermissionCommand.empty();
            if (actions == null) actions = Actions.empty();
            if (subCommands == null) subCommands = SubCommands.empty();

            return new CommandValue(values, enable, aliases, displayInTab, description,
                permission, actions, subCommands);
        }
    }
}
