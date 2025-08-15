package net.pixeldreamstudios.unidentifieditems;

import net.fabricmc.api.ModInitializer;
import net.pixeldreamstudios.unidentifieditems.config.UnidentifiedItemsConfig;
import net.pixeldreamstudios.unidentifieditems.loot.UnidentifiedLootHandler;
import net.pixeldreamstudios.unidentifieditems.loot.UnidentifiedLootRegistry;
import net.pixeldreamstudios.unidentifieditems.registry.ModItemGroups;
import net.pixeldreamstudios.unidentifieditems.registry.ModItems;
import net.pixeldreamstudios.unidentifieditems.util.UnidentifiedCommands;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UnidentifiedItems implements ModInitializer {
	public static final String MOD_ID = "unidentified-items";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		UnidentifiedItemsConfig.load();
		UnidentifiedLootRegistry.register();
		UnidentifiedLootHandler.register();
		UnidentifiedCommands.register();
		ModItems.register();
		ModItemGroups.register();
	}
}
