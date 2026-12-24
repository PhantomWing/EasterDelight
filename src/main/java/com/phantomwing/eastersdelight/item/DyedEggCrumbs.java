package com.phantomwing.eastersdelight.item;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.util.FastColor;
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
    public @Nullable Particle createParticle(@NotNull ItemParticleOption option, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        Particle crumb = vanilla.createParticle(option, level, x, y, z, xSpeed, ySpeed, zSpeed);
        ItemStack stack = option.getItem();
        if (crumb != null && stack.is(ModItems.DYED_EGG.get())) {
            int color = DyedEggTints.getColor(stack, 0);
            crumb.setColor(FastColor.ARGB32.red(color) / 255f, FastColor.ARGB32.green(color) / 255f, FastColor.ARGB32.blue(color) / 255f);
        }
        return crumb;
    }
}
