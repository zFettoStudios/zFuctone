package com.zfettostudios.zfuctone.platform.registry.cloud.mapper;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.incendo.cloud.SenderMapper;
import org.jspecify.annotations.NonNull;

public class PaperSenderMapper implements SenderMapper<CommandSourceStack, PlatformPlayer> {
    @Override
    public @NonNull PlatformPlayer map(@NonNull CommandSourceStack base) {
        if (!(base.getSender() instanceof Player player)) return ZFuctoneProvider.get().logger();

        PlatformPlayer platformPlayer = ZFuctoneProvider.get().playerService().getPlatformPlayer(player.getUniqueId());
        if (platformPlayer == null) return ZFuctoneProvider.get().logger();

        return platformPlayer;
    }

    @Override
    public @NonNull CommandSourceStack reverse(@NonNull PlatformPlayer mapped) {
        if (mapped.isConsole()) return MinecraftServer.getServer().createCommandSourceStack();

        return ((CraftPlayer) mapped.getRawPlayer(Player.class)).getHandle().createCommandSourceStack();
    }
}
