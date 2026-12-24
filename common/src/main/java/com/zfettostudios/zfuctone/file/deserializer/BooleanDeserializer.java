package com.zfettostudios.zfuctone.file.deserializer;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

import java.util.Locale;

public class BooleanDeserializer extends ValueDeserializer<Boolean> {
    @Override
    public Boolean deserialize(JsonParser parser, DeserializationContext context) {
        JsonToken token = parser.currentToken();

        if (token == JsonToken.VALUE_TRUE) return Boolean.TRUE;
        if (token == JsonToken.VALUE_FALSE) return Boolean.FALSE;

        if (token == JsonToken.VALUE_NUMBER_INT) return parser.getLongValue() > 0;
        else if (token == JsonToken.VALUE_NUMBER_FLOAT) return parser.getDoubleValue() > 0;

        if (token == JsonToken.VALUE_STRING) {
            String string = parser.getString();
            if (string == null) return Boolean.FALSE;

            String value = string.trim().toLowerCase(Locale.ROOT);
            return switch (value) {
                case "true", "yes", "y", "on", "enable", "enabled" -> Boolean.TRUE;
                default -> Boolean.FALSE;
            };
        }

        parser.skipChildren();
        return Boolean.FALSE;
    }

    @Override
    public Boolean getNullValue(DeserializationContext context) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean getAbsentValue(DeserializationContext context) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean getEmptyValue(DeserializationContext context) {
        return Boolean.FALSE;
    }
}
