package net.silentchaos512.loginar.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.silentchaos512.loginar.entity.WildLoginar;
import net.silentchaos512.loginar.setup.LsBlocks;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A nest of loginar eggs, created and guarded by a {@link WildLoginar}. Right-clicking harvests all the eggs (and
 * removes the nest), breaking it destroys the eggs. Either one enrages nearby wild loginars. If the guardian dies, the
 * nest becomes orphaned and the eggs die off one at a time.
 */
public class LoginarNestBlock extends Block {
    public static final int MAX_EGGS = 5;
    public static final IntegerProperty EGGS = IntegerProperty.create("eggs", 1, MAX_EGGS);
    public static final BooleanProperty ORPHANED = BooleanProperty.create("orphaned");

    /** How far from the nest to look for its guardian. Guardians are leashed well within this range. */
    private static final double GUARDIAN_SEARCH_RANGE = 24.0;
    /** How far from the nest wild loginars hear a disturbance and come to defend it. */
    private static final double ALERT_RANGE = 16.0;
    /** Chance per random tick for an orphaned nest to lose an egg. Random ticks average ~68s at default game rules. */
    private static final float ORPHAN_EGG_DEATH_CHANCE = 0.5f;

    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0);

    public LoginarNestBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(EGGS, 1).setValue(ORPHANED, false));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel serverLevel) {
            int eggs = state.getValue(EGGS);
            popResource(serverLevel, pos, new ItemStack(LsBlocks.LOGINAR_EGG.get(), eggs));
            serverLevel.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8f, 0.8f + serverLevel.getRandom().nextFloat() * 0.4f);
            serverLevel.removeBlock(pos, false);
            serverLevel.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
            alertDefenders(serverLevel, pos, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, pos, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7f, 0.9f + serverLevel.getRandom().nextFloat() * 0.2f);
            alertDefenders(serverLevel, pos, player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ORPHANED)) {
            if (findGuardian(level, pos) == null) {
                // Guardian is dead (or wandered off and unloaded). It will re-adopt the nest if it comes back.
                level.setBlock(pos, state.setValue(ORPHANED, true), Block.UPDATE_CLIENTS);
            }
            return;
        }

        if (random.nextFloat() < ORPHAN_EGG_DEATH_CHANCE) {
            level.playSound(null, pos, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7f, 0.9f + random.nextFloat() * 0.2f);
            int eggs = state.getValue(EGGS);
            if (eggs > 1) {
                level.setBlock(pos, state.setValue(EGGS, eggs - 1), Block.UPDATE_CLIENTS);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
            } else {
                level.destroyBlock(pos, false);
            }
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EGGS, ORPHANED);
    }

    @Nullable
    public static WildLoginar findGuardian(ServerLevel level, BlockPos nestPos) {
        List<WildLoginar> list = level.getEntitiesOfClass(
                WildLoginar.class,
                new AABB(nestPos).inflate(GUARDIAN_SEARCH_RANGE),
                e -> e.isAlive() && nestPos.equals(e.getNestPos())
        );
        return list.isEmpty() ? null : list.getFirst();
    }

    /**
     * Makes every wild loginar near the nest (the guardian and its neighbors) furiously attack the given player.
     */
    public static void alertDefenders(ServerLevel level, BlockPos nestPos, Player player) {
        if (player.isCreative() || player.isSpectator()) return;

        for (WildLoginar loginar : level.getEntitiesOfClass(WildLoginar.class, new AABB(nestPos).inflate(ALERT_RANGE), WildLoginar::isAlive)) {
            loginar.enrage(player);
        }
    }

    /**
     * Checks whether the chunk containing {@code pos} already has a nest anywhere in it.
     */
    public static boolean chunkHasNest(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkAt(pos);
        LevelChunkSection[] sections = chunk.getSections();
        for (LevelChunkSection section : sections) {
            if (section == null || section.hasOnlyAir()) continue;
            if (!section.maybeHas(state -> state.getBlock() instanceof LoginarNestBlock)) continue;

            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        if (section.getBlockState(x, y, z).getBlock() instanceof LoginarNestBlock) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
