package com.phantomwing.eastersdelight.block.custom;

import com.phantomwing.eastersdelight.item.ModItems;
import com.phantomwing.eastersdelight.tags.CommonTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.crafting.ingredient.ChanceResult;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.Optional;

/**
 * Shared behaviour for placed eggs: a small fragile block that cracks when trodden on and can be
 * cut open in place with a knife.
 */
public abstract class AbstractEggBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    protected static final VoxelShape SHAPE = Block.box(6, 0, 6, 10, 6, 10);

    /** Crushing an egg wastes some of it, so it yields less than cutting one open properly. */
    private static final int MIN_CRUSHED_SLICES = 1;
    private static final int MAX_CRUSHED_SLICES = 2;

    protected AbstractEggBlock(Properties properties) {
        super(properties);
    }

    /** This egg in item form, carrying whatever state the block holds. */
    protected abstract ItemStack getEggStack(BlockState state);

    /**
     * Cutting a placed egg with a knife runs the same Farmer's Delight cutting recipe the cutting
     * board would, so the yield stays in step with the recipe (and with any datapack that edits it)
     * instead of being duplicated here.
     */
    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(CommonTags.TOOLS_KNIFE)) {
            return super.use(state, level, pos, player, hand, hit);
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        Optional<CuttingBoardRecipe> match = findCuttingRecipe(level, getEggStack(state), stack);
        if (match.isEmpty()) {
            return super.use(state, level, pos, player, hand, hit);
        }

        CuttingBoardRecipe recipe = match.get();
        for (ChanceResult result : recipe.getRollableResults()) {
            popResource(level, pos, result.rollOutput(level.getRandom(), 0));
        }

        level.playSound(null, pos, cuttingSound(recipe), SoundSource.BLOCKS, 0.8F, 0.9F + level.getRandom().nextFloat() * 0.2F);

        stack.hurtAndBreak(1, player, (user) -> user.broadcastBreakEvent(hand));
        level.destroyBlock(pos, false);

        return InteractionResult.SUCCESS;
    }

    // Matched by its own ingredient and tool rather than through Recipe#matches, whose container is
    // a class of Farmer's Delight's own on some of its builds.
    private static Optional<CuttingBoardRecipe> findCuttingRecipe(Level level, ItemStack egg, ItemStack knife) {
        return level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.CUTTING.get()).stream()
                .filter(recipe -> recipe.getIngredients().get(0).test(egg) && recipe.getTool().test(knife))
                .findFirst();
    }

    private static SoundEvent cuttingSound(CuttingBoardRecipe recipe) {
        ResourceLocation id = ResourceLocation.tryParse(recipe.getSoundEventID());
        return id == null ? SoundEvents.TURTLE_EGG_BREAK : BuiltInRegistries.SOUND_EVENT.getOptional(id).orElse(SoundEvents.TURTLE_EGG_BREAK);
    }

    @Override
    public void stepOn(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, Entity entity) {
        if (!entity.isSteppingCarefully()) {
            this.destroyEgg(level, state, pos, entity, 100);
        }

        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void fallOn(@NotNull Level level, @NotNull BlockState state, @NotNull BlockPos pos, @NotNull Entity entity, float fallDistance) {
        if (!(entity instanceof Zombie)) {
            this.destroyEgg(level, state, pos, entity, 3);
        }

        super.fallOn(level, state, pos, entity, fallDistance);
    }

    private void destroyEgg(Level level, BlockState state, BlockPos pos, Entity entity, int chance) {
        if (state.is(this) && level instanceof ServerLevel serverLevel) {
            RandomSource random = level.getRandom();
            if (this.canDestroyEgg(serverLevel, pos, entity) && random.nextInt(chance) == 0) {
                level.playSound(null, pos, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);

                int slices = random.nextIntBetweenInclusive(MIN_CRUSHED_SLICES, MAX_CRUSHED_SLICES);
                popResource(level, pos, new ItemStack(ModItems.EGG_SLICE.get(), slices));

                level.destroyBlock(pos, false);
            }
        }
    }

    // Spawn protection guards placed eggs from players, as on the newer versions.
    private boolean canDestroyEgg(ServerLevel level, BlockPos pos, Entity entity) {
        if (entity instanceof Turtle || entity instanceof Bat) {
            return false;
        } else if (entity instanceof Player player) {
            return !level.getServer().isUnderSpawnProtection(level, pos, player);
        } else if (entity instanceof LivingEntity) {
            return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        } else {
            return false;
        }
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean canSurvive(@NotNull BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid();
    }

    @Override
    public @NotNull BlockState updateShape(@NotNull BlockState stateIn, @NotNull Direction facing, @NotNull BlockState facingState, @NotNull LevelAccessor level, @NotNull BlockPos currentPos, @NotNull BlockPos facingPos) {
        return facing == Direction.DOWN && !stateIn.canSurvive(level, currentPos) ? Blocks.AIR.defaultBlockState() : super.updateShape(stateIn, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    public boolean isPathfindable(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull PathComputationType type) {
        return false;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }
}
