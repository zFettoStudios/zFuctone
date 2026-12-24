package com.zfettostudios.zfuctone.file.serializer;

import com.zfettostudios.zfuctone.model.value.condition.Condition;
import com.zfettostudios.zfuctone.model.value.condition.EditionCondition;
import com.zfettostudios.zfuctone.model.value.condition.GameModeCondition;
import com.zfettostudios.zfuctone.model.value.condition.IntegerCondition;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class ConditionSerializer extends ValueSerializer<Condition> {
    @Override
    public void serialize(Condition value, JsonGenerator generator, SerializationContext context) throws JacksonException {
        generator.writeStartObject();

        generator.writeBooleanProperty("enable", value.enable());
        generator.writeStringProperty("type", value.type().name());

        switch (value.type()) {
            case DEFAULT, VERSION, WORLD_NAME, WORLD_TYPE, SERVER_NAME, PERMISSION -> {
                if (value instanceof Condition.Impl impl)
                    generator.writeStringProperty("value", impl.value());
            }
            case BLOCK_RANGE, PROTOCOL_VERSION -> {
                if (value instanceof IntegerCondition impl)
                    generator.writeNumberProperty("value", impl.value());
            }
            case GAME_MODE -> {
                if (value instanceof GameModeCondition impl)
                    generator.writePOJOProperty("value", impl.value());
            }
            case EDITION -> {
                if (value instanceof EditionCondition impl)
                    generator.writePOJOProperty("value", impl.value());
            }
        }

        generator.writeEndObject();
    }
}
