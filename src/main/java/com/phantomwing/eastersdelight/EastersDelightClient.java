package com.phantomwing.eastersdelight;

import com.phantomwing.eastersdelight.item.DyedEggCrumbs;
import com.phantomwing.eastersdelight.item.DyedEggTints;
import com.phantomwing.eastersdelight.item.ModItems;
import com.phantomwing.eastersdelight.itemGroup.ModItemGroups;
import com.phantomwing.eastersdelight.screen.EggPainterScreen;
import net.fabricmc.api.ClientModInitializer;
import com.phantomwing.eastersdelight.item.ModItemProperties;
import com.phantomwing.eastersdelight.screen.ModMenuTypes;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.packs.PackType;

public class EastersDelightClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenuTypes.EGG_PAINTER, EggPainterScreen::new);

        ModItemProperties.register();
        ColorProviderRegistry.ITEM.register(DyedEggTints::getColor, ModItems.DYED_EGG.get());
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new DyedEggTints());
        ParticleFactoryRegistry.getInstance().register(ParticleTypes.ITEM, new DyedEggCrumbs());

        // UI
        ModItemGroups.register();
    }
}
