package com.phantomwing.eastersdelight.block.custom;

import com.phantomwing.eastersdelight.component.EggPattern;
import com.phantomwing.eastersdelight.component.ModDataComponents;
import com.phantomwing.eastersdelight.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class DyedEggBlock extends AbstractEggBlock {
    public static final EnumProperty<DyeColor> BASE_COLOR = EnumProperty.create("base_color", DyeColor.class);
    public static final BooleanProperty PATTERNED = BooleanProperty.create("patterned");
    public static final EnumProperty<EggPattern> EGG_PATTERN = EnumProperty.create("egg_pattern", EggPattern.class);
    public static final EnumProperty<DyeColor> PATTERN_COLOR = EnumProperty.create("pattern_color", DyeColor.class);

    public DyedEggBlock(Properties properties) {
        super(properties);

        // Set default state properties.
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(BASE_COLOR, DyeColor.WHITE)
                .setValue(PATTERNED, false)
                .setValue(EGG_PATTERN, EggPattern.STRIPES)
                .setValue(PATTERN_COLOR, DyeColor.WHITE)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BASE_COLOR, PATTERNED, EGG_PATTERN, PATTERN_COLOR);
    }

    @Override
    public @NotNull List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);

        ItemStack eggItem = getEggStack(state);
        drops.add(eggItem);

        return drops;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        return getEggStack(state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        ItemStack item = context.getItemInHand();
        CompoundTag tag = item.getOrCreateTag();

        BlockState state = this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection());

        // Set base color
        String baseColorKey = tag.getString(ModDataComponents.BASE_COLOR);
        if (!baseColorKey.isEmpty()) {
            DyeColor baseColor = DyeColor.byName(baseColorKey, DyeColor.WHITE);
            state = state.setValue(BASE_COLOR, baseColor);
        }

        String patternKey = tag.getString(ModDataComponents.EGG_PATTERN);
        if (!patternKey.isEmpty()) {
            EggPattern pattern = EggPattern.byName(patternKey, EggPattern.STRIPES);
            state = state.setValue(PATTERNED, true).setValue(EGG_PATTERN, pattern);

            String patternColorKey = tag.getString(ModDataComponents.PATTERN_COLOR);
            if (!patternColorKey.isEmpty()) {
                DyeColor patternColor = DyeColor.byName(patternColorKey, DyeColor.WHITE);
                state = state.setValue(PATTERN_COLOR, patternColor);
            }
        } else {
            state = state.setValue(PATTERNED, false);
        }

        return state;
    }

    @Override
    protected @NotNull ItemStack getEggStack(@NotNull BlockState state) {
        ItemStack eggItem = new ItemStack(ModItems.DYED_EGG.get());
        CompoundTag tag = eggItem.getOrCreateTag();
        tag.putString(ModDataComponents.BASE_COLOR, state.getValue(BASE_COLOR).getName());

        if (state.getValue(PATTERNED)) {
            tag.putString(ModDataComponents.EGG_PATTERN, state.getValue(EGG_PATTERN).getName());
            tag.putString(ModDataComponents.PATTERN_COLOR, state.getValue(PATTERN_COLOR).getName());
        }

        return eggItem;
    }
}
