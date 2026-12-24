package com.phantomwing.eastersdelight.datagen;

import com.phantomwing.eastersdelight.EastersDelight;
import com.phantomwing.eastersdelight.component.EggPattern;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.SpriteSourceProvider;

import java.util.*;

public class ModSpriteSourceProvider extends SpriteSourceProvider {
    public static final String LIGHT = "light";
    public static final String DARK = "dark";

    public ModSpriteSourceProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, existingFileHelper, EastersDelight.MOD_ID);
    }

    @Override
    protected void addSources() {
        addEasterEggsToBlocksAtlas();
    }

    // Split the egg and each pattern into their light and dark shades, which the item tints apart (DyedEggTints).
    private void addEasterEggsToBlocksAtlas() {
        // Generate a list of texture locations to add to the atlas.
        List<ResourceLocation> textures = new ArrayList<>();
        textures.add(getItemTexture("dyed_egg"));
        for (EggPattern pattern : EggPattern.values()) {
            textures.add(getPatternTexture(pattern));
        }

        // Add a new source to the Blocks atlas.
        atlas(BLOCKS_ATLAS).addSource(new PalettedPermutations(textures, getPalette("color_key"),
                Map.of(LIGHT, getPalette(LIGHT), DARK, getPalette(DARK))));
    }

    private ResourceLocation getItemTexture(String name) {
        return new ResourceLocation(EastersDelight.MOD_ID, "item/" + name);
    }

    private ResourceLocation getPalette(String name) {
        return new ResourceLocation(EastersDelight.MOD_ID, "dyed_egg/color_palettes/" + name);
    }

    public static ResourceLocation getPatternTexture(EggPattern pattern) {
        return new ResourceLocation(EastersDelight.MOD_ID, "dyed_egg/patterns/" + pattern.getName());
    }
}
