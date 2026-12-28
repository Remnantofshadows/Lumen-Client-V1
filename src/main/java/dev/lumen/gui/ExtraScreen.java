package dev.lumen.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumen.Config;
import dev.lumen.Lumen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.lwjgl.glfw.GLFW;

/** Settings for Shieldcracker (stuns) and Spear Swap (keybind). */
public class ExtraScreen extends BaseScreen {
    private static final int H = 90;
    private final boolean spear;
    private boolean listening;

    private ExtraScreen(String title, boolean spear) {
        super(title);
        this.spear = spear;
    }

    static ExtraScreen shield() { return new ExtraScreen("Shieldcracker", false); }
    static ExtraScreen spear() { return new ExtraScreen("Spear Swap", true); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int x = left(), t = topFor(H);
        panel(g, t, H, spear ? "Press the key to lunge" : "Stuns: hit twice at once");
        g.drawString(font, spear ? "Keybind" : "Stuns", x + 14, t + 43, text(), false);
        if (spear) {
            String label = listening ? "Press a key..." : Lumen.spearKey.isUnbound() ? "Not set"
                    : Lumen.spearKey.getTranslatedKeyMessage().getString();
            card(g, x + W - 126, t + 38, 112, 18, listening);
            g.drawCenteredString(font, label, x + W - 70, t + 43, text());
        } else {
            toggle(g, x + W - 40, t + 41, Config.get().stuns);
        }
        card(g, x + 12, t + 66, 48, 16, inside(mx, my, x + 12, t + 66, 48, 16));
        g.drawCenteredString(font, "Back", x + 36, t + 70, text());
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
        int x = left(), t = topFor(H);
        if (event.button() == 0) {
            if (spear && inside(mx, my, x + W - 126, t + 38, 112, 18)) { listening = true; return true; }
            if (!spear && inside(mx, my, x + W - 40, t + 41, 24, 12)) {
                Config.get().stuns = !Config.get().stuns;
                return true;
            }
            if (inside(mx, my, x + 12, t + 66, 48, 16)) {
                minecraft.setScreen(new MenuScreen());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
