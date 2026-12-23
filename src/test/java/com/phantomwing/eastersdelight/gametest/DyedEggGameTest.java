package com.phantomwing.eastersdelight.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.phantomwing.eastersdelight.block.ModBlocks;
import com.phantomwing.eastersdelight.block.custom.DyedEggBlock;
import com.phantomwing.eastersdelight.component.EggPattern;
import com.phantomwing.eastersdelight.component.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Dyed Eggs placed in the world. */
public final class DyedEggGameTest {
    private DyedEggGameTest() {
    }

    /**
     * Minecraft checks every variant against every state, so a property that never changes the model makes loading
     * slower for nothing, and a mod that adds dye colors leaves the new ones without a model.
     */
    public static void blockstateListsOnlyWhatPicksAModel(GameTestHelper helper) {
        JsonObject variants = TestCompat.blockstate("dyed_egg").getAsJsonObject("variants");
        Map<String, Boolean> changesModel = new TreeMap<>();
        Map<String, Map<String, JsonElement>> modelsWithout = new HashMap<>();
        for (Map.Entry<String, JsonElement> variant : variants.entrySet()) {
            Map<String, String> properties = new TreeMap<>();
            for (String pair : variant.getKey().split(",")) {
                properties.put(pair.substring(0, pair.indexOf('=')), pair.substring(pair.indexOf('=') + 1));
            }
            for (String property : properties.keySet()) {
                Map<String, String> others = new TreeMap<>(properties);
                others.remove(property);
                JsonElement model = modelsWithout.computeIfAbsent(property, name -> new HashMap<>())
                        .putIfAbsent(others.toString(), variant.getValue());
                changesModel.merge(property, model != null && !model.equals(variant.getValue()), Boolean::logicalOr);
            }
        }
        changesModel.forEach((property, changes) -> TestCompat.assertTrue(helper, changes,
                "the Dyed Egg's blockstate lists " + property + ", which never changes its model"));

        long unmatched = ModBlocks.DYED_EGG.get().getStateDefinition().getPossibleStates().stream()
                .filter(state -> !variants.has("egg_pattern=" + state.getValue(DyedEggBlock.EGG_PATTERN).getSerializedName()
                        + ",facing=" + state.getValue(DyedEggBlock.FACING).getSerializedName()
                        + ",patterned=" + state.getValue(DyedEggBlock.PATTERNED)))
                .count();
        TestCompat.assertTrue(helper, unmatched == 0, unmatched + " Dyed Egg states have no model");
        helper.succeed();
    }

    public static void aBrokenDyedEggKeepsItsDesign(GameTestHelper helper) {
        BlockPos egg = new BlockPos(0, 3, 0);
        helper.setBlock(egg.below(), Blocks.STONE);
        helper.setBlock(egg, ModBlocks.DYED_EGG.get().defaultBlockState()
                .setValue(DyedEggBlock.BASE_COLOR, DyeColor.PINK)
                .setValue(DyedEggBlock.PATTERNED, true)
                .setValue(DyedEggBlock.EGG_PATTERN, EggPattern.CREEPER)
                .setValue(DyedEggBlock.PATTERN_COLOR, DyeColor.GREEN));

        List<ItemStack> drops = TestCompat.drops(helper.getLevel(), helper.absolutePos(egg));
        TestCompat.assertTrue(helper, drops.size() == 1, "expected one Dyed Egg, dropped " + drops);
        ItemStack drop = drops.getFirst();
        TestCompat.assertTrue(helper, drop.get(DataComponents.BASE_COLOR) == DyeColor.PINK
                && drop.get(ModDataComponents.EGG_PATTERN) == EggPattern.CREEPER
                && drop.get(ModDataComponents.PATTERN_COLOR) == DyeColor.GREEN, "the dropped egg lost its design: " + drop.getComponents());
        TestCompat.assertTrue(helper, TestCompat.sameItemAndData(drop, TestCompat.pickBlock(helper.getLevel(), helper.absolutePos(egg))),
                "picking the egg gives another design than breaking it");
        helper.succeed();
    }
}
