package dev.lumen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Nudges the mouse toward the nearest NPC in reach. Skips real players while Protect Players is on. */
public final class AimAssist {
    private static final double CONE = 45;       // only helps if already roughly facing the NPC (degrees)
    private static final double MAX_SPEED = 90;  // degrees per second

    /** Returns extra mouse movement {dx, dy} for this frame, or null. */
    public static double[] mouseDelta(Minecraft client, double seconds) {
        LocalPlayer player = client.player;
        if (!Config.get().aimAssist || player == null || client.level == null || client.screen != null) return null;
        if (!player.getMainHandItem().is(ItemTags.SWORDS)) return null;

        Vec3 eye = player.getEyePosition();
        double reach = player.entityInteractionRange();
        double best = CONE, yawError = 0, pitchError = 0;

        for (Player target : client.level.players()) {
            if (target == player || !target.isAlive() || target.isSpectator()) continue;
            if (Config.get().protectListed && AutoSwing.isListed(client, target)) continue;
            if (target.getBoundingBox().distanceToSqr(eye) > reach * reach) continue;
            if (!player.hasLineOfSight(target)) continue;

            Vec3 to = target.getBoundingBox().getCenter().subtract(eye);
            double yaw = Math.toDegrees(Math.atan2(-to.x, to.z));
            double pitch = -Math.toDegrees(Math.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z)));
            double dYaw = Mth.wrapDegrees(yaw - player.getYRot());
            double dPitch = pitch - player.getXRot();
            double angle = Math.hypot(dYaw, dPitch);
            if (angle < best) {
                best = angle;
                yawError = dYaw;
                pitchError = dPitch;
            }
        }
        if (best >= CONE || best < 0.5) return null;

        double step = Math.min(Math.min(1, seconds * 6) * best, MAX_SPEED * Math.min(seconds, 0.05));
        // Invert the game's own sensitivity curve to turn degrees into mouse counts
        double s = client.options.sensitivity().get() * 0.6 + 0.2;
        double degreesPerCount = s * s * s * 8 * 0.15;
        double dx = yawError / best * step / degreesPerCount;
        double dy = pitchError / best * step / degreesPerCount;
        if (client.options.invertMouseX().get()) dx = -dx;
        if (client.options.invertMouseY().get()) dy = -dy;
        return new double[]{dx, dy};
    }
}
