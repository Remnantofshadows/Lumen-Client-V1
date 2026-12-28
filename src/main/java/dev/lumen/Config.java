package dev.lumen;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lumen.json");
    private static Config instance = new Config();

    public boolean highlighter = false;
    // Default: orchid pink (#FF5FD2), which stands out against grass, stone, water and sky
    public float hue = 0.881f, saturation = 0.627f, brightness = 1.0f;
    public boolean rainbow = false;

    // Not saved: always off after a restart
    public transient boolean autoSwing = false, aimAssist = false, shieldCracker = false, jumpReset = false, spearSwap = false, wTap = false;
    public boolean protectListed = true;

    public List<String> swingItems = new ArrayList<>(List.of(ItemList.ANY_SWORD));
    public List<String> aimItems = new ArrayList<>(List.of(ItemList.ANY_SWORD));
    public static final String[] FOCUS = {"Head", "Center", "Legs", "Silent"};
    public int aimFocus = 1;
    public float aimSpeed = 90; // degrees per second, 30 to 360

    public float swingRange = 3; // blocks, 1 to 5
    public boolean preferCrits = true, stuns = false, reachSwap = false, sTap = false;

    // Menu appearance
    public int menuX = 0, menuY = 0; // offset from the screen center
    public int theme = 0;
    public float opacity = 0.55f;
    public int radius = 10;
    public boolean blur = true, sheen = true, compact = false, matchAccent = false;

    public static Config get() { return instance; }

    /** Highlight color as 0xRRGGBB. */
    public int color() {
        float h = rainbow ? (System.currentTimeMillis() % 6000L) / 6000f : hue;
        return Mth.hsvToRgb(h, saturation, brightness) & 0xFFFFFF;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config read = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (read != null) instance = read;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[Lumen] Could not load config: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(instance));
        } catch (IOException e) {
            System.err.println("[Lumen] Could not save config: " + e.getMessage());
        }
    }
}
