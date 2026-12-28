package dev.lumen.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumen.Config;
import dev.lumen.Lumen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.lwjgl.glfw.GLFW;

/** Settings for Shieldcracker (stuns), Spear Swap (keybind, mode) and W-Tap (S-Tap). */
public class ExtraScreen extends BaseScreen {
    private final boolean spear, wtap;
    private final int height_;
    private boolean listening;

    private ExtraScreen(String title, boolean spear, boolean wtap) {
        super(title);
        this.spear = spear;
        this.wtap = wtap;
        this.height_ = spear ? 112 : 90;
    }

    static ExtraScreen shield() { return new ExtraScreen("Shieldcracker", false, false); }
    static ExtraScreen spear() { return new ExtraScreen("Spear Swap", true, false); }
    static ExtraScreen wTap() { return new ExtraScreen("W-Tap", false, true); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int x = left(), t = topFor(height_);
        panel(g, t, height_, spear ? "Press the key to swap"
                : wtap ? "S-Tap: also tap backwards" : "Stuns: hit twice at once");
        g.drawString(font, spear ? "Keybind" : wtap ? "S-Tap" : "Stuns", x + 14, t + 43, text(), false);
        if (spear) {
            String label = listening ? "Press a key..." : Lumen.spearKey.isUnbound() ? "Not set"
                    : Lumen.spearKey.getTranslatedKeyMessage().getString();
            card(g, x + W - 126, t + 38, 112, 18, listening);
            g.drawCenteredString(font, label, x + W - 70, t + 43, text());
        } else {
            toggle(g, x + W - 40, t + 41, wtap ? Config.get().sTap : Config.get().stuns);
        }
        if (spear) {
            boolean reach = Config.get().reachSwap;
            g.drawString(font, "Mode", x + 14, t + 67, text(), false);
            card(g, x + W - 176, t + 62, 78, 18, !reach);
            g.drawCenteredString(font, "Swap Hit", x + W - 137, t + 67, reach ? text() : accent());
            card(g, x + W - 92, t + 62, 78, 18, reach);
            g.drawCenteredString(font, "Reach Swap", x + W - 53, t + 67, reach ? accent() : text());
        }
        int back = t + height_ - 24;
        card(g, x + 12, back, 48, 16, inside(mx, my, x + 12, back, 48, 16));
        g.drawCenteredString(font, "Back", x + 36, back + 4, text());
    }

    private void bind(InputConstants.Key key) {
        Lumen.spearKey.setKey(key);
        KeyMapping.resetMapping();
        minecraft.options.save();
        listening = false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!listening) return super.keyPressed(event);
        bind(event.key() == GLFW.GLFW_KEY_ESCAPE ? InputConstants.UNKNOWN : InputConstants.getKey(event));
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (listening) {
            bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            return true;
        }
        double mx = event.x(), my = event.y();
        int x = left(), t = topFor(height_);
        if (event.button() == 0) {
            if (spear && inside(mx, my, x + W - 126, t + 38, 112, 18)) { listening = true; return true; }
            if (!spear && inside(mx, my, x + W - 40, t + 41, 24, 12)) {
                if (wtap) Config.get().sTap = !Config.get().sTap;
                else Config.get().stuns = !Config.get().stuns;
                return true;
            }
            if (spear && inside(mx, my, x + W - 176, t + 62, 78, 18)) { Config.get().reachSwap = false; return true; }
            if (spear && inside(mx, my, x + W - 92, t + 62, 78, 18)) { Config.get().reachSwap = true; return true; }
            if (inside(mx, my, x + 12, t + height_ - 24, 48, 16)) {
                minecraft.setScreen(new MenuScreen());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
