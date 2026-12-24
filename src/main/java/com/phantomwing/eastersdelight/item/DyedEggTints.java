package com.phantomwing.eastersdelight.item;

import com.mojang.blaze3d.platform.NativeImage;
import com.phantomwing.eastersdelight.EastersDelight;
import com.phantomwing.eastersdelight.utils.EggUtils;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * The colors a Dyed Egg's item is drawn in. The egg and each pattern are two layers, their light shades and their
 * dark ones, in greys that a dye tints: a model per combination would be 2,657 of them, and four times that with a
 * mod that doubles the dyes.
 *
 * <p>A dye with a palette in {@code textures/dyed_egg/color_palettes} is tinted to match it, as vanilla's sixteen
 * are. Any other, which only a dye mod adds, gets tints made of its own color.</p>
 */
public class DyedEggTints implements SimpleSynchronousResourceReloadListener {
    private static final ResourceLocation ID = new ResourceLocation(EastersDelight.MOD_ID, "dyed_egg_tints");

    // The shade of a palette each tint comes from, and the grey light.png and dark.png draw that shade in.
    private static final int LIGHT_SHADE = 1;
    private static final int LIGHT_GREY = 248;
    private static final int DARK_SHADE = 4;
    private static final int DARK_GREY = 200;

    private static final Map<DyeColor, Tints> TINTS = new EnumMap<>(DyeColor.class);

    private record Tints(int light, int dark) {
    }

    /** The tint of a layer of the egg's item model: the egg's light and dark shades, then its pattern's. */
    public static int getColor(ItemStack stack, int layer) {
        DyeColor color = getDye(stack, layer < 2 ? EggUtils.BASE_COLOR : EggUtils.PATTERN_COLOR);
        if (color == null) {
            return -1;
        }

        Tints tints = TINTS.computeIfAbsent(color, DyedEggTints::fromDye);
        return layer % 2 == 0 ? tints.light : tints.dark;
    }

    // Null for a color the game doesn't have, as ModItemProperties reads it: the egg draws undyed, its color still saved.
    private static @Nullable DyeColor getDye(ItemStack stack, String key) {
        CompoundTag tag = stack.getTag();
        String name = tag != null ? tag.getString(key) : "";
        return name.isEmpty() ? null : DyeColor.byName(name, null);
    }

    @Override
    public ResourceLocation getFabricId() {
        return ID;
    }

    @Override
    public void onResourceManagerReload(@NotNull ResourceManager resourceManager) {
        TINTS.clear();
        for (DyeColor color : DyeColor.values()) {
            ResourceLocation location = new ResourceLocation(EastersDelight.MOD_ID,
                    "textures/dyed_egg/color_palettes/" + color.getName() + ".png");
            Optional<Resource> palette = resourceManager.getResource(location);
            if (palette.isPresent()) {
                try (InputStream stream = palette.get().open(); NativeImage image = NativeImage.read(stream)) {
                    TINTS.put(color, new Tints(
                            fromShade(image.getPixelRGBA(LIGHT_SHADE, 0), LIGHT_GREY),
                            fromShade(image.getPixelRGBA(DARK_SHADE, 0), DARK_GREY)));
                } catch (IOException | IllegalArgumentException e) {
                    EastersDelight.LOGGER.error("Couldn't read the Dyed Egg palette {}", location, e);
                }
            }
        }
    }

    // The tint that turns a grey into this shade, which NativeImage gives with its red and blue swapped.
    private static int fromShade(int shade, int grey) {
        return tint(FastColor.ABGR32.red(shade) * 255f / grey,
                FastColor.ABGR32.green(shade) * 255f / grey,
                FastColor.ABGR32.blue(shade) * 255f / grey);
    }

    // Fitted to vanilla's sixteen palettes: lighter than the dye, and darker with a little blue in it.
    private static Tints fromDye(DyeColor color) {
        float[] dye = color.getTextureDiffuseColors();
        float red = dye[0] * 255;
        float green = dye[1] * 255;
        float blue = dye[2] * 255;
        float average = (red + green + blue) / 3f;

        float light = 42 - 0.15f * average;
        float dark = 3 - 0.25f * average;
        return new Tints(
                tint(1.05f * red + light, 1.05f * green + light, 1.05f * blue + light),
                tint(0.92f * red + dark, 0.92f * green + dark, 0.92f * blue + dark + 24));
    }

    private static int tint(float red, float green, float blue) {
        return FastColor.ARGB32.color(255, channel(red), channel(green), channel(blue));
    }

    private static int channel(float value) {
        return Mth.clamp(Math.round(value), 0, 255);
    }
}
