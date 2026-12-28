package dev.lumen.gui;

import dev.lumen.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;

public class ThemeScreen extends BaseScreen {
    private static final int H = 236, BAR = 130;
    private static final String[] TOGGLES = {"Background blur", "Glass sheen", "Compact rows", "Accent = highlight color"};
    private int dragging = -1;

    ThemeScreen() { super("Theme"); }

    private int top() { return topFor(H); }
    private int barX() { return left() + 104; }

    private boolean value(int i) {
        Config c = Config.get();
        return i == 0 ? c.blur : i == 1 ? c.sheen : i == 2 ? c.compact : c.matchAccent;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        Config c = Config.get();
        int x = left(), t = top();
        panel(g, t, H, "Theme: " + Theme.current().name());

        for (int i = 0; i < Theme.ALL.length; i++) {
            int sx = x + 14 + i % 5 * 48, sy = t + 38 + i / 5 * 28;
            boolean selected = Theme.current() == Theme.ALL[i];
            card(g, sx, sy, 40, 24, selected || inside(mx, my, sx, sy, 40, 24));
            Glass.fill(g, sx + 6, sy + 5, 14, 14, 7, 0xFF000000 | Theme.ALL[i].tint());
            Glass.fill(g, sx + 20, sy + 5, 14, 14, 7, 0xFF000000 | Theme.ALL[i].accent());
            if (selected) g.fill(sx + 12, sy + 24, sx + 28, sy + 26, accent());
        }

        float[] values = {(c.opacity - 0.2f) / 0.75f, c.radius / 16f};
        String[] labels = {"Opacity", "Corners"};
        for (int i = 0; i < 2; i++) {
            int y = t + 100 + i * 18;
            g.drawString(font, labels[i], x + 14, y, text(), false);
            Glass.fill(g, barX(), y + 2, BAR, 4, 2, Glass.argb(0x808899, 0.6f));
            Glass.fill(g, barX() + Math.round(values[i] * (BAR - 10)), y - 1, 10, 10, 5, accent());
        }

        for (int i = 0; i < TOGGLES.length; i++) {
            int y = t + 138 + i * 18;
            g.drawString(font, TOGGLES[i], x + 14, y + 2, text(), false);
            toggle(g, x + W - 40, y, value(i));
        }
        card(g, x + 12, t + 212, 48, 17, inside(mx, my, x + 12, t + 212, 48, 17));
        g.drawCenteredString(font, "Back", x + 36, t + 217, text());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = left(), t = top();
        Config c = Config.get();
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        for (int i = 0; i < Theme.ALL.length; i++) {
            if (inside(mx, my, x + 14 + i % 5 * 48, t + 38 + i / 5 * 28, 40, 24)) { c.theme = i; return true; }
        }
        for (int i = 0; i < 2; i++) {
            if (inside(mx, my, barX(), t + 98 + i * 18, BAR, 14)) {
                dragging = i;
                set(mx);
                return true;
            }
        }
        for (int i = 0; i < TOGGLES.length; i++) {
            if (inside(mx, my, x + W - 40, t + 138 + i * 18, 24, 12)) {
                if (i == 0) c.blur = !c.blur;
                else if (i == 1) c.sheen = !c.sheen;
                else if (i == 2) c.compact = !c.compact;
                else c.matchAccent = !c.matchAccent;
                return true;
            }
        }
        if (inside(mx, my, x + 12, t + 186, 48, 17)) {
            minecraft.setScreen(new MenuScreen());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void set(double mx) {
        float v = Mth.clamp((float) ((mx - barX() - 5) / (BAR - 10)), 0f, 1f);
        if (dragging == 0) Config.get().opacity = 0.2f + v * 0.75f;
        else if (dragging == 1) Config.get().radius = Math.round(v * 16);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging < 0) return super.mouseDragged(event, dx, dy);
        set(event.x());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = -1;
        return super.mouseReleased(event);
    }
}
