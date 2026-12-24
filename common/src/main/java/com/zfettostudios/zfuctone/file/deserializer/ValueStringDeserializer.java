package com.zfettostudios.zfuctone.file.deserializer;

import com.zfettostudios.zfuctone.model.constant.EmptyConstant;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

import java.util.ArrayList;
import java.util.List;

public class ValueStringDeserializer extends ValueDeserializer<ValueString> {
    @Override
    public ValueString deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        JsonToken current = parser.currentToken();

        if (current == JsonToken.VALUE_NULL) return new ValueString(EmptyConstant.LIST_STRING);
        if (current == JsonToken.VALUE_STRING) return new ValueString(parser.getValueAsString());
        if (current != JsonToken.START_ARRAY) {
            if (current.isStructStart()) parser.skipChildren();
            return new ValueString(EmptyConstant.LIST_STRING);
        }

        List<String> lines = new ArrayList<>();
        while ((current = parser.nextToken()) != JsonToken.END_ARRAY) {
            if (current == JsonToken.VALUE_NULL) continue;
            if (current.isStructStart()) {
                parser.skipChildren();
                continue;
            }

            String line = parser.getValueAsString();
            if (line != null) lines.add(line);
        }

        return lines.isEmpty() ? new ValueString(EmptyConstant.LIST_STRING) : new ValueString(lines);
    }

    @Override
    public ValueString getNullValue(DeserializationContext context) {
        return new ValueString(EmptyConstant.LIST_STRING);
    }

    @Override
    public ValueString getAbsentValue(DeserializationContext context) {
        return new ValueString(EmptyConstant.LIST_STRING);
    }

    @Override
    public ValueString getEmptyValue(DeserializationContext context) {
        return new ValueString(EmptyConstant.LIST_STRING);
    }
}