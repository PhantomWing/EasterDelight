package com.phantomwing.eastersdelight;

import com.phantomwing.eastersdelight.block.BlockColorHandler;
import com.phantomwing.eastersdelight.block.ModBlocks;
import com.phantomwing.eastersdelight.item.DyedEggCrumbs;
import com.phantomwing.eastersdelight.item.DyedEggTints;
import com.phantomwing.eastersdelight.screen.EggPainterScreen;
import net.fabricmc.api.ClientModInitializer;
import com.phantomwing.eastersdelight.screen.ModMenuTypes;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.packs.PackType;

public class EastersDelightClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenuTypes.EGG_PAINTER, EggPainterScreen::new);

        BlockColorHandler.registerBlockColors();
        DyedEggTints.registerSource();
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloader(DyedEggTints.ID, new DyedEggTints());
        ParticleFactoryRegistry.getInstance().register(ParticleTypes.ITEM, new DyedEggCrumbs());

        // Make sure dyed eggs are rendered correctly as a cutout.
        BlockRenderLayerMap.putBlocks(ChunkSectionLayer.CUTOUT,
                ModBlocks.DYED_EGG
        );
    }
}
