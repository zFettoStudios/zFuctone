package com.zfettostudios.zfuctone.file.deserializer;

import com.zfettostudios.zfuctone.model.value.command.sub.SubCommand;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class SubCommandDeserializer extends ValueDeserializer<SubCommand> {
    @Override
    public SubCommand deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() != JsonToken.START_OBJECT) return SubCommand.empty();

        SubCommand.Builder builder = SubCommand.builder();
        while (parser.nextToken() != JsonToken.END_OBJECT) {
            String field = parser.currentName();
            parser.nextToken();

            switch (field) {
                case "enable": builder.enable(context.readValue(parser, Boolean.class));
                case "is_input": builder.isInput(context.readValue(parser, Boolean.class));
                case "input_type": builder.inputType(context.readValue(parser, SubCommand.InputType.class));
                case "range": builder.range(context.readValue(parser, SubCommand.Range.class));
                case "aliases": builder.aliases(parseAliases(parser, context, builder));
            }
        }

        return builder.build();
    }

    @Override
    public SubCommand deserialize(JsonParser parser, DeserializationContext context, SubCommand value)
        throws JacksonException {

        return value;
    }

    private ValueString parseAliases(JsonParser parser, DeserializationContext context, SubCommand.Builder builder) {
        ValueString valueString = context.readValue(parser, ValueString.class);
        if (valueString == null) return ValueString.build();

        if (builder.isInput() && valueString.isList()) valueString.setString(valueString.getList().getFirst());

        return valueString;
    }
}
