package com.phantomwing.eastersdelight.block;

import com.phantomwing.eastersdelight.EastersDelight;
import com.phantomwing.eastersdelight.block.custom.BoiledEggBlock;
import com.phantomwing.eastersdelight.block.custom.DyedEggBlock;
import com.phantomwing.eastersdelight.block.custom.EggPainterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EastersDelight.MOD_ID);

    // Blocks
    public static final DeferredBlock<Block> EGG_PAINTER = BLOCKS.register("egg_painter",
            () -> new EggPainterBlock(Block.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).forceSolidOn()
                    .pushReaction(PushReaction.DESTROY).noOcclusion()));
    public static final DeferredBlock<Block> DYED_EGG = BLOCKS.register("dyed_egg",
            () -> new DyedEggBlock(eggProperties()));
    public static final DeferredBlock<Block> BOILED_EGG = BLOCKS.register("boiled_egg",
            () -> new BoiledEggBlock(eggProperties()));

    /** Shared by every egg, so a placed boiled egg feels identical to a Dyed Egg to break and walk on. */
    private static Block.Properties eggProperties() {
        return Block.Properties.of().noOcclusion().forceSolidOn().strength(0.5F)
                .mapColor(MapColor.SAND).sound(SoundType.METAL).pushReaction(PushReaction.DESTROY);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
