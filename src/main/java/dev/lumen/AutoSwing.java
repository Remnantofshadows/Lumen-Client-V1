package dev.lumen;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

/** Clicks the attack key while the crosshair is on an NPC that is within reach. */
public final class AutoSwing {
    public static void tick(Minecraft client) {
        Config config = Config.get();
        if (client.player == null || client.level == null) {
            config.autoSwing = false; // leaving a world switches the combat modules off
            config.aimAssist = false;
            config.shieldCracker = false;
            config.jumpReset = false;
            return;
        }
        if (!config.autoSwing || ShieldCracker.busy() || client.screen != null || client.player.isUsingItem()) return;
        if (!ItemList.matches(config.swingItems, client.player.getMainHandItem())) return;
        if (client.player.getAttackStrengthScale(0.5f) < 0.9f) return;

        // The crosshair only reports an entity if it is in reach and not behind a block
        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof Player target) || !target.isAlive()) return;
        if (config.protectListed && isListed(client, target)) return;

        KeyMapping.click(KeyBindingHelper.getBoundKeyOf(client.options.keyAttack));
    }

    /**
     * True if this looks like a real player. Real accounts use UUID version 4 (3 in offline mode).
     * Citizens-style NPCs use version 2, even when they show up in the tab list.
     */
    static boolean isListed(Minecraft client, Player target) {
        if (target.getUUID().version() == 2) return false;
        return client.getConnection() == null || client.getConnection().getListedOnlinePlayers().stream()
                .anyMatch(info -> info.getProfile().id().equals(target.getUUID()));
    }
}
