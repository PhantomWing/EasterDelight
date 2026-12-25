package com.phantomwing.eastersdelight;

import com.phantomwing.eastersdelight.block.BlockColorHandler;
import com.phantomwing.eastersdelight.item.DyedEggCrumbs;
import com.phantomwing.eastersdelight.item.DyedEggTints;
import com.phantomwing.eastersdelight.screen.EggPainterScreen;
import net.fabricmc.api.ClientModInitializer;
import com.phantomwing.eastersdelight.screen.ModMenuTypes;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.packs.PackType;

public class EastersDelightClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenuTypes.EGG_PAINTER, EggPainterScreen::new);

        BlockColorHandler.registerBlockColors();
        DyedEggTints.registerSource();
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(DyedEggTints.ID, new DyedEggTints());
        ParticleProviderRegistry.getInstance().register(ParticleTypes.ITEM, new DyedEggCrumbs());

        // 26.1: BlockRenderLayerMap was removed from fabric-api. For blocks with custom JSON
        // models that need cutout rendering (like our DyedEggBlock), the render type can be
        // declared in the model JSON via the "render_type" field.
    }
}
