package dev.lumen;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.damagesource.DamageSource;

/** Taps the jump key on the tick an entity's hit lands. */
public final class JumpReset {
    private static int lastHurtTime;
    private static boolean pressed;

    public static void tick(Minecraft client) {
        if (pressed) { // release the tap from the previous tick
            KeyMapping.set(KeyBindingHelper.getBoundKeyOf(client.options.keyJump), false);
            pressed = false;
        }
        if (client.player == null) {
            lastHurtTime = 0;
            return;
        }
        int hurtTime = client.player.hurtTime;
        boolean justHit = hurtTime > lastHurtTime;
        lastHurtTime = hurtTime;

        if (!justHit || !Config.get().jumpReset || client.screen != null || !client.player.onGround()) return;
        DamageSource source = client.player.getLastDamageSource();
        if (source == null || source.getEntity() == null) return; // ignore fire, falling, etc.
        if (client.options.keyJump.isDown()) return;             // already jumping

        KeyMapping.set(KeyBindingHelper.getBoundKeyOf(client.options.keyJump), true);
        pressed = true;
    }
}
