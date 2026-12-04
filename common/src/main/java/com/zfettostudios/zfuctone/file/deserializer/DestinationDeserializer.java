package com.zfettostudios.zfuctone.file.deserializer;

import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.Times;
import com.zfettostudios.zfuctone.model.value.destination.Title;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class DestinationDeserializer extends ValueDeserializer<Destination> {

    @Override
    public Destination deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() != JsonToken.START_OBJECT) return Destination.DEFAULT;

        JsonNode node = context.readTree(parser);
        if (node == null || !node.isObject()) return Destination.DEFAULT;

        Destination.Type type = parseEnumOrDefault(node.path("type"),
            Destination.Type.class, Destination.Type.CHAT, context);

        return switch (type) {
            case CHAT, BRAND, TAB_HEADER, TAB_FOOTER -> Destination.build(type);
            case ACTION_BAR -> new ActionBar(parseTimes(node.path("times"), Times.DEFAULT));
            case BOSS_BAR -> parseBossBar(node, context);
            case TITLE, SUBTITLE -> parseTitle(type, node);
            case TOAST -> parseToast(node, context);
            case HEAD_TEXT -> parseHeadText(node, context);
        };
    }

    private BossBar parseBossBar(JsonNode node, DeserializationContext context) {
        BossBar defaults = BossBar.DEFAULT;

        return new BossBar(
            node.path("duration").asLong(defaults.duration()),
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

    private Title parseTitle(Destination.Type type, JsonNode node) {
        Title defaults = new Title(type);

        return new Title(type, node.path("subtitle").asString(defaults.subtitle()),
            parseTimes(node.path("times"), defaults.times()));
    }

    private Toast parseToast(JsonNode node, DeserializationContext context) {
        Toast defaults = Toast.DEFAULT;

        return new Toast(node.path("icon").asString(defaults.icon()),
            node.path("description").asString(defaults.description()),
            parseEnumOrDefault(node.path("style"), Toast.Style.class, defaults.style(), context));
    }

    private HeadText parseHeadText(JsonNode node, DeserializationContext context) {
        HeadText defaults = HeadText.DEFAULT;

        return new HeadText(
            node.path("visible_to_self").asBoolean(defaults.visibleToSelf()),
            node.path("hide_when_sneaking").asBoolean(defaults.hideWhenSneaking()),
            node.path("filter_ignores").asBoolean(defaults.filterIgnores()),
            node.path("movable").asBoolean(defaults.movable()),
            node.path("row").asInt(defaults.row()),
            node.path("max_count").asInt(defaults.maxCount()),
            node.path("distance").asDouble(defaults.distance()),
            node.path("life_time").asLong(defaults.lifeTime()),
            parseModern(node.path("modern"), defaults.modern(), context)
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
            modernNode.path("animation_time").asLong(defaults.animationTime()),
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