package dev.lumen;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

/** After hitting a player entity: let go of forward (S-Tap also taps back), then resume. */
public final class WTap {
    private static boolean hit, restoreSprint;
    private static int ticksLeft;

    static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, result) -> {
            if (level.isClientSide() && Config.get().wTap && entity instanceof Player) hit = true;
            return InteractionResult.PASS; // only observes the attack
        });
    }

    public static void tick(Minecraft client) {
        if (restoreSprint) {
            KeyMapping.setAll();
            restoreSprint = false;
        }
        if (client.player == null || client.screen != null) {
            hit = false;
            ticksLeft = 0;
            return;
        }
        if (ticksLeft > 0) {
            if (--ticksLeft > 0) return;
            KeyMapping.setAll(); // back to the keys physically held
            if (client.options.keyUp.isDown() && !client.options.toggleSprint().get()) {
                set(client.options.keySprint, true); // sprint again for the next hit
                restoreSprint = true;
            }
            return;
        }
        if (!hit) return;
        hit = false;
        if (!client.options.keyUp.isDown()) return; // only while moving forward

        set(client.options.keyUp, false);
        if (Config.get().sTap) set(client.options.keyDown, true);
        ticksLeft = Config.get().sTap ? 2 : 1;
    }

    private static void set(KeyMapping key, boolean down) {
        KeyMapping.set(KeyBindingHelper.getBoundKeyOf(key), down);
    }
}
