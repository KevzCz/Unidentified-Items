package net.pixeldreamstudios.unidentifieditems.loot;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

public class UnidentifiedLootHandler {

    public static void register() {
        LootTableEvents.MODIFY.register((id, tableBuilder, source, registries) ->
                tableBuilder.modifyPools(pool -> pool.apply(ApplyUnidentifiedFunction.builder()))
        );
    }
}
