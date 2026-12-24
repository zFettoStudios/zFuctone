package com.zfettostudios.zfuctone.platform.cloud.mapper;

import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.incendo.cloud.SenderMapper;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class PaperSenderMapper implements SenderMapper<CommandSourceStack, PlatformUser> {
    @Override
    public @NonNull PlatformUser map(@NonNull CommandSourceStack base) {
        if (!(base.getSender() instanceof Player player)) return ZFuctoneProvider.get().console();

        PlatformUser user = ZFuctoneProvider.get().playerService().getPlayer(player.getUniqueId());
        if (user == null) return ZFuctoneProvider.get().console();

        return user;
    }

    @Override
    public @NonNull CommandSourceStack reverse(@NonNull
                                               PlatformUser mapped) {
        if (!mapped.isConsole()) return MinecraftServer.getServer().createCommandSourceStack();

        return ((CraftPlayer) mapped.getRawPlayer(Player.class)).getHandle().createCommandSourceStack();
    }
}
