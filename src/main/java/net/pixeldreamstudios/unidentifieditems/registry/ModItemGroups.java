package net.pixeldreamstudios.unidentifieditems.registry;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.pixeldreamstudios.unidentifieditems.UnidentifiedItems;

public final class ModItemGroups {

    public static final ItemGroup GROUP = Registry.register(
            Registries.ITEM_GROUP,
            Identifier.of(UnidentifiedItems.MOD_ID, "general"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ModItems.IDENTIFY_SCROLL))
                    .displayName(Text.translatable("itemGroup.unidentified_items"))
                    .entries((ctx, entries) -> {
                        entries.add(ModItems.IDENTIFY_SCROLL);
                        // add more mod items here later
                    })
                    .build()
    );

    public static void register() { /* class load only */ }
}
