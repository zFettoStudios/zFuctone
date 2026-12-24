package com.zfettostudios.zfuctone.file.serializer;

import com.zfettostudios.zfuctone.model.value.text.ValueString;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.util.List;

public class ValueStringSerializer extends ValueSerializer<ValueString> {
    @Override
    public void serialize(ValueString value, JsonGenerator generator, SerializationContext context) throws JacksonException {
        if (value.isEmpty()) {
            generator.writeString("");
            return;
        }

        List<String> list = value.getList();
        int size = list.size();

        if (size == 1) {
            String first = list.getFirst();
            generator.writeString(first != null ? first : "");

            return;
        }

        generator.writeStartArray();

        for (int i = 0; i < size; i++) {
            String element = list.get(i);
            if (element != null) generator.writeString(element);
        }

        generator.writeEndArray();
    }
}