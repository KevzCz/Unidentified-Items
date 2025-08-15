package net.pixeldreamstudios.unidentifieditems.loot;

import net.minecraft.loot.function.LootFunctionType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.pixeldreamstudios.unidentifieditems.UnidentifiedItems;

public class UnidentifiedLootRegistry {
    public static LootFunctionType UNIDENTIFIED_FUNCTION;

    public static void register() {
        UNIDENTIFIED_FUNCTION = Registry.register(
                Registries.LOOT_FUNCTION_TYPE,
                Identifier.of(UnidentifiedItems.MOD_ID, "apply_unidentified"),
                new LootFunctionType(ApplyUnidentifiedFunction.CODEC)
        );
    }
}
