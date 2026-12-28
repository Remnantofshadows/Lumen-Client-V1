package dev.lumen.gui;

import dev.lumen.Config;

/** Colors are 0xRRGGBB; glass transparency comes from the opacity setting. */
record Theme(String name, int tint, int accent, int text, int muted) {
    static final Theme[] ALL = {
            new Theme("Midnight", 0x121624, 0x7C9CFF, 0xF4F6FF, 0xAAB2CC),
            new Theme("Frost", 0xE8F1FA, 0x1677E8, 0x101828, 0x46536B),
            new Theme("Aurora", 0x0D2B2C, 0x45E6B8, 0xEFFFFA, 0x9CCBC0),
            new Theme("Orchid", 0x2B1430, 0xFF5FD2, 0xFFF2FC, 0xD0A8C8),
            new Theme("Ember", 0x2C170E, 0xFF9F45, 0xFFF6EC, 0xD1B29C)};

    static Theme current() {
        return ALL[Math.floorMod(Config.get().theme, ALL.length)];
    }
}
