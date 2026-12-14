package com.zfettostudios.zfuctone.file.deserializer;

import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.DestinationImpl;
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
import com.zfettostudios.zfuctone.model.value.destination.Times;
import com.zfettostudios.zfuctone.model.value.destination.Title;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class DestinationDeserializer extends ValueDeserializer<Destination> {

    @Override
    public Destination deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() != JsonToken.START_OBJECT) return new DestinationImpl();

        JsonNode node = context.readTree(parser);
        if (node == null || !node.isObject()) return new DestinationImpl();

        Destination.Type type = parseEnumOrDefault(node.path("type"),
            Destination.Type.class, Destination.Type.CHAT, context);

        return switch (type) {
            case CHAT, BRAND, TAB_HEADER, TAB_FOOTER -> new DestinationImpl().type(type);
            case ACTION_BAR -> new ActionBar(parseTimes(node.path("times"), new Times()));
            case BOSS_BAR -> parseBossBar(node, context);
            case TITLE -> parseTitle(node);
            case TOAST -> parseToast(node, context);
            case HEAD_TEXT -> parseHeadText(node, context);
            case SCREEN_TEXT -> parseScreenText(node, context);
        };
    }

    private BossBar parseBossBar(JsonNode node, DeserializationContext context) {
        BossBar defaults = new BossBar();

        return new BossBar(
            parseTimes(node.path("times"), new Times()),
            (float) node.path("health").asDouble(defaults.health()),
            parseEnumOrDefault(
                node.path("overlay"),
                net.kyori.adventure.bossbar.BossBar.Overlay.class,
                defaults.overlay(), context
            ),
            parseEnumOrDefault(
                node.path("color"),
                net.kyori.adventure.bossbar.BossBar.Color.class,
                defaults.color(), context
            ),
            node.path("play_boos_music").asBoolean(defaults.playBoosMusic()),
            node.path("create_world_fog").asBoolean(defaults.createWorldFog()),
            node.path("darken_screen").asBoolean(defaults.darkenScreen())
        );
    }

    private Title parseTitle(JsonNode node) {
        Title defaults = new Title();

        return new Title(ValueString.build(node.path("subtitle").asString(defaults.subtitle().asString())),
            parseTimes(node.path("times"), defaults.times()));
    }

    private Toast parseToast(JsonNode node, DeserializationContext context) {
        Toast defaults = new Toast();

        return new Toast(node.path("icon").asString(defaults.icon()),
            parseEnumOrDefault(node.path("style"), Toast.Style.class, defaults.style(), context));
    }

    private HeadText parseHeadText(JsonNode node, DeserializationContext context) {
        HeadText defaults = new HeadText();

        return new HeadText(
            node.path("visible_to_self").asBoolean(defaults.visibleToSelf()),
            node.path("hide_when_sneaking").asBoolean(defaults.hideWhenSneaking()),
            node.path("filter_ignores").asBoolean(defaults.filterIgnores()),
            node.path("movable").asBoolean(defaults.movable()),
            node.path("row").asInt(defaults.row()),
            node.path("max_count").asInt(defaults.maxCount()),
            node.path("distance").asDouble(defaults.distance()),
            parseTimes(node.path("times"), defaults.times()),
            parseModern(node.path("modern"), defaults.modern(), context)
        );
    }

    private ScreenText parseScreenText(JsonNode node, DeserializationContext context) {
        ScreenText defaults = new ScreenText();

        return new ScreenText(
            node.path("enable").asBoolean(defaults.enable()),
            parseTimes(node.path("times"), defaults.times()),
            node.path("has_shadow").asBoolean(defaults.hasShadow()),
            node.path("see_through").asBoolean(defaults.seeThrough()),
            node.path("disable_see_through_when_sneaking").asBoolean(defaults.disableSeeThroughWhenSneaking()),
            node.path("background").asString(defaults.background()),
            (float) node.path("offset_x").asDouble(defaults.offsetX()),
            (float) node.path("offset_y").asDouble(defaults.offsetY()),
            (float) node.path("offset_z").asDouble(defaults.offsetZ()),
            (float) node.path("scale").asDouble(defaults.scale()),
            node.path("scale_with_player").asBoolean(defaults.scaleWithPlayer()),
            (float) node.path("space").asDouble(defaults.space()),
            parseEnumOrDefault(
                node.path("billboard"),
                HeadText.Modern.Billboard.class,
                defaults.billboard(),
                context
            )
        );
    }

    private HeadText.Modern parseModern(JsonNode modernNode, HeadText.Modern defaults, DeserializationContext context) {
        if (modernNode == null || modernNode.isMissingNode() || modernNode.isNull() || !modernNode.isObject())
            return defaults;

        return new HeadText.Modern(
            modernNode.path("enable").asBoolean(defaults.enable()),
            modernNode.path("has_shadow").asBoolean(defaults.hasShadow()),
            modernNode.path("see_through").asBoolean(defaults.seeThrough()),
            modernNode.path("disable_see_through_when_sneaking")
                .asBoolean(defaults.disableSeeThroughWhenSneaking()),
            modernNode.path("background").asString(defaults.background()),
            (float) modernNode.path("offset_x").asDouble(defaults.offsetX()),
            (float) modernNode.path("offset_y").asDouble(defaults.offsetY()),
            (float) modernNode.path("offset_z").asDouble(defaults.offsetZ()),
            (float) modernNode.path("scale").asDouble(defaults.scale()),
            modernNode.path("scale_with_player").asBoolean(defaults.scaleWithPlayer()),
            (float) modernNode.path("space").asDouble(defaults.space()),
            parseEnumOrDefault(
                modernNode.path("billboard"),
                HeadText.Modern.Billboard.class,
                defaults.billboard(),
                context
            )
        );
    }

    private Times parseTimes(JsonNode timesNode, Times fallback) {
        if (timesNode == null || timesNode.isMissingNode() || timesNode.isNull() || !timesNode.isObject())
            return fallback;

        return new Times(timesNode.path("fade_in").asLong(fallback.fadeIn()),
            timesNode.path("stay").asLong(fallback.stay()),
            timesNode.path("fade_out").asLong(fallback.fadeOut()));
    }

    private <E extends Enum<E>> E parseEnum(JsonNode enumNode, Class<E> enumClass, DeserializationContext context) {
        if (enumNode == null || enumNode.isMissingNode() || enumNode.isNull()) return null;

        try {
            return context.readTreeAsValue(enumNode, enumClass);
        } catch (JacksonException _) {
            return null;
        }
    }

    private <E extends Enum<E>> E parseEnumOrDefault(
        JsonNode enumNode,
        Class<E> enumClass,
        E fallback,
        DeserializationContext context
    ) {
        E parsed = parseEnum(enumNode, enumClass, context);
        return parsed != null ? parsed : fallback;
    }
}