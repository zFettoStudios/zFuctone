package com.zfettostudios.zfuctone.file.serializer;

import com.zfettostudios.zfuctone.model.value.Range;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class RangeSerializer extends ValueSerializer<Range> {
    @Override
    public void serialize(Range value, JsonGenerator generator, SerializationContext context) throws JacksonException {
        Range target = value != null ? value : Range.DEFAULT;

        switch (target.type()) {
            case PROXY, SERVER, PLAYER -> generator.writeString(target.type().name());
            case BLOCKS -> generator.writeNumber(target.blocks());
            default -> {
                generator.writeStartObject();

                generator.writeStringProperty("type", target.type().name());
                if (target.value() != null)
                    generator.writeStringProperty("value", target.value());
                else generator.writeStringProperty("value", "");

                generator.writeEndObject();
            }
        }
    }
}