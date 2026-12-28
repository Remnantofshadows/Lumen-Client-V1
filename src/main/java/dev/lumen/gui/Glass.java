package dev.lumen.gui;

import net.minecraft.client.gui.GuiGraphics;

/** Anti-aliased rounded shapes built from plain fills. */
final class Glass {
    static int argb(int rgb, float alpha) {
        return (Math.round(Math.max(0f, Math.min(1f, alpha)) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static float inset(int row, int h, int r) {
        float d = r - Math.min(row, h - 1 - row) - 0.5f;
        return d <= 0 ? 0 : r - (float) Math.sqrt(r * r - d * d);
    }

    static void fill(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        int alpha = color >>> 24;
        for (int row = 0; row < h; row++) {
            float in = inset(row, h, r);
            int full = (int) Math.ceil(in);
            g.fill(x + full, y + row, x + w - full, y + row + 1, color);
            float cover = full - in;
            if (cover > 0.05f) {
                int edge = argb(color, alpha * cover / 255f);
                g.fill(x + full - 1, y + row, x + full, y + row + 1, edge);
                g.fill(x + w - full, y + row, x + w - full + 1, y + row + 1, edge);
            }
        }
    }

    /** Light-catching rim: bright at the top, faint toward the bottom. */
    static void rim(GuiGraphics g, int x, int y, int w, int h, int r, float strength) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int row = 0; row < h; row++) {
            int color = argb(0xFFFFFF, strength * (1f - 0.75f * row / h));
            int in = Math.round(inset(row, h, r));
            if (row == 0 || row == h - 1) {
                g.fill(x + in, y + row, x + w - in, y + row + 1, color);
                continue;
            }
            int near = Math.round(inset(row < h / 2 ? row - 1 : row + 1, h, r));
            int len = Math.max(1, near - in);
            g.fill(x + in, y + row, x + in + len, y + row + 1, color);
            g.fill(x + w - in - len, y + row, x + w - in, y + row + 1, color);
        }
    }
}
