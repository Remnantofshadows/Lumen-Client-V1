package dev.lumen;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

/** Hotbar key to an axe, attack the blocking target, then hotbar key back. */
public final class ShieldCracker {
    private static int step, previousSlot, axeSlot, cooldown;

    /** True while a switch is in progress, so Auto Swing stays out of the way. */
    static boolean busy() { return step != 0; }

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null || client.screen != null) {
            step = 0;
            return;
        }
        if (cooldown > 0) cooldown--;

        if (step == 1) { // axe is now selected: hit if the target is still there and blocking
            if (client.player.getInventory().getSelectedSlot() == axeSlot && blockingTarget(client)) {
                press(client.options.keyAttack);
                if (Config.get().stuns) press(client.options.keyAttack); // second hit lands as the shield drops
            }
            step = 2;
        } else if (step == 2) { // go back to what was held before
            if (client.player.getInventory().getSelectedSlot() == axeSlot) {
                press(client.options.keyHotbarSlots[previousSlot]);
            }
            step = 0;
            cooldown = 10;
        } else if (Config.get().shieldCracker && cooldown == 0 && !SpearSwap.busy() && !client.player.isUsingItem() && blockingTarget(client)) {
            axeSlot = findAxe(client);
            if (axeSlot < 0) return; // no axe in the hotbar: do nothing
            previousSlot = client.player.getInventory().getSelectedSlot();
            if (previousSlot != axeSlot) press(client.options.keyHotbarSlots[axeSlot]);
            step = 1;
        }
    }

    private static boolean blockingTarget(Minecraft client) {
        // The crosshair only reports entities that are within reach
        if (!(client.hitResult instanceof EntityHitResult hit)) return false;
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive() || !target.isBlocking()) return false;
        return !(target instanceof Player player && Config.get().protectListed && AutoSwing.isListed(client, player));
    }

    private static int findAxe(Minecraft client) {
        for (int slot = 0; slot < 9; slot++) {
            if (client.player.getInventory().getItem(slot).is(ItemTags.AXES)) return slot;
        }
        return -1;
    }

    private static void press(KeyMapping key) {
        KeyMapping.click(KeyBindingHelper.getBoundKeyOf(key));
    }
}
