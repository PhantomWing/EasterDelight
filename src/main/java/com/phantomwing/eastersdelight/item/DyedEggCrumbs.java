package com.phantomwing.eastersdelight.item;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Colors the crumbs of a Dyed Egg as it's eaten. Vanilla draws an item's crumbs from its texture without its tints,
 * and the egg's dye is one, so every egg would crumble grey.
 */
public class DyedEggCrumbs implements ParticleProvider<ItemParticleOption> {
    private final ParticleProvider<ItemParticleOption> vanilla = new BreakingItemParticle.Provider();

    @Override
    public @Nullable Particle createParticle(@NotNull ItemParticleOption option, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, @NotNull RandomSource random) {
        Particle crumb = vanilla.createParticle(option, level, x, y, z, xSpeed, ySpeed, zSpeed, random);
        ItemStack stack = option.getItem().create();
        if (crumb instanceof SingleQuadParticle quad && stack.is(ModItems.DYED_EGG)) {
            int color = DyedEggTints.getColor(stack, 0);
            quad.setColor(ARGB.red(color) / 255f, ARGB.green(color) / 255f, ARGB.blue(color) / 255f);
        }
        return crumb;
    }
}
