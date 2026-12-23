package com.phantomwing.eastersdelight.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.phantomwing.eastersdelight.block.ModBlocks;
import com.phantomwing.eastersdelight.block.custom.DyedEggBlock;
import com.phantomwing.eastersdelight.component.EggPattern;
import com.phantomwing.eastersdelight.component.ModDataComponents;
import com.phantomwing.eastersdelight.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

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

    /** The dyes are tints, so the item's model has one entry per pattern, whatever dyes a mod adds. */
    public static void itemModelListsNoDyes(GameTestHelper helper) {
        JsonArray overrides = TestCompat.itemModel("dyed_egg").getAsJsonArray("overrides");
        TestCompat.assertTrue(helper, overrides.size() == EggPattern.values().length + 1,
                "expected a plain egg and one per pattern, the Dyed Egg's model lists " + overrides.size());
        for (JsonElement override : overrides) {
            JsonObject predicate = override.getAsJsonObject().getAsJsonObject("predicate");
            for (String color : List.of("eastersdelight:base_color", "eastersdelight:pattern_color")) {
                TestCompat.assertTrue(helper, !predicate.has(color) || predicate.get(color).getAsFloat() == 0,
                        "the Dyed Egg's model picks by dye: " + override);
            }
        }
        helper.succeed();
    }

    /** Eggs in a world saved by any earlier version: their dyes and pattern are kept by these names. */
    public static void savedDyedEggsKeepTheirDesign(GameTestHelper helper) {
        List<String> dyes = List.of("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
                "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");
        List<String> patterns = List.of("stripes", "stripes_2", "stripes_3", "dipped", "split", "waves", "dots",
                "petals", "creeper", "heart", "blocks");
        for (int i = 0; i < dyes.size() * patterns.size(); i++) {
            String dye = dyes.get(i % dyes.size());
            String pattern = patterns.get(i % patterns.size());
            String patternDye = dyes.get((i + 1 + i / dyes.size()) % dyes.size());
            String design = dye + " with " + patternDye + " " + pattern;

            ItemStack egg = TestCompat.savedDyedEgg(helper.getLevel(), dye, pattern, patternDye);
            TestCompat.assertTrue(helper, egg.is(ModItems.DYED_EGG.get())
                    && egg.get(DataComponents.BASE_COLOR).getName().equals(dye)
                    && egg.get(ModDataComponents.EGG_PATTERN).getName().equals(pattern)
                    && egg.get(ModDataComponents.PATTERN_COLOR).getName().equals(patternDye),
                    "a saved egg, " + design + ", loads as " + egg.getComponents());

            BlockState placed = TestCompat.savedPlacedDyedEgg(helper.getLevel(), dye, pattern, patternDye);
            TestCompat.assertTrue(helper, placed.is(ModBlocks.DYED_EGG.get()) && placed.getValue(DyedEggBlock.PATTERNED)
                    && placed.getValue(DyedEggBlock.BASE_COLOR).getName().equals(dye)
                    && placed.getValue(DyedEggBlock.EGG_PATTERN).getName().equals(pattern)
                    && placed.getValue(DyedEggBlock.PATTERN_COLOR).getName().equals(patternDye),
                    "a saved placed egg, " + design + ", loads as " + placed);
        }
        helper.succeed();
    }

    /** Every dye there is, a dye mod's too. */
    public static void aBrokenDyedEggKeepsItsDesign(GameTestHelper helper) {
        DyeColor[] dyes = DyeColor.values();
        for (DyeColor dye : dyes) {
            breakAndPick(helper, dye, EggPattern.values()[dye.ordinal() % EggPattern.values().length],
                    dyes[(dye.ordinal() + 1) % dyes.length]);
        }
        helper.succeed();
    }

    private static void breakAndPick(GameTestHelper helper, DyeColor dye, EggPattern pattern, DyeColor patternDye) {
        BlockPos egg = new BlockPos(0, 3, 0);
        helper.setBlock(egg.below(), Blocks.STONE);
        helper.setBlock(egg, ModBlocks.DYED_EGG.get().defaultBlockState()
                .setValue(DyedEggBlock.BASE_COLOR, dye)
                .setValue(DyedEggBlock.PATTERNED, true)
                .setValue(DyedEggBlock.EGG_PATTERN, pattern)
                .setValue(DyedEggBlock.PATTERN_COLOR, patternDye));

        List<ItemStack> drops = TestCompat.drops(helper.getLevel(), helper.absolutePos(egg));
        TestCompat.assertTrue(helper, drops.size() == 1, "expected one Dyed Egg, dropped " + drops);
        ItemStack drop = drops.getFirst();
        TestCompat.assertTrue(helper, drop.get(DataComponents.BASE_COLOR) == dye
                && drop.get(ModDataComponents.EGG_PATTERN) == pattern
                && drop.get(ModDataComponents.PATTERN_COLOR) == patternDye, "the dropped egg lost its design: " + drop.getComponents());
        TestCompat.assertTrue(helper, TestCompat.sameItemAndData(drop, TestCompat.pickBlock(helper.getLevel(), helper.absolutePos(egg))),
                "picking the egg gives another design than breaking it");
    }
}
