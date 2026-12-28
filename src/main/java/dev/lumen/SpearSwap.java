package dev.lumen;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Swap Hit: spear and attack in one tick, previous slot on the next.
 * Reach Swap: spear for one tick, then previous slot and attack together. The game aims
 * before it reads input, so that attack still uses the spear's reach.
 */
public final class SpearSwap {
    private static int previousSlot = -1;
    private static boolean reach;

    static boolean busy() { return previousSlot >= 0; }

    public static void tick(Minecraft client) {
        boolean requested = false;
        while (Lumen.spearKey.consumeClick()) requested = true; // always drain, so presses never queue up

        if (client.player == null || client.screen != null) {
            previousSlot = -1;
            return;
        }
        if (previousSlot >= 0) {
            press(client.options.keyHotbarSlots[previousSlot]);
            if (reach) press(client.options.keyAttack);
            previousSlot = -1;
            return;
        }
        if (!requested || !Config.get().spearSwap || ShieldCracker.busy() || client.player.isUsingItem()) return;

        for (int slot = 0; slot < 9; slot++) {
            if (!ItemList.id(client.player.getInventory().getItem(slot)).endsWith("_spear")) continue;
            previousSlot = client.player.getInventory().getSelectedSlot();
            reach = Config.get().reachSwap;
            press(client.options.keyHotbarSlots[slot]);
            if (!reach) press(client.options.keyAttack);
            return;
        }
    }

    private static void press(KeyMapping key) {
        KeyMapping.click(KeyBindingHelper.getBoundKeyOf(key));
    }
}
