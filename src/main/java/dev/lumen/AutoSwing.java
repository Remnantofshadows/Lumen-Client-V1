package dev.lumen;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

/** Clicks the attack key while the crosshair is on an NPC that is within reach. */
public final class AutoSwing {
    private static boolean changedKeys;
    private static int sprintWait;

    public static void tick(Minecraft client) {
        Config config = Config.get();
        if (changedKeys) { // put movement keys back to what is physically held
            KeyMapping.setAll();
            changedKeys = false;
        }
        if (client.player == null || client.level == null) {
            config.autoSwing = false; // leaving a world switches the combat modules off
            config.aimAssist = false;
            config.shieldCracker = false;
            config.jumpReset = false;
            config.spearSwap = false;
            config.wTap = false;
            return;
        }
        if (!config.autoSwing || ShieldCracker.busy() || SpearSwap.busy() || client.screen != null || client.player.isUsingItem()) return;
        if (!ItemList.matches(config.swingItems, client.player.getMainHandItem())) return;
        if (client.player.getAttackStrengthScale(0.5f) <= 0.9f) return;

        // The crosshair only reports an entity if it is in reach and not behind a block
        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof Player target) || !target.isAlive()) return;
        if (config.protectListed && isListed(client, target)) return;

        if (client.player.getEyePosition().distanceTo(hit.getLocation()) > config.swingRange) return;
        if (waitForBetterHit(client, config.preferCrits)) return;

        sprintWait = 0;
        KeyMapping.click(KeyBindingHelper.getBoundKeyOf(client.options.keyAttack));
    }

    /** Holds the swing briefly to set up the preferred hit; otherwise the other kind is taken. */
    private static boolean waitForBetterHit(Minecraft client, boolean crits) {
        var player = client.player;
        if (crits) {
            if (player.onGround() || player.isInWater() || player.onClimbable() || player.isPassenger()) return false;
            if (player.getDeltaMovement().y > 0) return true; // still rising: crit comes on the way down
            if (!player.isSprinting()) return false;
            // Sprinting blocks crits, so let go of forward for one tick
            KeyMapping.set(KeyBindingHelper.getBoundKeyOf(client.options.keyUp), false);
            KeyMapping.set(KeyBindingHelper.getBoundKeyOf(client.options.keySprint), false);
            changedKeys = true;
            return true;
        }
        if (player.isSprinting() || !player.onGround() || !client.options.keyUp.isDown() || sprintWait >= 3) return false;
        sprintWait++;
        KeyMapping.set(KeyBindingHelper.getBoundKeyOf(client.options.keySprint), true);
        changedKeys = true;
        return true;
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
