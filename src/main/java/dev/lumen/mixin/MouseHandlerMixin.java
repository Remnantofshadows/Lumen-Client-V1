package dev.lumen.mixin;

import dev.lumen.AimAssist;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds assist movement to the mouse input, before the game turns it into rotation. */
@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void lumen$assist(double seconds, CallbackInfo ci) {
        double[] delta = AimAssist.mouseDelta(Minecraft.getInstance(), seconds);
        if (delta != null) {
            accumulatedDX += delta[0];
            accumulatedDY += delta[1];
        }
    }
}
