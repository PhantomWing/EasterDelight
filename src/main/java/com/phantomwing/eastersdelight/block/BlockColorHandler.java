package com.phantomwing.eastersdelight.block;

import com.phantomwing.eastersdelight.block.custom.DyedEggBlock;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;

public class BlockColorHandler {
    public static void registerBlockColors() {
        ColorProviderRegistry.BLOCK.register((state, view, pos, tintIndex) -> switch (tintIndex) {
            case 0 -> state.getValue(DyedEggBlock.BASE_COLOR).getFireworkColor();
            case 1 -> state.getValue(DyedEggBlock.PATTERN_COLOR).getFireworkColor();
            default -> -1; // No tint
        }, ModBlocks.DYED_EGG);
    }
}
