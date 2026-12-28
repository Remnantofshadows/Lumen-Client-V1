package dev.lumen.gui;

import dev.lumen.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;

public class HighlighterScreen extends BaseScreen {
    private static final int H = 188, BAR = 150;
    private static final int[][] PRESETS = { // hue, saturation in thousandths
            {881, 627}, {460, 750}, {540, 700}, {120, 800}, {750, 550}, {0, 0}};
    private static final String[] SLIDERS = {"Hue", "Saturation", "Brightness"};
    private int dragging = -1;

    HighlighterScreen() { super("Highlighter"); }

    private int top() { return (height - H) / 2; }
    private int barX() { return left() + 76; }
    private int barY(int i) { return top() + 44 + i * 18; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        Config c = Config.get();
        int x = left(), t = top();
        long loaded = minecraft.level == null ? 0
                : minecraft.level.players().stream().filter(p -> p != minecraft.player).count();
        panel(g, t, H, "Players loaded right now: " + loaded);

        float[] values = {c.hue, c.saturation, c.brightness};
        for (int i = 0; i < 3; i++) {
            g.drawString(font, SLIDERS[i], x + 12, barY(i) + 1, text(), false);
            for (int p = 0; p < BAR; p++) {
                float v = p / (float) BAR;
                int rgb = Mth.hsvToRgb(i == 0 ? v : c.hue, i == 1 ? v : i == 0 ? 0.8f : c.saturation,
                        i == 2 ? v : i == 0 ? 1f : c.brightness);
                g.fill(barX() + p, barY(i), barX() + p + 1, barY(i) + 10, 0xFF000000 | rgb);
            }
            int knob = barX() + (int) (values[i] * (BAR - 1));
            g.fill(knob - 1, barY(i) - 2, knob + 2, barY(i) + 12, text());
        }

        g.drawString(font, "Presets", x + 12, t + 105, text(), false);
        for (int i = 0; i < PRESETS.length; i++) {
            int rgb = Mth.hsvToRgb(PRESETS[i][0] / 1000f, PRESETS[i][1] / 1000f, 1f);
            g.fill(barX() + i * 22, t + 100, barX() + i * 22 + 18, t + 118, 0xFF000000 | rgb);
        }

        g.drawString(font, "Rainbow", x + 12, t + 130, text(), false);
        toggle(g, barX(), t + 128, c.rainbow);
        g.drawString(font, "Preview", x + 12, t + 150, text(), false);
        g.fill(barX(), t + 148, barX() + BAR, t + 160, 0xFF000000 | c.color());
        g.drawString(font, "< Back", x + 12, t + 170, inside(mx, my, x + 8, t + 166, 50, 16) ? text() : muted(), false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int t = top();
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        for (int i = 0; i < 3; i++) {
            if (inside(mx, my, barX(), barY(i) - 2, BAR, 14)) {
                dragging = i;
                set(mx);
                return true;
            }
        }
        for (int i = 0; i < PRESETS.length; i++) {
            if (inside(mx, my, barX() + i * 22, t + 100, 18, 18)) {
                Config c = Config.get();
                c.hue = PRESETS[i][0] / 1000f;
                c.saturation = PRESETS[i][1] / 1000f;
                c.brightness = 1f;
                c.rainbow = false;
                return true;
            }
        }
        if (inside(mx, my, barX(), t + 128, 24, 12)) {
            Config.get().rainbow = !Config.get().rainbow;
            return true;
        }
        if (inside(mx, my, left() + 8, t + 166, 50, 16)) {
            minecraft.setScreen(new MenuScreen());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void set(double mx) {
        float v = Mth.clamp((float) ((mx - barX()) / (BAR - 1)), 0f, 1f);
        Config c = Config.get();
        if (dragging == 0) { c.hue = v; c.rainbow = false; }
        else if (dragging == 1) c.saturation = v;
        else if (dragging == 2) c.brightness = v;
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
