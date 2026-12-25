package com.phantomwing.eastersdelight.item;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.phantomwing.eastersdelight.EastersDelight;
import com.phantomwing.eastersdelight.component.ModDataComponents;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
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
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID, "dyed_egg_tints");

    // The shade of a palette each tint comes from, and the grey light.png and dark.png draw that shade in.
    private static final int LIGHT_SHADE = 1;
    private static final int LIGHT_GREY = 248;
    private static final int DARK_SHADE = 4;
    private static final int DARK_GREY = 200;

    private static final Map<DyeColor, Tints> TINTS = new EnumMap<>(DyeColor.class);

    private record Tints(int light, int dark) {
    }

    /** What the egg's item definition names for each layer of its model. */
    public record Source(int layer) implements ItemTintSource {
        private static final MapCodec<Source> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                ExtraCodecs.intRange(0, 3).fieldOf("layer").forGetter(Source::layer)
        ).apply(instance, Source::new));

        @Override
        public int calculate(@NotNull ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
            return getColor(stack, layer);
        }

        @Override
        public @NotNull MapCodec<Source> type() {
            return MAP_CODEC;
        }
    }

    /** Before any item definition is read, or written by datagen. */
    public static void registerSource() {
        ItemTintSources.ID_MAPPER.put(ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID, "dyed_egg"), Source.MAP_CODEC);
    }

    /** The tint of a layer of the egg's item model: the egg's light and dark shades, then its pattern's. */
    public static int getColor(ItemStack stack, int layer) {
        DyeColor color = stack.get(layer < 2 ? DataComponents.BASE_COLOR : ModDataComponents.PATTERN_COLOR);
        if (color == null) {
            return -1;
        }

        Tints tints = TINTS.computeIfAbsent(color, DyedEggTints::fromDye);
        return layer % 2 == 0 ? tints.light : tints.dark;
    }

    @Override
    public ResourceLocation getFabricId() {
        return ID;
    }

    @Override
    public void onResourceManagerReload(@NotNull ResourceManager resourceManager) {
        TINTS.clear();
        for (DyeColor color : DyeColor.values()) {
            ResourceLocation location = ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID,
                    "textures/dyed_egg/color_palettes/" + color.getName() + ".png");
            Optional<Resource> palette = resourceManager.getResource(location);
            if (palette.isPresent()) {
                try (InputStream stream = palette.get().open(); NativeImage image = NativeImage.read(stream)) {
                    TINTS.put(color, new Tints(
                            fromShade(image.getPixel(LIGHT_SHADE, 0), LIGHT_GREY),
                            fromShade(image.getPixel(DARK_SHADE, 0), DARK_GREY)));
                } catch (IOException | IllegalArgumentException e) {
                    EastersDelight.LOGGER.error("Couldn't read the Dyed Egg palette {}", location, e);
                }
            }
        }
    }

    // The tint that turns a grey into this shade.
    private static int fromShade(int shade, int grey) {
        return tint(ARGB.red(shade) * 255f / grey,
                ARGB.green(shade) * 255f / grey,
                ARGB.blue(shade) * 255f / grey);
    }

    // Fitted to vanilla's sixteen palettes: lighter than the dye, and darker with a little blue in it.
    private static Tints fromDye(DyeColor color) {
        int dye = color.getTextureDiffuseColor();
        int red = ARGB.red(dye);
        int green = ARGB.green(dye);
        int blue = ARGB.blue(dye);
        float average = (red + green + blue) / 3f;

        float light = 42 - 0.15f * average;
        float dark = 3 - 0.25f * average;
        return new Tints(
                tint(1.05f * red + light, 1.05f * green + light, 1.05f * blue + light),
                tint(0.92f * red + dark, 0.92f * green + dark, 0.92f * blue + dark + 24));
    }

    private static int tint(float red, float green, float blue) {
        return ARGB.color(channel(red), channel(green), channel(blue));
    }

    private static int channel(float value) {
        return Mth.clamp(Math.round(value), 0, 255);
    }
}
