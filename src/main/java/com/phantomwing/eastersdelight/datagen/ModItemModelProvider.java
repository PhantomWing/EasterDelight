package com.phantomwing.eastersdelight.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.phantomwing.eastersdelight.EastersDelight;
import com.phantomwing.eastersdelight.block.ModBlocks;
import com.phantomwing.eastersdelight.component.EggPattern;
import com.phantomwing.eastersdelight.item.custom.DyedEggItem;
import com.phantomwing.eastersdelight.itemProperties.ModItemProperties;
import com.phantomwing.eastersdelight.item.ModItems;
import com.phantomwing.eastersdelight.item.custom.EggPatternItem;
import com.phantomwing.eastersdelight.util.ItemUtils;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class ModItemModelProvider {
    public static void registerModels(ItemModelGenerators g) {
        // Items
        simpleItem(g, ModItems.BOILED_EGG);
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

        // Add a model for the base egg_pattern item, containing all the overrides with their predicates.
        // There is no plain egg_pattern texture, so an Egg Pattern without a pattern shows the stripes one
        // rather than the missing texture.
        ModelTemplates.FLAT_ITEM.create(ItemUtils.getItemResourceLocation(item),
                TextureMapping.layer0(ItemUtils.getItemResourceLocationWithSuffix(item, EggPattern.STRIPES.getName())), g.output,
                (resLoc, map) -> {
                    JsonObject jsonObject = ModelTemplates.FLAT_ITEM.createBaseTemplate(resLoc, map);
                    JsonArray overridesArray = new JsonArray();

                    for (EggPattern pattern : EggPattern.values()) {
                        ResourceLocation patternModelLoc = ItemUtils.getItemResourceLocationWithPrefix(item, pattern.getName()); // e.g. eastersdelight:item/dipped_egg_pattern

                        // Prepare override object for the base egg_pattern item.
                        JsonObject predicateObject = new JsonObject();
                        predicateObject.addProperty(ModItemProperties.EGG_PATTERN.toString(), (float) pattern.getId());

                        JsonObject overrideObject = new JsonObject();
                        overrideObject.addProperty("model", patternModelLoc.toString());
                        overrideObject.add("predicate", predicateObject);
                        overridesArray.add(overrideObject);
                    }

                    jsonObject.add("overrides", overridesArray);
                    return jsonObject;
                });

        // For each egg pattern, generate a separate item model that will be used as the override model.
        for (EggPattern pattern : EggPattern.values()) {
            // Generate the item model for this specific pattern.
            ResourceLocation patternItemLoc = ItemUtils.getItemResourceLocationWithPrefix(item, pattern.getName());
            ModelTemplates.FLAT_ITEM.create(patternItemLoc,
                    TextureMapping.layer0(ItemUtils.getItemResourceLocationWithSuffix(item, pattern.getName())), g.output);
        }
    }

    private static void easterEggItem(ItemModelGenerators g, Item item) {
        // Check if item is of the correct type.
        if (!(item instanceof DyedEggItem)) {
            return;
        }

        ResourceLocation painted = ItemUtils.getItemResourceLocationWithSuffix(item, "painted");

        // An egg nobody dyed. The dyes themselves are tints (DyedEggTints), not models: one per combination would be 2,657.
        ModelTemplates.FLAT_ITEM.create(ItemUtils.getItemResourceLocation(item), TextureMapping.layer0(item), g.output,
            (resLoc, map) -> {
                JsonObject jsonObject = ModelTemplates.FLAT_ITEM.createBaseTemplate(resLoc, map);
                JsonArray overridesArray = new JsonArray();
                overridesArray.add(eggOverride(painted, null));
                for (EggPattern pattern : EggPattern.values()) {
                    overridesArray.add(eggOverride(painted.withSuffix("_" + pattern.getName()), pattern));
                }

                jsonObject.add("overrides", overridesArray);
                return jsonObject;
            }
        );

        // The egg in one dye, its light and its dark shades a layer each: the blocks atlas splits the texture in two.
        ResourceLocation egg = ItemUtils.getItemResourceLocation(item);
        JsonObject paintedTextures = new JsonObject();
        paintedTextures.addProperty("particle", ItemUtils.getItemResourceLocation(ModItems.BOILED_EGG).toString());
        paintedTextures.addProperty("layer0", egg.withSuffix("_light").toString());
        paintedTextures.addProperty("layer1", egg.withSuffix("_dark").toString());
        g.output.accept(painted, () -> model("minecraft:item/generated", paintedTextures));

        // And with each pattern on it, in two layers more.
        for (EggPattern pattern : EggPattern.values()) {
            ResourceLocation patternTexture = ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID, "dyed_egg/patterns/" + pattern.getName());
            JsonObject patternTextures = new JsonObject();
            patternTextures.addProperty("layer2", patternTexture.withSuffix("_light").toString());
            patternTextures.addProperty("layer3", patternTexture.withSuffix("_dark").toString());
            g.output.accept(painted.withSuffix("_" + pattern.getName()), () -> model(painted.toString(), patternTextures));
        }
    }

    // Takes the model for an egg of any dye, with this pattern in any dye where there is one.
    private static JsonObject eggOverride(ResourceLocation model, @Nullable EggPattern pattern) {
        JsonObject predicateObject = new JsonObject();
        predicateObject.addProperty(ModItemProperties.BASE_COLOR.toString(), 0f);
        if (pattern != null) {
            predicateObject.addProperty(ModItemProperties.PATTERN_COLOR.toString(), 0f);
            predicateObject.addProperty(ModItemProperties.EGG_PATTERN.toString(), (float) pattern.getId());
        }

        JsonObject overrideObject = new JsonObject();
        overrideObject.addProperty("model", model.toString());
        overrideObject.add("predicate", predicateObject);
        return overrideObject;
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
