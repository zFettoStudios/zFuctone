package com.zfettostudios.zfuctone.file.serializer;

import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.Times;
import com.zfettostudios.zfuctone.model.value.destination.Title;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class DestinationSerializer extends ValueSerializer<Destination> {
    @Override
    public void serialize(Destination value, JsonGenerator generator, SerializationContext context) throws JacksonException {
        generator.writeStartObject();
        generator.writeStringProperty("type", value.type().name());

        switch (value) {
            case ActionBar actionBar -> writeTimes(actionBar.times(), generator, false);
            case BossBar bossBar -> {
                writeTimes(bossBar.times(), generator, false);
                generator.writeNumberProperty("health", bossBar.health());
                writeEnumProperty("overlay", bossBar.overlay(), generator, context);
                writeEnumProperty("color", bossBar.color(), generator, context);
                generator.writeBooleanProperty("play_boos_music", bossBar.playBoosMusic());
                generator.writeBooleanProperty("create_world_fog", bossBar.createWorldFog());
                generator.writeBooleanProperty("darken_screen", bossBar.darkenScreen());
            }

            case Title title -> {
                context.writeValue(generator, title.subtitle());
                writeTimes(title.times(), generator, true);
            }

            case Toast toast -> {
                generator.writeStringProperty("icon", toast.icon());
                writeEnumProperty("style", toast.style(), generator, context);
            }

            case HeadText headText -> {
                generator.writeBooleanProperty("visible_to_self", headText.visibleToSelf());
                generator.writeBooleanProperty("hide_when_sneaking", headText.hideWhenSneaking());
                generator.writeBooleanProperty("filter_ignores", headText.filterIgnores());
                generator.writeBooleanProperty("movable", headText.movable());
                generator.writeNumberProperty("row", headText.row());
                generator.writeNumberProperty("max_count", headText.maxCount());
                generator.writeNumberProperty("distance", headText.distance());
                writeTimes(headText.times(), generator, true);
                writeModern(headText.modern(), generator, context);
            }
            default -> {}
        }

        generator.writeEndObject();
    }

    private void writeTimes(Times times, JsonGenerator generator, boolean isTitle) throws JacksonException {
        generator.writeObjectPropertyStart("times");
        if (isTitle) generator.writeNumberProperty("fade_in", times.fadeIn());
        generator.writeNumberProperty("stay", times.stay());
        if (isTitle) generator.writeNumberProperty("fade_out", times.fadeOut());
        generator.writeEndObject();
    }

    private void writeModern(HeadText.Modern modern, JsonGenerator generator, SerializationContext context) throws JacksonException {
        generator.writeObjectPropertyStart("modern");
        generator.writeBooleanProperty("enable", modern.enable());
        generator.writeBooleanProperty("has_shadow", modern.hasShadow());
        generator.writeBooleanProperty("see_through", modern.seeThrough());
        generator.writeBooleanProperty("disable_see_through_when_sneaking", modern.disableSeeThroughWhenSneaking());
        generator.writeStringProperty("background", modern.background());
        generator.writeNumberProperty("offset_x", modern.offsetX());
        generator.writeNumberProperty("offset_y", modern.offsetY());
        generator.writeNumberProperty("offset_z", modern.offsetZ());
        generator.writeNumberProperty("scale", modern.scale());
        generator.writeBooleanProperty("scale_with_player", modern.scaleWithPlayer());
        generator.writeNumberProperty("space", modern.space());
        writeEnumProperty("billboard", modern.billboard(), generator, context);
        generator.writeEndObject();
    }

    private <E extends Enum<E>> void writeEnumProperty(
        String fieldName,
        E enumValue,
        JsonGenerator generator,
        SerializationContext context
    ) throws JacksonException {
        generator.writeName(fieldName);
        context.writeValue(generator, enumValue);
    }
}