package net.silentchaos512.loginar.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.block.LoginarNestBlock;
import net.silentchaos512.loginar.entity.ai.goal.WildLoginarFireballAttackGoal;
import net.silentchaos512.loginar.setup.LsBlocks;
import net.silentchaos512.loginar.setup.LsSounds;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

public class WildLoginar extends Monster implements Loginar {
    /** Average number of ticks between nesting attempts for an idle loginar (about 1.25 Minecraft days). */
    private static final int NESTING_INTERVAL = 30_000;
    /** How often (in ticks) to check on the nest, or roll for a nesting attempt. */
    private static final int NEST_CHECK_RATE = 20;
    /** How far a guardian will wander from its nest when idle. */
    private static final int NEST_LEASH_RADIUS = 6;
    /** Players this close to the nest will be attacked on sight. */
    private static final double NEST_DEFENSE_RANGE = 8.0;
    /** A guardian chases intruders within this distance of its nest, then returns to the nest once they leave. */
    private static final double NEST_CHASE_RANGE = 12.0;
    /** Duration of the speed/strength buffs applied when the nest is disturbed. */
    private static final int ENRAGE_DURATION = 30 * 20;
    /** Extra follow range while enraged, so the loginar can chase down the player who disturbed the nest. */
    private static final Identifier ENRAGED_FOLLOW_RANGE_ID = LoginarMod.getId("enraged_follow_range");
    private static final double ENRAGED_FOLLOW_RANGE_BONUS = 20.0;
    private static final EntityDataAccessor<Byte> DATA_ANTENNA_STATE = SynchedEntityData.defineId(WildLoginar.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_ATTACK_PHASE = SynchedEntityData.defineId(WildLoginar.class, EntityDataSerializers.BYTE);

    @Nullable private BlockPos nestPos;
    /** Ticks remaining that this loginar will stand and fight instead of fleeing, after its nest was disturbed. */
    private int enragedTicks;
    /** Whether the loginar is currently running away from a player. Server-side only. */
    private boolean fleeing;
    private final LoginarAntennaLight antennaLight = new LoginarAntennaLight();
    private final LoginarAnimationTracker animationTracker = new LoginarAnimationTracker();

    public WildLoginar(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
        this.setPathfindingMalus(PathType.LAVA, 8.0F);
        this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 0.0F);
        this.setPathfindingMalus(PathType.FIRE, 0.0F);
        this.xpReward = 10;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Player.class, 8.0f, 0.7, 1.275) {
            @Override
            public boolean canUse() {
                // Nest guardians stand their ground
                return !isStandingGround() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isStandingGround() && super.canContinueToUse();
            }

            @Override
            public void start() {
                super.start();
                fleeing = true;
            }

            @Override
            public void stop() {
                super.stop();
                fleeing = false;
            }
        });
        this.goalSelector.addGoal(4, new WildLoginarFireballAttackGoal(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D, 0.0F));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, (new HurtByTargetGoal(this)).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false, this::isThreatToNest));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 12.0)
                .build();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ANTENNA_STATE, (byte) LoginarAntennaState.NORMAL.ordinal());
        entityData.define(DATA_ATTACK_PHASE, (byte) LoginarAttackPhase.NONE.ordinal());
    }

    @Override
    public LoginarAntennaState getAntennaState() {
        return LoginarAntennaState.byId(this.entityData.get(DATA_ANTENNA_STATE));
    }

    @Override
    public LoginarAntennaLight getAntennaLight() {
        return antennaLight;
    }

    @Override
    public LoginarAnimationTracker getAnimationTracker() {
        return animationTracker;
    }

    public LoginarAttackPhase getAttackPhase() {
        return LoginarAttackPhase.byId(this.entityData.get(DATA_ATTACK_PHASE));
    }

    /**
     * Set by the fireball attack goal, so clients can telegraph the attack. Only sends an update when the value changes.
     */
    public void setAttackPhase(LoginarAttackPhase phase) {
        this.entityData.set(DATA_ATTACK_PHASE, (byte) phase.ordinal());
    }

    private LoginarAntennaState computeAntennaState() {
        if (isEnraged()) return LoginarAntennaState.ENRAGED;
        // Only loginars without a nest flee, so this never hides the guarding color
        if (fleeing) return LoginarAntennaState.FLEEING;
        if (this.getTarget() != null) return LoginarAntennaState.ATTACKING;
        if (hasNest()) return LoginarAntennaState.GUARDING;
        return LoginarAntennaState.NORMAL;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            antennaLight.tick(getAntennaState());
            // Wild loginars never sit, are never fed, and never carry urns
            animationTracker.tick(false, Loginar.isInRain(this), getAttackPhase(), 0, getAntennaState() == LoginarAntennaState.FLEEING, false, false);
        }
    }

    @Nullable
    public BlockPos getNestPos() {
        return nestPos;
    }

    public boolean hasNest() {
        return nestPos != null;
    }

    /**
     * Nest guardians and enraged loginars fight rather than run from players.
     */
    public boolean isStandingGround() {
        return hasNest() || isEnraged();
    }

    /**
     * Whether this loginar is still angry about a disturbed nest. Enraged loginars chase their target down.
     */
    public boolean isEnraged() {
        return enragedTicks > 0;
    }

    private void updateEnragedFollowRange() {
        AttributeInstance followRange = this.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange == null) return;

        boolean hasBonus = followRange.hasModifier(ENRAGED_FOLLOW_RANGE_ID);
        if (isEnraged() && !hasBonus) {
            followRange.addTransientModifier(new AttributeModifier(ENRAGED_FOLLOW_RANGE_ID, ENRAGED_FOLLOW_RANGE_BONUS, AttributeModifier.Operation.ADD_VALUE));
        } else if (!isEnraged() && hasBonus) {
            followRange.removeModifier(ENRAGED_FOLLOW_RANGE_ID);
        }
    }

    private boolean isThreatToNest(LivingEntity target, ServerLevel level) {
        return isNearNest(target, NEST_DEFENSE_RANGE);
    }

    private boolean isNearNest(LivingEntity entity, double range) {
        return nestPos != null && entity.distanceToSqr(Vec3.atCenterOf(nestPos)) < range * range;
    }

    /**
     * Whether this loginar should pathfind after its target instead of holding position. True when enraged, or when
     * the target is intruding near the nest.
     */
    public boolean shouldChase(LivingEntity target) {
        return isEnraged() || isNearNest(target, NEST_CHASE_RANGE);
    }

    /**
     * Whether a guardian has strayed from its nest and should head back (because it is not chasing anything).
     */
    public boolean shouldReturnToNest() {
        return nestPos != null && !isEnraged() && !this.isWithinHome(this.position());
    }

    /**
     * Called when a nearby nest is disturbed. The loginar furiously attacks the player responsible.
     */
    public void enrage(Player player) {
        this.setTarget(player);
        this.enragedTicks = ENRAGE_DURATION;
        updateEnragedFollowRange();
        this.addEffect(new MobEffectInstance(MobEffects.SPEED, ENRAGE_DURATION, 1));
        this.addEffect(new MobEffectInstance(MobEffects.STRENGTH, ENRAGE_DURATION, 0));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);

        if (this.enragedTicks > 0) {
            --this.enragedTicks;
        }
        // Also restores the (transient) bonus after the entity is reloaded mid-rage
        updateEnragedFollowRange();
        // Only sends an update to clients when the value changes
        this.entityData.set(DATA_ANTENNA_STATE, (byte) computeAntennaState().ordinal());

        if (this.tickCount % NEST_CHECK_RATE != 0) return;

        if (nestPos != null) {
            checkOnNest(level);
        } else if (this.random.nextInt(NESTING_INTERVAL / NEST_CHECK_RATE) == 0) {
            tryBuildNest(level);
        }
    }

    private void checkOnNest(ServerLevel level) {
        if (nestPos == null || !level.isLoaded(nestPos)) return;

        BlockState state = level.getBlockState(nestPos);
        if (!state.is(LsBlocks.LOGINAR_NEST.get())) {
            // Nest was harvested or destroyed
            clearNest();
        } else if (state.getValue(LoginarNestBlock.ORPHANED)) {
            // Nest thought we were gone (e.g. we were briefly unloaded), reclaim it
            level.setBlock(nestPos, state.setValue(LoginarNestBlock.ORPHANED, false), Block.UPDATE_CLIENTS);
        }
    }

    private void tryBuildNest(ServerLevel level) {
        if (this.isBaby() || this.getTarget() != null || !this.onGround() || this.isInWater() || this.isInLava()) {
            return;
        }

        BlockPos pos = this.blockPosition();
        BlockState nestState = LsBlocks.LOGINAR_NEST.get().defaultBlockState()
                .setValue(LoginarNestBlock.EGGS, 1 + this.random.nextInt(LoginarNestBlock.MAX_EGGS));
        if (!level.getBlockState(pos).isAir()
                || !nestState.canSurvive(level, pos)
                || LoginarNestBlock.chunkHasNest(level, pos)) {
            return;
        }

        level.setBlock(pos, nestState, Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.TURTLE_LAY_EGG, SoundSource.HOSTILE, 0.7f, 0.9f + this.random.nextFloat() * 0.2f);
        setNest(pos);
    }

    private void setNest(BlockPos pos) {
        this.nestPos = pos.immutable();
        this.setHomeTo(this.nestPos, NEST_LEASH_RADIUS);
        // Despawning would orphan the eggs
        this.setPersistenceRequired();
    }

    private void clearNest() {
        this.nestPos = null;
        this.clearHome();
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);

        if (nestPos != null && this.level() instanceof ServerLevel level && level.isLoaded(nestPos)) {
            BlockState state = level.getBlockState(nestPos);
            if (state.is(LsBlocks.LOGINAR_NEST.get())) {
                level.setBlock(nestPos, state.setValue(LoginarNestBlock.ORPHANED, true), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable("NestPos", BlockPos.CODEC, this.nestPos);
        if (this.enragedTicks > 0) {
            output.putInt("EnragedTicks", this.enragedTicks);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.nestPos = input.read("NestPos", BlockPos.CODEC).orElse(null);
        if (this.nestPos != null) {
            // Also covers loginars summoned with a NestPos, which have no home set
            this.setHomeTo(this.nestPos, NEST_LEASH_RADIUS);
        }
        this.enragedTicks = input.getIntOr("EnragedTicks", 0);
    }

    @Override
    public boolean canStandOnFluid(FluidState fluid) {
        return fluid.is(FluidTags.LAVA);
    }

    @Override
    public VoxelShape getLiquidCollisionShape() {
        return FLUID_SURFACE_SHAPE;
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return LsSounds.LOGINAR_IDLE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return LsSounds.LOGINAR_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return LsSounds.LOGINAR_HURT.get();
    }

    public static boolean canSpawn(EntityType<WildLoginar> entityType, ServerLevelAccessor level, EntitySpawnReason spawnReason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && spawnReason == EntitySpawnReason.SPAWNER
                || (pos.getY() < 9 && isSpawningChunk(level, pos));
    }

    public static boolean isSpawningChunk(ServerLevelAccessor level, BlockPos pos) {
        // Same principle as slime chunks. Picking only certain chunks based on the world seed.
        int x = pos.getX() / 16;
        int z = pos.getZ() / 16;
        Random random = new Random(
                ((WorldGenLevel) level).getSeed()
                + (x * x * 0x9b1aa7)
                + (x * 0x16bc90)
                + (z * z * 0x4ef87a)
                + (z * 0x339abd) ^ 0xac038ff5
        );
        return random.nextInt(5) == 0;
    }
}
