package dev.lumen;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class Highlighter {
    public static boolean applies(Entity entity) {
        return Config.get().highlighter && entity instanceof Player && entity != Minecraft.getInstance().player;
    }
}
