package dev.lumen.gui;

import dev.lumen.Config;
import dev.lumen.ItemList;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;
import java.util.List;

/** Settings for Auto Swing and Aim Assist: the item list, plus speed and focus for aiming. */
public class ModuleScreen extends BaseScreen {
    private static final int ROWS = 5, BAR = 130;
    private final boolean aim;
    private final List<String> items;
    private int scroll;
    private boolean dragging;

    private ModuleScreen(String title, List<String> items, boolean aim) {
        super(title);
        this.items = items;
        this.aim = aim;
    }

    static ModuleScreen swing() { return new ModuleScreen("Auto Swing", Config.get().swingItems, false); }
    static ModuleScreen aim() { return new ModuleScreen("Aim Assist", Config.get().aimItems, true); }

    private int panelHeight() { return 220; }
    private int top() { return topFor(panelHeight()); }
    private int listTop() { return top() + 92; }
    private int buttonY() { return listTop() + ROWS * 16 + 4; }
    private int barX() { return left() + 100; }

    private void button(GuiGraphics g, int x, int y, int w, String label, boolean active, int mx, int my) {
        card(g, x, y, w, 16, active || inside(mx, my, x, y, w, 16));
        g.drawCenteredString(font, label, x + w / 2, y + 4, active ? accent() : text());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        Config c = Config.get();
        int x = left(), t = top();
        panel(g, t, panelHeight(), "Active while holding these items");

        if (aim) {
            g.drawString(font, "Speed " + Math.round(c.aimSpeed) + "\u00B0/s", x + 14, t + 42, text(), false);
            Glass.fill(g, barX(), t + 44, BAR, 4, 2, Glass.argb(0x808899, 0.6f));
            int knob = Math.round((c.aimSpeed - 30) / 330f * (BAR - 10));
            Glass.fill(g, barX() + knob, t + 41, 10, 10, 5, accent());
            g.drawString(font, "Focus", x + 14, t + 64, text(), false);
            for (int i = 0; i < Config.FOCUS.length; i++)
                button(g, x + 60 + i * 47, t + 60, 45, Config.FOCUS[i], c.aimFocus == i, mx, my);
            g.drawString(font, "Items", x + 14, t + 82, muted(), false);
        }

        if (!aim) {
            g.drawString(font, "Range " + String.format("%.1f", c.swingRange), x + 14, t + 42, text(), false);
            Glass.fill(g, barX(), t + 44, BAR, 4, 2, Glass.argb(0x808899, 0.6f));
            Glass.fill(g, barX() + Math.round((c.swingRange - 1) / 4f * (BAR - 10)), t + 41, 10, 10, 5, accent());
            g.drawString(font, "Prefer", x + 14, t + 64, text(), false);
            button(g, x + 60, t + 60, 70, "Crits", c.preferCrits, mx, my);
            button(g, x + 134, t + 60, 70, "Sprint Hits", !c.preferCrits, mx, my);
            g.drawString(font, "Items", x + 14, t + 82, muted(), false);
        }

        if (items.isEmpty()) g.drawString(font, "No items: module stays idle", x + 14, listTop() + 4, muted(), false);
        for (int i = 0; i < ROWS && i + scroll < items.size(); i++) {
            int y = listTop() + i * 16;
            card(g, x + 12, y, W - 24, 15, inside(mx, my, x + 12, y, W - 24, 15));
            g.drawString(font, ItemList.label(items.get(i + scroll)), x + 18, y + 4, text(), false);
            g.drawString(font, "x", x + W - 24, y + 3, muted(), false);
        }

        button(g, x + 12, buttonY(), 114, "+ Held item", false, mx, my);
        button(g, x + W - 126, buttonY(), 114, "+ Any sword", false, mx, my);
        button(g, x + 12, buttonY() + 22, 48, "Back", false, mx, my);
    }

    private void add(String entry) {
        if (!items.contains(entry)) items.add(entry);
        scroll = Math.max(0, items.size() - ROWS);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = left(), t = top();
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        if (!aim) {
            if (inside(mx, my, barX(), t + 39, BAR, 14)) {
                dragging = true;
                setSlider(mx);
                return true;
            }
            if (inside(mx, my, x + 60, t + 60, 70, 16)) { Config.get().preferCrits = true; return true; }
            if (inside(mx, my, x + 134, t + 60, 70, 16)) { Config.get().preferCrits = false; return true; }
        }
        if (aim) {
            if (inside(mx, my, barX(), t + 39, BAR, 14)) {
                dragging = true;
                setSlider(mx);
                return true;
            }
            for (int i = 0; i < Config.FOCUS.length; i++) {
                if (inside(mx, my, x + 60 + i * 47, t + 60, 45, 16)) { Config.get().aimFocus = i; return true; }
            }
        }
        for (int i = 0; i < ROWS && i + scroll < items.size(); i++) {
            if (inside(mx, my, x + W - 30, listTop() + i * 16, 18, 15)) {
                items.remove(i + scroll);
                scroll = Mth.clamp(scroll, 0, Math.max(0, items.size() - ROWS));
                return true;
            }
        }
        if (inside(mx, my, x + 12, buttonY(), 114, 16)) {
            if (minecraft.player != null) add(ItemList.id(minecraft.player.getMainHandItem()));
            return true;
        }
        if (inside(mx, my, x + W - 126, buttonY(), 114, 16)) {
            add(ItemList.ANY_SWORD);
            return true;
        }
        if (inside(mx, my, x + 12, buttonY() + 22, 48, 16)) {
            minecraft.setScreen(new MenuScreen());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, items.size() - ROWS));
        return true;
    }

    private void setSlider(double mx) {
        float v = Mth.clamp((float) ((mx - barX() - 5) / (BAR - 10)), 0f, 1f);
        if (aim) Config.get().aimSpeed = 30 + v * 330;
        else Config.get().swingRange = 1 + Math.round(v * 40) / 10f;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.mouseDragged(event, dx, dy);
        setSlider(event.x());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }
}
