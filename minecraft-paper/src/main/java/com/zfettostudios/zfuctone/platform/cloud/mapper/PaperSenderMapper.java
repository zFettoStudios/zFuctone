package com.zfettostudios.zfuctone.platform.cloud.mapper;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.incendo.cloud.SenderMapper;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class PaperSenderMapper implements SenderMapper<CommandSourceStack, PlatformPlayer> {
    @Override
    public @NonNull PlatformPlayer map(@NonNull CommandSourceStack base) {
        if (!(base.getSender() instanceof Player player)) return ZFuctoneProvider.get().console();

        PlatformPlayer platformPlayer = ZFuctoneProvider.get().playerService().getPlayer(player.getUniqueId());
        if (platformPlayer == null) return ZFuctoneProvider.get().console();

        return platformPlayer;
    }

    @Override
    public @NonNull CommandSourceStack reverse(@NonNull PlatformPlayer mapped) {
        if (!mapped.isPlayer()) return MinecraftServer.getServer().createCommandSourceStack();

        return ((CraftPlayer) mapped.getRawPlayer(Player.class)).getHandle().createCommandSourceStack();
    }
}
