package com.zfettostudios.zfuctone.file.deserializer;

import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.command.PermissionCommand;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommand;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommands;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class SubCommandDeserializer extends ValueDeserializer<SubCommand> {
    @Override
    public SubCommand deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() != JsonToken.START_OBJECT) {
            parser.skipChildren();
            return SubCommand.empty();
        }

        SubCommand.SubCommandBuilder builder = SubCommand.builder();
        JsonNode aliasesNode = null;

        while (parser.nextToken() != JsonToken.END_OBJECT) {
            String field = parser.currentName();
            parser.nextToken();

            switch (field) {
                case "enable" -> builder.enable(context.readValue(parser, Boolean.class));
                case "is_input" -> builder.isInput(context.readValue(parser, Boolean.class));
                case "input_type" -> builder.inputType(context.readValue(parser, SubCommand.InputType.class));
                case "range" -> builder.range(context.readValue(parser, SubCommand.Range.class));
                case "aliases" -> aliasesNode = context.readTree(parser);
                case "display_in_tab" -> builder.displayInTab(context.readValue(parser, Boolean.class));
                case "description" -> builder.description(context.readValue(parser, ListOrString.class));
                case "permission" -> builder.permission(context.readValue(parser, PermissionCommand.class));
                case "actions" -> builder.actions(context.readValue(parser, Actions.class));
                case "subcommands" -> builder.subCommands(context.readValue(parser, SubCommands.class));
                default -> parser.skipChildren();
            }
        }

        if (aliasesNode != null) builder.aliases(parseAliases(aliasesNode, context, builder.isInput()));

        return builder.build();
    }

    @Override
    public SubCommand deserialize(JsonParser parser, DeserializationContext context, SubCommand value)
        throws JacksonException {
        if (parser.currentToken() != JsonToken.START_OBJECT) {
            parser.skipChildren();
            return value;
        }

        JsonNode aliasesNode = null;

        while (parser.nextToken() != JsonToken.END_OBJECT) {
            String field = parser.currentName();
            parser.nextToken();

            switch (field) {
                case "enable" -> value.enable(context.readValue(parser, Boolean.class));
                case "is_input" -> value.isInput(context.readValue(parser, Boolean.class));
                case "input_type" -> value.inputType(context.readValue(parser, SubCommand.InputType.class));
                case "range" -> value.range(context.readValue(parser, SubCommand.Range.class));
                case "aliases" -> aliasesNode = context.readTree(parser);
                case "display_in_tab" -> value.displayInTab(context.readValue(parser, Boolean.class));
                case "description" -> value.description(context.readValue(parser, ListOrString.class));
                case "permission" -> value.permission(context.readValue(parser, PermissionCommand.class));
                case "actions" -> value.actions(context.readValue(parser, Actions.class));
                case "subcommands" -> value.subCommands(context.readValue(parser, SubCommands.class));
                default -> parser.skipChildren();
            }
        }

        if (aliasesNode != null) value.aliases(parseAliases(aliasesNode, context, value.isInput()));

        return value;
    }

    @Override
    public Object getNullValue(DeserializationContext context) {
        return SubCommand.empty();
    }

    @Override
    public Object getAbsentValue(DeserializationContext context) {
        return SubCommand.empty();
    }

    @Override
    public Object getEmptyValue(DeserializationContext context) {
        return SubCommand.empty();
    }

    private ListOrString parseAliases(JsonNode node, DeserializationContext context, boolean isInput) {
        ListOrString listOrString = context.readTreeAsValue(node, ListOrString.class);
        if (listOrString == null) return ListOrString.empty();

        if (isInput && !listOrString.isEmpty() && listOrString.isList())
            listOrString.setString(listOrString.getList().getFirst());

        return listOrString;
    }
}
