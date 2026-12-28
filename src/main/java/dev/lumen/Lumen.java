package dev.lumen;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumen.gui.MenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Lumen implements ClientModInitializer {
    public static KeyMapping menuKey, spearKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("lumen", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.lumen.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_ALT, category));
        spearKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.lumen.spear", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));
        ClientTickEvents.START_CLIENT_TICK.register(SpearSwap::tick);
        ClientTickEvents.START_CLIENT_TICK.register(ShieldCracker::tick); // before Auto Swing
        ClientTickEvents.START_CLIENT_TICK.register(AutoSwing::tick);
        ClientTickEvents.START_CLIENT_TICK.register(WTap::tick); // after Auto Swing
        ClientTickEvents.START_CLIENT_TICK.register(JumpReset::tick);
        WTap.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new MenuScreen());
            }
        });
    }
}
