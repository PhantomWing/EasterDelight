package com.phantomwing.eastersdelight.block;

import com.phantomwing.eastersdelight.EastersDelight;
import com.phantomwing.eastersdelight.block.custom.BoiledEggBlock;
import com.phantomwing.eastersdelight.block.custom.DyedEggBlock;
import com.phantomwing.eastersdelight.block.custom.EggPainterBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class ModBlocks {
    public static final Block EGG_PAINTER = registerBlock("egg_painter",
            new EggPainterBlock(Block.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).forceSolidOn().pushReaction(PushReaction.DESTROY).noOcclusion()));
    public static final Block DYED_EGG = registerBlock("dyed_egg", new DyedEggBlock(eggProperties()));
    public static final Block BOILED_EGG = registerBlock("boiled_egg", new BoiledEggBlock(eggProperties()));

    /** Shared by every egg, so a placed boiled egg feels identical to a Dyed Egg to break and walk on. */
    private static Block.Properties eggProperties() {
        return Block.Properties.of().noOcclusion().forceSolidOn().strength(0.5F)
                .mapColor(MapColor.SAND).sound(SoundType.METAL).pushReaction(PushReaction.DESTROY);
    }

    private static Block registerBlock(String name, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID, name), block);
    }

    public static void register() {
        EastersDelight.LOGGER.info("Registering blocks for " + EastersDelight.MOD_ID);
    }
}
