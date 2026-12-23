package net.silentchaos512.loginar.entity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.silentchaos512.loginar.block.LoginarEggBlock;
import net.silentchaos512.loginar.compat.SgearCompat;
import net.silentchaos512.loginar.entity.ai.goal.LoginarBegGoal;
import net.silentchaos512.loginar.entity.ai.goal.LoginarFloatInWaterGoal;
import net.silentchaos512.loginar.entity.ai.goal.LoginarFollowOwnerGoal;
import net.silentchaos512.loginar.item.LoginarArmor;
import net.silentchaos512.loginar.setup.LsBlocks;
import net.silentchaos512.loginar.setup.LsEnchantments;
import net.silentchaos512.loginar.setup.LsEntityTypes;
import net.silentchaos512.loginar.setup.LsSounds;
import net.silentchaos512.loginar.setup.LsTags;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FriendlyLoginar extends TamableAnimal implements Loginar {
    private static final EntityDataAccessor<Byte> DATA_ANTENNA_STATE = SynchedEntityData.defineId(FriendlyLoginar.class, EntityDataSerializers.BYTE);
    /** Changes each time the loginar is fed, so clients can play the eating animation. */
    private static final EntityDataAccessor<Byte> DATA_EAT_COUNTER = SynchedEntityData.defineId(FriendlyLoginar.class, EntityDataSerializers.BYTE);
    /** Whether a nearby player is holding food the loginar wants. */
    private static final EntityDataAccessor<Boolean> DATA_BEGGING = SynchedEntityData.defineId(FriendlyLoginar.class, EntityDataSerializers.BOOLEAN);

    /** How unwilling loginars are to enter water, unless they can walk on it. */
    public static final float WATER_PATHFINDING_MALUS = -1.0F;
    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.FEET, EquipmentSlot.BODY};

    private final LoginarAntennaLight antennaLight = new LoginarAntennaLight();
    private final LoginarAnimationTracker animationTracker = new LoginarAnimationTracker();

    public FriendlyLoginar(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setPathfindingMalus(PathType.WATER, WATER_PATHFINDING_MALUS);
        this.setPathfindingMalus(PathType.LAVA, 8.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LoginarFloatInWaterGoal(this));
        this.goalSelector.addGoal(1, new TamableAnimalPanicGoal(1.5, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(6, new LoginarFollowOwnerGoal(this, 1.0, 10.0f, 2.0f));
        this.goalSelector.addGoal(7, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(9, new LoginarBegGoal(this, 8.0));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ANTENNA_STATE, (byte) LoginarAntennaState.FRIENDLY_IDLE.ordinal());
        entityData.define(DATA_EAT_COUNTER, (byte) 0);
        entityData.define(DATA_BEGGING, false);
    }

    @Override
    public LoginarAntennaState getAntennaState() {
        return LoginarAntennaState.byId(this.entityData.get(DATA_ANTENNA_STATE));
    }

    @Override
    public LoginarAntennaLight getAntennaLight() {
        return antennaLight;
    }

    public LoginarPersonality getPersonality() {
        return LoginarPersonality.fromUuid(this.getUUID());
    }

    @Override
    public LoginarAnimationTracker getAnimationTracker() {
        return animationTracker;
    }

    public boolean isBegging() {
        return this.entityData.get(DATA_BEGGING);
    }

    /**
     * Set by {@link LoginarBegGoal}. Only sends an update to clients when the value changes.
     */
    public void setBegging(boolean begging) {
        this.entityData.set(DATA_BEGGING, begging);
    }

    /**
     * Tells clients to play the eating animation.
     */
    private void playEatAnimation() {
        this.entityData.set(DATA_EAT_COUNTER, (byte) (this.entityData.get(DATA_EAT_COUNTER) + 1));
    }

    @Override
    protected void usePlayerItem(Player player, InteractionHand hand, ItemStack stack) {
        // Breeding and growing babies
        if (this.isFood(stack)) {
            this.playEatAnimation();
        }
        super.usePlayerItem(player, hand, stack);
    }

    @Override
    public void handleEntityEvent(byte id) {
        // Sent by tryToTame
        if (id == EntityEvent.TAMING_SUCCEEDED) {
            animationTracker.startTameReaction(true);
        } else if (id == EntityEvent.TAMING_FAILED) {
            animationTracker.startTameReaction(false);
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LoginarAntennaState state;
        if (this.getHealth() <= this.getMaxHealth() * LoginarAntennaState.LOW_HEALTH_FRACTION) {
            // Low health takes priority, so owners can see their loginar is in trouble mid-fight
            state = LoginarAntennaState.FRIENDLY_HURT;
        } else if (this.getTarget() != null) {
            state = LoginarAntennaState.FRIENDLY_COMBAT;
        } else if (this.isBegging()) {
            state = LoginarAntennaState.FRIENDLY_BEGGING;
        } else {
            state = LoginarAntennaState.FRIENDLY_IDLE;
        }
        // Only sends an update to clients when the value changes
        this.entityData.set(DATA_ANTENNA_STATE, (byte) state.ordinal());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            antennaLight.tick(getAntennaState());
            animationTracker.tick(this.isInSittingPose(), this.isExposedToRain(), LoginarAttackPhase.NONE, this.entityData.get(DATA_EAT_COUNTER), false, this.isBegging());
        }
        if (this.isInWater() && this.canWalkOnWater()) {
            // Same as what striders do in lava. A loginar standing on water is still considered to be in it, because the
            // standing surface is lower than the surface of the fluid.
            if (CollisionContext.of(this).isAbove(LiquidBlock.STABLE_SHAPE, this.blockPosition(), true)
                    && !this.level().getFluidState(this.blockPosition().above()).is(FluidTags.WATER)) {
                this.setOnGround(true);
            } else {
                // Rise to the surface
                this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0.0, 0.1, 0.0));
            }
        }
    }

    public static AttributeSupplier createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .build();
    }

    @Override
    public boolean isFood(ItemStack pStack) {
        return pStack.is(LsTags.Items.LOGINAR_FOOD);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel pLevel, AgeableMob pOtherParent) {
        return LsEntityTypes.FRIENDLY_LOGINAR.get().create(pLevel);
    }

    @Override
    public boolean canMate(Animal partner) {
        // Like wolves, only tamed loginars that are not sitting can breed
        return partner != this
                && this.isTame()
                && partner instanceof FriendlyLoginar other
                && other.isTame()
                && !other.isInSittingPose()
                && this.isInLove()
                && other.isInLove();
    }

    /**
     * Loginars lay an egg instead of having a live baby. Standing on magma, the egg is placed so it starts hatching right
     * away. Anywhere else it is dropped as an item, since the egg block can only be picked up with silk touch.
     */
    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal partner) {
        LoginarEggBlock eggBlock = LsBlocks.LOGINAR_EGG.get();
        BlockPos pos = this.blockPosition();
        BlockState egg = eggBlock.defaultBlockState();
        if (eggBlock.onMagma(level, pos) && level.getBlockState(pos).canBeReplaced() && egg.canSurvive(level, pos)) {
            level.setBlock(pos, egg, Block.UPDATE_ALL);
            level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(this, egg));
        } else {
            this.spawnAtLocation(new ItemStack(eggBlock));
        }
        this.playSound(SoundEvents.TURTLE_LAY_EGG, 0.3f, 0.9f + this.random.nextFloat() * 0.2f);
        this.finalizeSpawnChildFromBreeding(level, partner, null);
    }

    @Override
    protected void applyTamingSideEffects() {
        super.applyTamingSideEffects();
        if (this.isTame()) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0);
        } else {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0);
        }
    }

    @Override
    public boolean canStandOnFluid(FluidState fluid) {
        return fluid.is(FluidTags.LAVA) || fluid.is(FluidTags.WATER) && this.canWalkOnWater();
    }

    /**
     * Whether the loginar is standing on the surface of water, thanks to its boots.
     */
    public boolean isWalkingOnWater() {
        return this.onGround() && this.canWalkOnWater() && this.level().getFluidState(this.blockPosition()).is(FluidTags.WATER);
    }

    private boolean canWalkOnWater() {
        ItemStack boots = this.getItemBySlot(EquipmentSlot.FEET);
        return EnchantmentHelper.has(boots, LsEnchantments.WALK_ON_WATER_EFFECT.get()) && !SgearCompat.isBrokenGear(boots);
    }

    @Override
    public float getPathfindingMalus(PathType pathType) {
        if ((pathType == PathType.WATER || pathType == PathType.WATER_BORDER) && this.canWalkOnWater()) {
            return 0f;
        }
        return super.getPathfindingMalus(pathType);
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    /**
     * Determines whether the loginar is being hurt by water. Body armor keeps rain off, but does not help in water. Boots
     * that allow walking on water keep the loginar safe unless it is fully submerged.
     */
    @Override
    public boolean isInWaterRainOrBubble() {
        boolean touchingWater = this.canWalkOnWater() ? this.isEyeInFluid(FluidTags.WATER) : this.isInWaterOrBubble();
        return touchingWater || this.isExposedToRain();
    }

    /**
     * Whether rain is falling on the loginar, and no armor keeps it off.
     */
    private boolean isExposedToRain() {
        return !this.isProtectedFromRain() && Loginar.isInRain(this);
    }

    private boolean isProtectedFromRain() {
        return this.isWearingBodyArmor() && !SgearCompat.isBrokenGear(this.getBodyArmorItem());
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

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (this.isInvulnerableTo(pSource)) {
            return false;
        } else {
            if (!this.level().isClientSide) {
                this.setOrderedToSit(false);
            }
            return super.hurt(pSource, pAmount);
        }
    }

    @Override
    public boolean canUseSlot(EquipmentSlot pSlot) {
        return true;
    }

    @Override
    protected void hurtArmor(DamageSource pDamageSource, float pDamageAmount) {
        // LivingEntity#doHurtEquipment only works for ArmorItem
        if (pDamageAmount > 0f) {
            int amount = (int) Math.max(1f, pDamageAmount / 4f);
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                ItemStack stack = this.getItemBySlot(slot);
                if (stack.getItem() instanceof LoginarArmor && stack.canBeHurtBy(pDamageSource)) {
                    stack.hurtAndBreak(amount, this, slot);
                }
            }
        }
    }

    private boolean tryEquipArmor(Player player, ItemStack stack) {
        if (!(stack.getItem() instanceof LoginarArmor armor) || this.isBaby() || !this.getItemBySlot(armor.getSlot()).isEmpty()) {
            return false;
        }
        this.setItemSlotAndDropWhenKilled(armor.getSlot(), stack.copyWithCount(1));
        // Equipable items in their own slot already make a sound, see LivingEntity#onEquipItem
        if (!(Equipable.get(stack) instanceof Equipable equipable && equipable.getEquipmentSlot() == armor.getSlot())) {
            this.playSound(armor.getEquipSound(stack).value());
        }
        stack.consume(1, player);
        return true;
    }

    private boolean tryShearArmor(Player player, InteractionHand hand, ItemStack stack) {
        if (!stack.is(Items.SHEARS)) {
            return false;
        }
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack armor = this.getItemBySlot(slot);
            if (armor.getItem() instanceof LoginarArmor && (player.isCreative() || !EnchantmentHelper.has(armor, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE))) {
                stack.hurtAndBreak(1, player, getSlotForHand(hand));
                this.playSound(SoundEvents.ARMOR_UNEQUIP_WOLF);
                this.setItemSlot(slot, ItemStack.EMPTY);
                this.gameEvent(GameEvent.SHEAR, player);
                this.spawnAtLocation(armor);
                return true;
            }
        }
        return false;
    }

    private boolean tryDyeArmor(Player player, ItemStack stack) {
        ItemStack armor = this.getItemBySlot(EquipmentSlot.BODY);
        if (!(stack.getItem() instanceof DyeItem dye) || !(armor.getItem() instanceof LoginarArmor)) {
            return false;
        }
        DyedItemColor newColor = DyedItemColor.applyDyes(armor, List.of(dye)).get(DataComponents.DYED_COLOR);
        if (newColor == null || newColor.equals(armor.get(DataComponents.DYED_COLOR))) {
            return false;
        }
        armor.set(DataComponents.DYED_COLOR, newColor);
        this.level().playSound(null, this, SoundEvents.DYE_USE, SoundSource.PLAYERS, 1f, 1f);
        stack.consume(1, player);
        return true;
    }

    /**
     * Whether feeding this loginar right now would do anything: tame it, heal it, put it in the mood to breed, or
     * help a baby grow up. Mirrors the checks in {@link #mobInteract} and {@code Animal.mobInteract}.
     */
    public boolean wantsFood() {
        if (!this.isTame() || this.getHealth() < this.getMaxHealth()) {
            return true;
        }
        return (this.getAge() == 0 && this.canFallInLove()) || this.isBaby();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (!this.level().isClientSide || this.isBaby() && this.isFood(heldItem)) {
            if (this.isTame()) {
                if (this.isFood(heldItem) && this.getHealth() < this.getMaxHealth()) {
                    this.heal(4.0f);
                    heldItem.consume(1, player);
                    this.playEatAnimation();
                    this.gameEvent(GameEvent.EAT);
                    return InteractionResult.sidedSuccess(this.level().isClientSide);
                } else {
                    if (this.isOwnedBy(player) && (this.tryDyeArmor(player, heldItem) || this.tryEquipArmor(player, heldItem) || this.tryShearArmor(player, hand, heldItem))) {
                        return InteractionResult.SUCCESS;
                    } else {
                        InteractionResult result = super.mobInteract(player, hand);
                        if (!result.consumesAction() && this.isOwnedBy(player)) {
                            this.setOrderedToSit(!this.isOrderedToSit());
                            this.jumping = false;
                            this.navigation.stop();
                            this.setTarget(null);
                            return InteractionResult.SUCCESS_NO_ITEM_USED;
                        } else {
                            return result;
                        }
                    }
                }
            } else if (this.isFood(heldItem)) {
                heldItem.consume(1, player);
                this.playEatAnimation();
                this.tryToTame(player);
                return InteractionResult.SUCCESS;
            } else {
                return super.mobInteract(player, hand);
            }
        } else {
            boolean flag = this.isOwnedBy(player) || this.isTame() || this.isFood(heldItem) && !this.isTame();
            return flag ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
    }

    private void tryToTame(Player player) {
        if (this.random.nextInt(3) == 0 && !net.neoforged.neoforge.event.EventHooks.onAnimalTame(this, player)) {
            this.tame(player);
            this.navigation.stop();
            this.setTarget(null);
            this.setOrderedToSit(true);
            this.level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED);
        } else {
            this.level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED);
        }
    }

    @Override
    public boolean wantsToAttack(LivingEntity pTarget, LivingEntity pOwner) {
        if (pTarget instanceof Creeper || pTarget instanceof Ghast || pTarget instanceof ArmorStand) {
            return false;
        } else if (pTarget instanceof Wolf wolf) {
            return !wolf.isTame() || wolf.getOwner() != pOwner;
        } else {
            if (pTarget instanceof Player player && pOwner instanceof Player player1 && !player1.canHarmPlayer(player)) {
                return false;
            }

            if (pTarget instanceof AbstractHorse abstracthorse && abstracthorse.isTamed()) {
                return false;
            }

            if (pTarget instanceof TamableAnimal tamableanimal && tamableanimal.isTame()) {
                return false;
            }

            return true;
        }
    }
}
