package com.phantomwing.eastersdelight;

import com.phantomwing.eastersdelight.recipe.ModRecipes;
import com.phantomwing.eastersdelight.block.ModBlocks;
import com.phantomwing.eastersdelight.item.ModItems;
import com.phantomwing.eastersdelight.screen.ModMenuTypes;
import com.phantomwing.eastersdelight.villager.ModVillagerTrades;
import com.phantomwing.eastersdelight.villager.ModVillagers;
import com.phantomwing.eastersdelight.utils.ComposterHelper;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EastersDelight implements ModInitializer {
    public static final String MOD_ID = "eastersdelight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        // Register the config file.
        EastersDelightConfig.register();

        // Items
        ModItems.registerModItems();
        ModBlocks.registerModBlocks();
        ModRecipes.register();

        // UI
        ModMenuTypes.register();

        // Villagers
        ModVillagers.register();
        ModVillagerTrades.register();

        ComposterHelper.register();
    }
}
