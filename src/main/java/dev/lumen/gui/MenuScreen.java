package dev.lumen.gui;

import dev.lumen.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class MenuScreen extends BaseScreen {
    /** One row in the menu. Add new utilities to MODULES. settings may be null. */
    record Entry(String name, String info, BooleanSupplier enabled, Runnable flip, Supplier<BaseScreen> settings) {}

    private static final List<Entry> MODULES = List.of(
            new Entry("Highlighter", "Outline players through walls",
                    () -> Config.get().highlighter,
                    () -> Config.get().highlighter = !Config.get().highlighter,
                    HighlighterScreen::new),
            new Entry("Auto Swing", "Clicks NPCs in your crosshair",
                    () -> Config.get().autoSwing,
                    () -> Config.get().autoSwing = !Config.get().autoSwing,
                    ModuleScreen::swing),
            new Entry("Aim Assist", "Helps you aim at NPCs",
                    () -> Config.get().aimAssist,
                    () -> Config.get().aimAssist = !Config.get().aimAssist,
                    ModuleScreen::aim),
            new Entry("Shieldcracker", "Axe hit on blocking targets",
                    () -> Config.get().shieldCracker,
                    () -> Config.get().shieldCracker = !Config.get().shieldCracker,
                    ExtraScreen::shield),
            new Entry("Auto Jump Reset", "Jumps when an entity hits you",
                    () -> Config.get().jumpReset,
                    () -> Config.get().jumpReset = !Config.get().jumpReset,
                    null),
            new Entry("Spear Swap", "Lunge or reach swap on a key",
                    () -> Config.get().spearSwap,
                    () -> Config.get().spearSwap = !Config.get().spearSwap,
                    ExtraScreen::spear),
            new Entry("W-Tap", "Resets sprint after a hit",
                    () -> Config.get().wTap,
                    () -> Config.get().wTap = !Config.get().wTap,
                    ExtraScreen::wTap),
            new Entry("Protect Players", "Combat modules skip real players",
                    () -> Config.get().protectListed,
                    () -> Config.get().protectListed = !Config.get().protectListed,
                    null));

    public MenuScreen() { super("Lumen"); }

    private int rowHeight() {
        boolean tooTall = 46 + MODULES.size() * 38 > height - 8;
        return Config.get().compact || tooTall ? 20 : 34;
    }
    private int panelHeight() { return 46 + MODULES.size() * (rowHeight() + gap()); }
    private int gap() { return rowHeight() < 34 ? 2 : 4; }
    private int top() { return topFor(panelHeight()); }
    private int themeX() { return left() + W - 80; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        panel(g, top(), panelHeight(), "Utilities & quality of life");
        card(g, themeX(), top() + 10, 52, 18, inside(mx, my, themeX(), top() + 10, 52, 18));
        g.drawCenteredString(font, "Theme", themeX() + 26, top() + 15, text());

        int x = left() + 8, y = top() + 40, h = rowHeight();
        for (Entry m : MODULES) {
            card(g, x, y, W - 16, h, inside(mx, my, x, y, W - 16, h));
            g.drawString(font, m.name(), x + 9, h > 20 ? y + 8 : y + 6, text(), false);
            if (h > 20) g.drawString(font, m.info(), x + 9, y + 20, muted(), false);
            if (m.settings() != null) g.drawString(font, "\u2699", x + W - 62, y + h / 2 - 4, muted(), false);
            toggle(g, x + W - 48, y + h / 2 - 6, m.enabled().getAsBoolean());
            y += h + gap();
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && inside(event.x(), event.y(), themeX(), top() + 10, 52, 18)) {
            minecraft.setScreen(new ThemeScreen());
            return true;
        }
        int x = left() + 8, y = top() + 40, h = rowHeight();
        for (Entry m : MODULES) {
            if (inside(event.x(), event.y(), x, y, W - 16, h)) {
                boolean gear = inside(event.x(), event.y(), x + W - 68, y, 18, h);
                if (m.settings() != null && (gear || event.button() == 1)) minecraft.setScreen(m.settings().get());
                else if (event.button() == 0) m.flip().run();
                return true;
            }
            y += h + gap();
        }
        return super.mouseClicked(event, doubleClick);
    }
}
