package dev.lumen.gui;

import dev.lumen.Config;
import dev.lumen.Lumen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

abstract class BaseScreen extends Screen {
    static final int W = 260;

    BaseScreen(String title) { super(Component.literal(title)); }

    private int panelH;
    private boolean moving;
    private double grabX, grabY;

    int left() { return clamp((width - W) / 2 + Config.get().menuX, width - W); }

    int topFor(int h) { return clamp((height - h) / 2 + Config.get().menuY, height - h); }

    private static int clamp(int value, int max) { return Math.max(0, Math.min(value, Math.max(0, max))); }

    static int text() { return 0xFF000000 | Theme.current().text(); }
    static int muted() { return 0xFF000000 | Theme.current().muted(); }
    static int accent() {
        return 0xFF000000 | (Config.get().matchAccent ? Config.get().color() : Theme.current().accent());
    }

    void panel(GuiGraphics g, int top, int h, String subtitle) {
        panelH = h;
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
        card(g, x + W - 22, top + 10, 14, 18, moving);
        for (int dot = 0; dot < 6; dot++) { // grip dots
            int dx = x + W - 18 + dot % 2 * 4, dy = top + 14 + dot / 2 * 4;
            g.fill(dx, dy, dx + 2, dy + 2, muted());
        }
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
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int x = left(), y = topFor(panelH);
        if (event.button() == 0 && inside(event.x(), event.y(), x + W - 22, y + 10, 14, 18)) {
            moving = true;
            grabX = event.x() - x;
            grabY = event.y() - y;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!moving) return super.mouseDragged(event, dx, dy);
        Config c = Config.get();
        c.menuX = clamp((int) (event.x() - grabX), width - W) - (width - W) / 2;
        c.menuY = clamp((int) (event.y() - grabY), height - panelH) - (height - panelH) / 2;
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (moving) Config.save();
        moving = false;
        return super.mouseReleased(event);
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
