package net.pixeldreamstudios.unidentifieditems.registry;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.pixeldreamstudios.unidentifieditems.UnidentifiedItems;
import net.pixeldreamstudios.unidentifieditems.item.IdentifyScrollItem;

public final class ModItems {
    public static final Item IDENTIFY_SCROLL = register("identify_scroll",
            new IdentifyScrollItem(new Item.Settings().maxCount(16)));

    private static Item register(String path, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(UnidentifiedItems.MOD_ID, path), item);
    }

    public static void register() {
        // no-op; just loads class to trigger static init if you prefer
    }
}
