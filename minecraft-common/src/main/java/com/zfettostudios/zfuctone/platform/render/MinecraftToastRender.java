package com.zfettostudios.zfuctone.platform.render;

import com.github.retrooper.packetevents.protocol.advancements.Advancement;
import com.github.retrooper.packetevents.protocol.advancements.AdvancementDisplay;
import com.github.retrooper.packetevents.protocol.advancements.AdvancementHolder;
import com.github.retrooper.packetevents.protocol.advancements.AdvancementProgress;
import com.github.retrooper.packetevents.protocol.advancements.AdvancementType;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.item.type.ItemType;
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateAdvancements;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.platform.entity.MinecraftPlatformPlayer;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MinecraftToastRender implements ToastRender {
    @Override
    public @NonNull ToastRender render(@NonNull PlatformPlayer recipient, @NonNull Component title,
                                       @NonNull Component description, @NonNull Toast toast) {
        if (recipient.isConsole() || ((MinecraftPlatformPlayer) recipient).user().getChannel() == null) return this;

        ItemType itemType = ItemTypes.getByName(toast.icon());
        ItemStack itemStack = ItemStack.builder()
            .type(itemType == null ? ItemTypes.DIAMOND : itemType)
            .build();

        AdvancementDisplay advancementDisplay = new AdvancementDisplay(
            title,
            Component.empty(),
            itemStack,
            AdvancementType.valueOf(toast.style().name()),
            null,
            true,
            false,
            0.0f,
            0.0f
        );

        String criterionName = "trigger";
        List<String> criteria = List.of(criterionName);

        ResourceLocation advancementId = ResourceLocation.minecraft(UUID.randomUUID().toString());
        Advancement advancement = new Advancement(
            null,
            advancementDisplay,
            criteria,
            List.of(criteria),
            false
        );

        List<AdvancementHolder> advancementHolders = List.of(new AdvancementHolder(advancementId, advancement));

        Map<String, AdvancementProgress.CriterionProgress> progressMap = new ConcurrentHashMap<>();
        progressMap.put(criterionName, new AdvancementProgress.CriterionProgress(System.currentTimeMillis()));

        AdvancementProgress progress = new AdvancementProgress(progressMap);

        WrapperPlayServerUpdateAdvancements showPacket = new WrapperPlayServerUpdateAdvancements(
            false,
            advancementHolders,
            Set.of(),
            Map.of(advancementId, progress),
            true
        );

        ((MinecraftPlatformPlayer) recipient).user().sendPacket(showPacket);

        WrapperPlayServerUpdateAdvancements removePacket = new WrapperPlayServerUpdateAdvancements(
            false,
            List.of(),
            Set.of(advancementId),
            Map.of(),
            false
        );

        ((MinecraftPlatformPlayer) recipient).user().sendPacket(removePacket);

        return this;
    }
}