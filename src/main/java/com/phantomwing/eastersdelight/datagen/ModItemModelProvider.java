package com.phantomwing.eastersdelight.datagen;

import com.google.gson.JsonObject;
import com.phantomwing.eastersdelight.EastersDelight;
import com.phantomwing.eastersdelight.block.ModBlocks;
import com.phantomwing.eastersdelight.component.EggPattern;
import com.phantomwing.eastersdelight.component.ModDataComponents;
import com.phantomwing.eastersdelight.item.DyedEggTints;
import com.phantomwing.eastersdelight.item.custom.DyedEggItem;
import com.phantomwing.eastersdelight.item.ModItems;
import com.phantomwing.eastersdelight.item.custom.EggPatternItem;
import com.phantomwing.eastersdelight.util.ItemUtils;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

public class ModItemModelProvider {
    public static void registerModels(ItemModelGenerators g) {
        // Items
        simpleItem(g, ModItems.BOILED_EGG);
        simpleItem(g, ModItems.BOILED_BROWN_EGG);
        simpleItem(g, ModItems.BOILED_BLUE_EGG);
        simpleItem(g, ModItems.EGG_SLICE);
        simpleItem(g, ModItems.CHOCOLATE_EGG);
        simpleItem(g, ModItems.BUNNY_COOKIE);
        easterEggItem(g, ModItems.DYED_EGG);
        eggPatternItem(g, ModItems.EGG_PATTERN);

        // Blocks
        simpleBlock2D(g, ModBlocks.EGG_PAINTER);
    }

    private static void eggPatternItem(ItemModelGenerators g, Item item) {
        // Check if item is of the correct type.
        if (!(item instanceof EggPatternItem)) {
            return;
        }

        List<SelectItemModel.SwitchCase<EggPattern>> modelCases = new ArrayList<>();

        // For each egg pattern, generate a separate item model that will be used as the override model.
        for (EggPattern pattern : EggPattern.values()) {
            // Generate the item model for this specific pattern.
            Identifier patternItemLoc = ItemUtils.getItemIdentifierWithPrefix(item, pattern.getName());
            ModelTemplates.FLAT_ITEM.create(patternItemLoc,
                    TextureMapping.layer0(new Material(ItemUtils.getItemIdentifierWithSuffix(item, pattern.getName()))), g.modelOutput);

            // Add override for this pattern, which will be added to the base item.
            ItemModel.Unbaked unbaked = ItemModelUtils.plainModel(patternItemLoc);
            modelCases.add(ItemModelUtils.when(pattern, unbaked));
        }

        // Add base item model with all cases. There is no plain egg_pattern texture, so an Egg Pattern
        // without a pattern shows the stripes one rather than the missing texture.
        ItemModel.Unbaked fallbackModel = ItemModelUtils.plainModel(
                ItemUtils.getItemIdentifierWithPrefix(item, EggPattern.STRIPES.getName()));
        g.itemModelOutput.accept(item, ItemModelUtils.select(new ComponentContents<>(ModDataComponents.EGG_PATTERN), fallbackModel, modelCases));
    }

    private static void easterEggItem(ItemModelGenerators g, Item item) {
        // Check if item is of the correct type.
        if (!(item instanceof DyedEggItem)) {
            return;
        }

        Identifier egg = ItemUtils.getItemIdentifier(item);
        Identifier painted = ItemUtils.getItemIdentifierWithSuffix(item, "painted");

        // The egg in one dye, its light and its dark shades a layer each: the blocks atlas splits the texture in two.
        // The dyes themselves are tints (DyedEggTints), not models: one per combination would be 2,657.
        JsonObject paintedTextures = new JsonObject();
        paintedTextures.addProperty("particle", egg.toString());
        paintedTextures.addProperty("layer0", egg.withSuffix("_light").toString());
        paintedTextures.addProperty("layer1", egg.withSuffix("_dark").toString());
        g.modelOutput.accept(painted, () -> model("minecraft:item/generated", paintedTextures));
        ItemModel.Unbaked paintedModel = ItemModelUtils.tintedModel(painted, new DyedEggTints.Source(0), new DyedEggTints.Source(1));

        // And with each pattern on it, in two layers more.
        List<SelectItemModel.SwitchCase<EggPattern>> patternCases = new ArrayList<>();
        for (EggPattern pattern : EggPattern.values()) {
            Identifier patterned = painted.withSuffix("_" + pattern.getName());
            Identifier patternTexture = Identifier.fromNamespaceAndPath(EastersDelight.MOD_ID, "dyed_egg/patterns/" + pattern.getName());
            JsonObject patternTextures = new JsonObject();
            patternTextures.addProperty("layer2", patternTexture.withSuffix("_light").toString());
            patternTextures.addProperty("layer3", patternTexture.withSuffix("_dark").toString());
            g.modelOutput.accept(patterned, () -> model(painted.toString(), patternTextures));

            patternCases.add(ItemModelUtils.when(pattern, ItemModelUtils.tintedModel(patterned,
                    new DyedEggTints.Source(0), new DyedEggTints.Source(1), new DyedEggTints.Source(2), new DyedEggTints.Source(3))));
        }

        // A pattern shows only in a dye, and an egg nobody dyed is drawn as it is.
        ItemModel.Unbaked patternedModel = ItemModelUtils.select(new ComponentContents<>(ModDataComponents.EGG_PATTERN), paintedModel, patternCases);
        g.itemModelOutput.accept(item, ItemModelUtils.conditional(ItemModelUtils.hasComponent(DataComponents.BASE_COLOR),
                ItemModelUtils.conditional(ItemModelUtils.hasComponent(ModDataComponents.PATTERN_COLOR), patternedModel, paintedModel),
                ItemModelUtils.plainModel(g.createFlatItemModel(item, ModelTemplates.FLAT_ITEM))));
    }

    private static JsonObject model(String parent, JsonObject textures) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("parent", parent);
        jsonObject.add("textures", textures);
        return jsonObject;
    }

    // A simple item with a model generated from its sprite.
    private static void simpleItem(ItemModelGenerators generator, Item item) {
        generator.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
    }

    // For blocks that appear as a block in-world but as an item in-hand
    private static void simpleBlock2D(ItemModelGenerators generator, Block block) {
        generator.generateFlatItem(block.asItem(), ModelTemplates.FLAT_ITEM);
    }
}
