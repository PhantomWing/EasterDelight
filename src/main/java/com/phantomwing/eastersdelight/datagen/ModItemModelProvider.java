package com.phantomwing.eastersdelight.datagen;

import com.phantomwing.eastersdelight.EastersDelight;
import com.phantomwing.eastersdelight.block.ModBlocks;
import com.phantomwing.eastersdelight.component.EggPattern;
import com.phantomwing.eastersdelight.item.ModItemProperties;
import com.phantomwing.eastersdelight.item.ModItems;
import com.phantomwing.eastersdelight.item.custom.DyedEggItem;
import com.phantomwing.eastersdelight.item.custom.EggPatternItem;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, EastersDelight.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Items
        simpleItem(ModItems.BOILED_EGG);
        simpleItem(ModItems.EGG_SLICE);
        simpleItem(ModItems.CHOCOLATE_EGG);
        simpleItem(ModItems.BUNNY_COOKIE);
        easterEggItem(ModItems.DYED_EGG);
        eggPatternItem(ModItems.EGG_PATTERN);

        // Blocks
        simpleBlock2D(ModBlocks.EGG_PAINTER);
    }

    private void eggPatternItem(DeferredItem<Item> item) {
        // Check if item is of the correct type.
        if (!(item.get() instanceof EggPatternItem)) {
            return;
        }

        // Loop through all patterns.
        for (EggPattern pattern : EggPattern.values()) {
            String patternPrefix = pattern.getName() + "_";
            String patternSuffix = "_" + pattern.getName();
            ResourceLocation baseModel = getItemResourceLocationWithPrefix(item, patternPrefix);
            ResourceLocation baseTexture = getItemResourceLocation(item, "", patternSuffix);

            // Generate an item model with just the base color (no pattern).
            markAsGenerated(baseTexture);
            getBuilder(patternPrefix + getItemName(item))
                    .parent(new ModelFile.UncheckedModelFile("item/generated"))
                    .texture("layer0", baseTexture);

            // Add a model predicate for this base color texture variant.
            this.withExistingParent(getItemName(item), baseModel())
                    .override()
                    .model(new ModelFile.UncheckedModelFile(baseModel))
                    .predicate(ModItemProperties.EGG_PATTERN, pattern.getId())
                    .end();
        }

        // There is no plain egg_pattern texture, so an Egg Pattern without a pattern shows the stripes one
        // rather than nothing at all.
        withExistingParent(getItemName(item), baseModel())
                .texture("layer0", getItemResourceLocation(item, "", "_" + EggPattern.STRIPES.getName()));
    }

    private void easterEggItem(DeferredItem<Item> item) {
        // Check if item is of the correct type.
        if (!(item.get() instanceof DyedEggItem)) {
            return;
        }

        // An egg nobody dyed. The dyes themselves are tints (DyedEggTints), not models: one per combination would be 2,657.
        simpleItem(item);

        ResourceLocation egg = getItemResourceLocation(item);
        ModelFile painted = getBuilder(getItemName(item) + "_painted")
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("particle", getItemResourceLocation(ModItems.BOILED_EGG))
                .texture("layer0", shadesOf(egg, ModSpriteSourceProvider.LIGHT))
                .texture("layer1", shadesOf(egg, ModSpriteSourceProvider.DARK));
        getBuilder(getItemName(item)).override()
                .model(painted)
                .predicate(ModItemProperties.BASE_COLOR, 0)
                .end();

        for (EggPattern pattern : EggPattern.values()) {
            ResourceLocation patternTexture = ModSpriteSourceProvider.getPatternTexture(pattern);
            ModelFile patterned = getBuilder(getItemName(item) + "_painted_" + pattern.getName())
                    .parent(painted)
                    .texture("layer2", shadesOf(patternTexture, ModSpriteSourceProvider.LIGHT))
                    .texture("layer3", shadesOf(patternTexture, ModSpriteSourceProvider.DARK));
            getBuilder(getItemName(item)).override()
                    .model(patterned)
                    .predicate(ModItemProperties.BASE_COLOR, 0)
                    .predicate(ModItemProperties.PATTERN_COLOR, 0)
                    .predicate(ModItemProperties.EGG_PATTERN, pattern.getId())
                    .end();
        }
    }

    // The light or the dark shades of a texture, which the blocks atlas makes as the game loads.
    private ResourceLocation shadesOf(ResourceLocation texture, String shades) {
        ResourceLocation location = texture.withSuffix("_" + shades);
        markAsGenerated(location);
        return location;
    }

    private ResourceLocation baseModel() {
        return ResourceLocation.withDefaultNamespace("item/generated");
    }

    // As we generate textures dynamically at runtime, we tell the ExistingFileHelper that this texture exists to avoid an IllegalArgumentException.
    private void markAsGenerated(ResourceLocation texture) {
        existingFileHelper.trackGenerated(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
    }

    // A simple item with a model generated from its sprite.
    private void simpleItem(DeferredItem<Item> item) {
        withExistingParent(getItemName(item), baseModel())
                .texture("layer0", getItemResourceLocation(item));
    }

    // For blocks like stairs/slabs that have multiple models, but need a single model in inventory.
    private void simpleBlock(DeferredBlock<Block> item) {
        withExistingParent(EastersDelight.MOD_ID + ":" + getItemName(item), getBlockResourceLocation(item));
    }

    // For blocks that appear as a block in-world but as an item in-hand
    private void simpleBlock2D(DeferredBlock<Block> item) {
        withExistingParent(getItemName(item), baseModel())
                .texture("layer0", getBlockItemResourceLocation(item));
    }

    private String getItemName(DeferredItem<Item> item) {
        return item.getId().getPath();
    }

    private String getItemName(DeferredBlock<Block> item) {
        return item.getId().getPath();
    }

    private ResourceLocation getItemResourceLocation(DeferredItem<Item> item) {
        return getItemResourceLocationWithPrefix(item, "");
    }

    private ResourceLocation getItemResourceLocationWithPrefix(DeferredItem<Item> item, String prefix) {
        return getItemResourceLocation(item, prefix, "");
    }

    private ResourceLocation getItemResourceLocation(DeferredItem<Item> item, String prefix, String suffix) {
        return ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID, "item/" + prefix + getItemName(item) + suffix);
    }

    private ResourceLocation getBlockResourceLocation(DeferredBlock<Block> item) {
        return ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID, "block/" + getItemName(item));
    }

    private ResourceLocation getBlockItemResourceLocation(DeferredBlock<Block> item) {
        return ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID, "item/" + getItemName(item));
    }
}
