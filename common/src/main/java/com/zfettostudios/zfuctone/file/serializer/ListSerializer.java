package com.zfettostudios.zfuctone.file.serializer;

import com.zfettostudios.zfuctone.annotation.config.ListOrString;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.util.List;

public class ListSerializer extends ValueSerializer<List<Object>> {
    private static final ListSerializer WITH_ANNOTATION = new ListSerializer(true);
    private static final ListSerializer WITHOUT_ANNOTATION = new ListSerializer(false);

    private final boolean listOrString;

    public ListSerializer() {
        this(false);
    }

    private ListSerializer(boolean listOrString) {
        this.listOrString = listOrString;
    }

    @Override
    public ValueSerializer<?> createContextual(SerializationContext context, BeanProperty property) {
        if (property == null) return this;
        return property.getAnnotation(ListOrString.class) != null ? WITH_ANNOTATION : WITHOUT_ANNOTATION;
    }

    @Override
    public void serialize(List<Object> value, JsonGenerator generator, SerializationContext context) throws JacksonException {
        if (value == null || value.isEmpty()) {
            if (listOrString) generator.writeString("");
            else {
                generator.writeStartArray();
                generator.writeEndArray();
            }
            return;
        }

        int size = value.size();
        if (listOrString && size == 1) {
            Object first = value.getFirst();

            if (first == null) generator.writeString("");
            else context.writeValue(generator, first);

            return;
        }

        generator.writeStartArray();

        for (int i = 0; i < size; i++) {
            Object element = value.get(i);
            if (element != null) context.writeValue(generator, element);
        }

        generator.writeEndArray();
    }
}
