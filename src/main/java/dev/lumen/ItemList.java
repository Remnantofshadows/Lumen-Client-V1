package dev.lumen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/** Item filters: item ids, or ANY_SWORD for the whole sword tag. */
public final class ItemList {
    public static final String ANY_SWORD = "#swords";

    public static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static boolean matches(List<String> list, ItemStack held) {
        return list.contains(id(held)) || (list.contains(ANY_SWORD) && held.is(ItemTags.SWORDS));
    }

    public static String label(String entry) {
        if (entry.equals(ANY_SWORD)) return "Any sword";
        if (entry.equals("minecraft:air")) return "Empty hand";
        return entry.substring(entry.indexOf(':') + 1).replace('_', ' ');
    }
}
