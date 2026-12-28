package dev.lumen.gui;

import dev.lumen.Config;
import dev.lumen.Lumen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

abstract class BaseScreen extends Screen {
    static final int W = 260;

    BaseScreen(String title) { super(Component.literal(title)); }

    int left() { return (width - W) / 2; }

    static int text() { return 0xFF000000 | Theme.current().text(); }
    static int muted() { return 0xFF000000 | Theme.current().muted(); }
    static int accent() {
        return 0xFF000000 | (Config.get().matchAccent ? Config.get().color() : Theme.current().accent());
    }

    void panel(GuiGraphics g, int top, int h, String subtitle) {
        Config c = Config.get();
        int x = left(), r = c.radius;
        // soft drop shadow
        for (int i = 3; i >= 1; i--)
            Glass.fill(g, x - i, top - i + 3, W + i * 2, h + i * 2, r + i, 0x14000000);
        Glass.fill(g, x, top, W, h, r, Glass.argb(Theme.current().tint(), c.opacity));
        if (c.sheen) {
            for (int i = 0; i < 4; i++)
                Glass.fill(g, x + 1, top + 1, W - 2, 34 - i * 8, Math.max(0, r - 1), 0x07FFFFFF);
        }
        Glass.rim(g, x, top, W, h, r, 0.65f);
        g.drawString(font, title, x + 14, top + 11, text(), false);
        g.drawString(font, subtitle, x + 14, top + 23, muted(), false);
    }

    /** A smaller pane of glass for rows and buttons. */
    void card(GuiGraphics g, int x, int y, int w, int h, boolean hover) {
        int r = Math.max(0, Config.get().radius - 3);
        Glass.fill(g, x, y, w, h, r, Glass.argb(0xFFFFFF, hover ? 0.20f : 0.09f));
        Glass.rim(g, x, y, w, h, r, hover ? 0.55f : 0.25f);
    }

    void toggle(GuiGraphics g, int x, int y, boolean on) {
        Glass.fill(g, x, y, 24, 12, 6, on ? accent() : Glass.argb(0x808899, 0.6f));
        Glass.fill(g, on ? x + 13 : x + 1, y + 1, 10, 10, 5, 0xFFFFFFFF);
    }

    static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        if (Config.get().blur) renderBlurredBackground(g);
        g.fill(0, 0, width, height, 0x40000000);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (Lumen.menuKey.matches(event)) {
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
