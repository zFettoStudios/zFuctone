package com.zfettostudios.zfuctone.file.serializer;

import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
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
            case ActionBar actionBar -> writeActionBar(actionBar, generator);
            case BossBar bossBar -> writeBossBar(bossBar, generator);
            case HeadText headText -> writeHeadText(headText, generator);
            case ScreenText screenText -> writeScreenText(screenText, generator);
            case Title title -> writeTitle(title, generator);
            case Toast toast -> writeToast(toast, generator);
            default -> {}
        }

        generator.writeEndObject();
    }

    private void writeToast(Toast toast, JsonGenerator generator) {
        generator.writeStringProperty("icon", toast.icon());
        generator.writeStringProperty("style", toast.style().name());
    }

    private void writeTitle(Title title, JsonGenerator generator) {
        generator.writePOJOProperty("subtitle", title.subtitle());
        generator.writePOJOProperty("times", title.times());
    }

    private void writeScreenText(ScreenText screenText, JsonGenerator generator) {
        generator.writeBooleanProperty("enable", screenText.enable());
        generator.writePOJOProperty("times", screenText.times());
        generator.writeBooleanProperty("has_shadow", screenText.hasShadow());
        generator.writeBooleanProperty("see_through", screenText.seeThrough());
        generator.writeBooleanProperty("disable_see_through_when_sneaking",
            screenText.disableSeeThroughWhenSneaking());
        generator.writeStringProperty("background", screenText.background());
        generator.writeNumberProperty("offset_x", screenText.offsetX());
        generator.writeNumberProperty("offset_y", screenText.offsetY());
        generator.writeNumberProperty("offset_z", screenText.offsetZ());
        generator.writeNumberProperty("scale", screenText.scale());
        generator.writeBooleanProperty("scale_with_player", screenText.scaleWithPlayer());
        generator.writeNumberProperty("space", screenText.space());
        generator.writeStringProperty("billboard", screenText.billboard().name());
    }

    private void writeHeadText(HeadText headText, JsonGenerator generator) {
        generator.writeBooleanProperty("visible_to_self", headText.visibleToSelf());
        generator.writeBooleanProperty("hide_when_sneaking", headText.hideWhenSneaking());
        generator.writeBooleanProperty("filter_ignores", headText.filterIgnores());
        generator.writeBooleanProperty("movable", headText.movable());
        generator.writeNumberProperty("row", headText.row());
        generator.writeNumberProperty("max_count", headText.maxCount());
        generator.writeNumberProperty("distance", headText.distance());
        generator.writePOJOProperty("times", headText.times());
        generator.writePOJOProperty("modern", headText.modern());
    }

    private void writeActionBar(ActionBar actionBar, JsonGenerator generator) {
        generator.writePOJOProperty("times", actionBar.times());
    }

    private void writeBossBar(BossBar bossBar, JsonGenerator generator) {
        generator.writePOJOProperty("times", bossBar.times());
        generator.writeNumberProperty("health", bossBar.health());
        generator.writeStringProperty("overlay", bossBar.overlay().name());
        generator.writeStringProperty("color", bossBar.color().name());
        generator.writeBooleanProperty("play_boos_music", bossBar.playBoosMusic());
        generator.writeBooleanProperty("create_world_fog", bossBar.createWorldFog());
        generator.writeBooleanProperty("darken_screen", bossBar.darkenScreen());
    }
}