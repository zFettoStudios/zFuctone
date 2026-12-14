package com.zfettostudios.zfuctone.model.file;

import com.zfettostudios.zfuctone.model.value.Range;
import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.action.SendMessageAction;
import com.zfettostudios.zfuctone.model.value.command.CommandValue;
import com.zfettostudios.zfuctone.model.config.Config;
import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.model.config.PlaceholderConfig;
import com.zfettostudios.zfuctone.model.config.localization.EnUsLocalization;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.model.config.MessageConfig;
import com.zfettostudios.zfuctone.model.config.PermissionConfig;
import com.zfettostudios.zfuctone.model.config.localization.RuRuLocalization;
import com.zfettostudios.zfuctone.model.value.command.PermissionCommand;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommands;
import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.Times;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.util.Utils;

import lombok.Getter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Getter(onMethod_ = @NonNull)
@Accessors(fluent = true)
public class FilePack {
    private final Config config = new Config();
    private final Map<String, CommandValue> commands = new ConcurrentHashMap<>();
    private final IntegrationConfig integration = new IntegrationConfig();
    private final MessageConfig message = new MessageConfig();
    private final PermissionConfig permission = new PermissionConfig();
    private final PlaceholderConfig placeholder = new PlaceholderConfig();
    private final Map<String, Localization> localizations = new ConcurrentHashMap<>();

    public FilePack() {
        localizations.put(Utils.getLocaleName(RuRuLocalization.class), new RuRuLocalization());
        localizations.put(Utils.getLocaleName(EnUsLocalization.class), new EnUsLocalization());

        commands.put("zfuctone", buildMainCommand());
    }

    private static CommandValue buildMainCommand() {
        return CommandValue.builder()
            .values(null)
            .enable(true)
            .aliases(ValueString.build("zfuctone", "zf"))
            .displayInTab(true)
            .description("main command")
            .permission(PermissionCommand.builder()
                .enable(true)
                .name("zfuctone.command.zfuctone")
                .actionsInAbsence(buildActionsInAbsence())
                .build())
            .actions(buildActions())
            .subCommands(buildSubCommands())
            .build();
    }

    private static SubCommands buildSubCommands() {
        return SubCommands.builder().build();
    }

    private static Actions buildActionsInAbsence() {
        Actions actions = Actions.builder()
            .enable(true)
            .build();

        actions.values().add(SendMessageAction.builder()
            .enable(true)
            .recipient(ValueString.build("<sender>"))
            .allPlayersIsRecipients(false)
            .consoleIsRecipient(false)
            .message(ValueString.build("<localization:command.absent_permission>"))
            .destination(ActionBar.builder()
                .times(new Times(0, 30, 0))
                .build())
            .range(Range.builder()
                .type(Range.Type.PLAYER)
                .value(null)
                .blocks(-1)
                .build())
            .build());

        return actions;
    }

    private static Actions buildActions() {
        return Actions.builder().build();
    }
}
