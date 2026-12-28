package dev.lumen;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** On the bound key: spear hotbar key and attack in the same tick, then hotbar key back on the next. */
public final class SpearSwap {
    private static int previousSlot = -1;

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
            previousSlot = -1;
            return;
        }
        if (!requested || !Config.get().spearSwap || ShieldCracker.busy() || client.player.isUsingItem()) return;

        for (int slot = 0; slot < 9; slot++) {
            if (!ItemList.id(client.player.getInventory().getItem(slot)).endsWith("_spear")) continue;
            previousSlot = client.player.getInventory().getSelectedSlot();
            press(client.options.keyHotbarSlots[slot]);
            press(client.options.keyAttack);
            return;
        }
    }

    private static void press(KeyMapping key) {
        KeyMapping.click(KeyBindingHelper.getBoundKeyOf(key));
    }
}
