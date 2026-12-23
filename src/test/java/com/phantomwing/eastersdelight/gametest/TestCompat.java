package com.phantomwing.eastersdelight.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.phantomwing.eastersdelight.EastersDelight;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Stream;

/**
 * The calls a test makes whose shape differs between Minecraft versions or modloaders, behind one signature, so
 * the test bodies copy across lines unchanged.
 */
public final class TestCompat {
    private TestCompat() {
    }

    /** A blockstate file of the mod, which a server never loads itself. */
    public static JsonObject blockstate(String block) {
        return asset("blockstates", block + ".json");
    }

    /** An item's model file, which a server never loads either. */
    public static JsonObject itemModel(String item) {
        return asset("models", "item", item + ".json");
    }

    private static JsonObject asset(String... path) {
        String[] file = Stream.concat(Stream.of("assets", EastersDelight.MOD_ID), Stream.of(path)).toArray(String[]::new);
        try (Reader reader = Files.newBufferedReader(ModList.get().getModFileById(EastersDelight.MOD_ID).getFile()
                .findResource(file))) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** A Dyed Egg as this version of Minecraft saves it in a chest or an inventory. */
    public static ItemStack savedDyedEgg(ServerLevel level, String dye, String pattern, String patternDye) {
        return ItemStack.parse(level.registryAccess(), tag("{id:\"eastersdelight:dyed_egg\",count:1,components:{"
                + "\"minecraft:base_color\":\"" + dye + "\",\"eastersdelight:egg_pattern\":\"" + pattern
                + "\",\"eastersdelight:pattern_color\":\"" + patternDye + "\"}}")).orElseThrow();
    }

    /** A placed Dyed Egg as this version of Minecraft saves it in a chunk. */
    public static BlockState savedPlacedDyedEgg(ServerLevel level, String dye, String pattern, String patternDye) {
        return NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK), tag("{Name:\"eastersdelight:dyed_egg\",Properties:{"
                + "base_color:\"" + dye + "\",egg_pattern:\"" + pattern + "\",facing:\"north\",pattern_color:\""
                + patternDye + "\",patterned:\"true\"}}"));
    }

    private static CompoundTag tag(String snbt) {
        try {
            return TagParser.parseTag(snbt);
        } catch (CommandSyntaxException e) {
            throw new IllegalArgumentException(snbt, e);
        }
    }

    /** What a block drops when broken by hand. */
    public static List<ItemStack> drops(ServerLevel level, BlockPos pos) {
        return Block.getDrops(level.getBlockState(pos), level, pos, level.getBlockEntity(pos));
    }

    /** The stack picking a block with the middle button gives. */
    public static ItemStack pickBlock(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock().getCloneItemStack(level, pos, state);
    }

    /** Whether two stacks are the same item with the same data, as stacking asks. */
    public static boolean sameItemAndData(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameComponents(first, second);
    }

    /** Fails the test unless {@code condition} holds. {@code GameTestHelper.assertTrue} takes only a Component from 1.21.5. */
    public static void assertTrue(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, message);
    }
}
