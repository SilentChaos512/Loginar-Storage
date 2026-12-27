package net.silentchaos512.loginar.entity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.silentchaos512.loginar.block.LoginarEggBlock;
import net.silentchaos512.loginar.block.urn.LoginarUrnBackpackMenu;
import net.silentchaos512.loginar.block.urn.UrnHelper;
import net.silentchaos512.loginar.compat.SgearCompat;
import net.silentchaos512.loginar.entity.ai.goal.LoginarBegGoal;
import net.silentchaos512.loginar.entity.ai.goal.LoginarFloatInWaterGoal;
import net.silentchaos512.loginar.entity.ai.goal.LoginarFollowOwnerGoal;
import net.silentchaos512.loginar.entity.ai.goal.LoginarPresentUrnGoal;
import net.silentchaos512.loginar.setup.LsBlocks;
import net.silentchaos512.loginar.setup.LsCriteriaTriggers;
import net.silentchaos512.loginar.setup.LsEnchantments;
import net.silentchaos512.loginar.setup.LsEntityTypes;
import net.silentchaos512.loginar.setup.LsSounds;
import net.silentchaos512.loginar.setup.LsTags;
import net.silentchaos512.loginar.util.ExtraDataMenuProvider;
import net.silentchaos512.loginar.util.TextUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FriendlyLoginar extends TamableAnimal implements Loginar {
    private static final EntityDataAccessor<Byte> DATA_ANTENNA_STATE = SynchedEntityData.defineId(FriendlyLoginar.class, EntityDataSerializers.BYTE);
    /** Changes each time the loginar is fed, so clients can play the eating animation. */
    private static final EntityDataAccessor<Byte> DATA_EAT_COUNTER = SynchedEntityData.defineId(FriendlyLoginar.class, EntityDataSerializers.BYTE);
    /** Whether a nearby player is holding food the loginar wants. */
    private static final EntityDataAccessor<Boolean> DATA_BEGGING = SynchedEntityData.defineId(FriendlyLoginar.class, EntityDataSerializers.BOOLEAN);
    /** The type and colors of the urn on the loginar's head. Never includes the contents. */
    private static final EntityDataAccessor<ItemStack> DATA_VISIBLE_URN = SynchedEntityData.defineId(FriendlyLoginar.class, EntityDataSerializers.ITEM_STACK);
    /** Whether the loginar is holding up an urn for its owner. */
    private static final EntityDataAccessor<Boolean> DATA_PRESENTING = SynchedEntityData.defineId(FriendlyLoginar.class, EntityDataSerializers.BOOLEAN);

    /** How unwilling loginars are to enter water, unless they can walk on it. */
    public static final float WATER_PATHFINDING_MALUS = -1.0F;

    /** How close the owner must stay to use the screens for carried urns. */
    private static final double URN_MENU_RANGE = 8.0;
    /** How close the owner must be for the loginar to hold up an urn. */
    private static final double PRESENT_RANGE = 5.0;
    /** How far from the loginar the owner's aim can be, in blocks. */
    private static final double PRESENT_AIM_MARGIN = 0.3;
    /** Ticks to keep holding up an urn after the owner looks away. */
    private static final int PRESENT_LOOK_AWAY_TICKS = 10;
    /** Ticks to ignore other clicks after moving items, so clicking too many times does not make the loginar sit. */
    private static final int URN_GRACE_TICKS = 10;

    private final LoginarAntennaLight antennaLight = new LoginarAntennaLight();
    private final LoginarAnimationTracker animationTracker = new LoginarAnimationTracker();
    private final CarriedUrns carriedUrns = new CarriedUrns();
    /** The carried urn being held up for the owner, or -1. Server-side only. */
    private int presentedSlot = -1;
    private int lookAwayTicks;
    private int urnGraceEnd;

    public FriendlyLoginar(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setPathfindingMalus(PathType.WATER, WATER_PATHFINDING_MALUS);
        this.setPathfindingMalus(PathType.LAVA, 8.0F);
        this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 0.0F);
        this.setPathfindingMalus(PathType.FIRE, 0.0F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LoginarFloatInWaterGoal(this));
        this.goalSelector.addGoal(1, new TamableAnimalPanicGoal(1.5, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new LoginarPresentUrnGoal(this));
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
        entityData.define(DATA_VISIBLE_URN, ItemStack.EMPTY);
        entityData.define(DATA_PRESENTING, false);
    }

    @Override
    public LoginarAntennaState getAntennaState() {
        return LoginarAntennaState.byId(this.entityData.get(DATA_ANTENNA_STATE));
    }

    @Override
    public LoginarAntennaLight getAntennaLight() {
        return antennaLight;
    }

    /**
     * The urns this loginar is carrying. Server-side only, always empty on clients.
     */
    public CarriedUrns getCarriedUrns() {
        return carriedUrns;
    }

    /**
     * The urn to draw on the loginar's head. Has only the right type and colors, so use {@link #getCarriedUrns()} for
     * anything else.
     */
    public ItemStack getVisibleUrn() {
        return this.entityData.get(DATA_VISIBLE_URN);
    }

    private void updateVisibleUrn() {
        ItemStack urn = presentedSlot >= 0 ? carriedUrns.getItem(presentedSlot) : carriedUrns.getVisibleUrn();
        // Item stacks are always sent when set, even if nothing changed
        if (!CarriedUrns.hasSameAppearance(urn, this.getVisibleUrn())) {
            this.entityData.set(DATA_VISIBLE_URN, CarriedUrns.copyAppearance(urn));
        }
    }

    public boolean isPresentingUrn() {
        return this.entityData.get(DATA_PRESENTING);
    }

    private void setPresentedSlot(int slot) {
        presentedSlot = slot;
        this.entityData.set(DATA_PRESENTING, slot >= 0);
    }

    /**
     * Decides whether to hold up an urn for the owner, and which one.
     */
    private void updatePresentedUrn() {
        int slot = -1;
        if (!carriedUrns.isEmpty() && this.getOwner() instanceof Player owner && owner.level() == this.level()) {
            int match = findUrnToPresent(owner);
            if (match >= 0) {
                if (isLookedAtBy(owner)) {
                    lookAwayTicks = 0;
                    slot = match;
                } else if (this.isPresentingUrn() && ++lookAwayTicks <= PRESENT_LOOK_AWAY_TICKS) {
                    slot = match;
                }
            }
        }
        setPresentedSlot(slot);
    }

    /**
     * Finds the urn that matches the item the owner is holding.
     *
     * @return The slot, or -1 if the loginar should not hold up an urn
     */
    private int findUrnToPresent(Player owner) {
        ItemStack stack = owner.getMainHandItem();
        if (stack.isEmpty() || !this.isAlive() || !this.isTame() || this.isBaby() || this.getTarget() != null || !owner.isAlive() || owner.isSpectator()) {
            return -1;
        }
        if (!UrnHelper.canUrnStore(stack) || stack.is(LsTags.Items.LOGINARS_IGNORE)) {
            return -1;
        }
        // Healing comes first
        if (this.isFood(stack) && this.getHealth() < this.getMaxHealth()) {
            return -1;
        }
        return carriedUrns.findMatch(stack);
    }

    private boolean isLookedAtBy(Player player) {
        if (this.distanceToSqr(player) > PRESENT_RANGE * PRESENT_RANGE) {
            return false;
        }
        AABB target = this.getBoundingBox().inflate(PRESENT_AIM_MARGIN);
        Vec3 eyes = player.getEyePosition();
        // The eyes are farther away than the feet, so look a little past the maximum range
        Vec3 end = eyes.add(player.getLookAngle().scale(PRESENT_RANGE + player.getEyeHeight()));
        return (target.contains(eyes) || target.clip(eyes, end).isPresent()) && player.hasLineOfSight(this);
    }

    /**
     * Whether the loginar should hold still for its owner, either to hold up an urn or because the owner is looking
     * through its urns. Server-side only.
     */
    public boolean isAttendingToOwner() {
        if (this.getTarget() != null || this.isInWater()) {
            return false;
        }
        return this.isPresentingUrn() || this.getOwner() instanceof Player owner && isViewingUrns(owner);
    }

    private boolean isViewingUrns(Player player) {
        return player.containerMenu instanceof CarriedUrnsMenu urnsMenu && urnsMenu.isFor(this)
                || player.containerMenu instanceof CarriedUrnMenu urnMenu && urnMenu.isFor(this);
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
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.updatePresentedUrn();
        LoginarAntennaState state;
        if (this.getHealth() <= this.getMaxHealth() * LoginarAntennaState.LOW_HEALTH_FRACTION) {
            // Low health takes priority, so owners can see their loginar is in trouble mid-fight
            state = LoginarAntennaState.FRIENDLY_HURT;
        } else if (this.getTarget() != null) {
            state = LoginarAntennaState.FRIENDLY_COMBAT;
        } else if (this.isPresentingUrn()) {
            state = LoginarAntennaState.FRIENDLY_PRESENTING;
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
            animationTracker.tick(this.isInSittingPose(), this.isExposedToRain(), LoginarAttackPhase.NONE, this.entityData.get(DATA_EAT_COUNTER), false, this.isBegging(), this.isPresentingUrn());
        } else {
            if (!this.isAlive()) {
                // Dying loginars stop thinking, so this would never be reset
                this.setPresentedSlot(-1);
            }
            this.updateVisibleUrn();
        }
        if (this.isInWater() && this.canWalkOnWater()) {
            // Rise to the surface
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0.0, 0.1, 0.0));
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
        return LsEntityTypes.FRIENDLY_LOGINAR.get().create(pLevel, EntitySpawnReason.BREEDING);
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
            this.spawnAtLocation(level, new ItemStack(eggBlock));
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

    @Override
    public VoxelShape getLiquidCollisionShape() {
        return FLUID_SURFACE_SHAPE;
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
    public boolean isInWaterOrRain() {
        boolean touchingWater = this.canWalkOnWater() ? this.isEyeInFluid(FluidTags.WATER) : this.isInWater();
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
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
        if (this.isInvulnerableTo(level, damageSource)) {
            return false;
        } else {
            this.setOrderedToSit(false);
            return super.hurtServer(level, damageSource, amount);
        }
    }

    @Override
    public boolean canUseSlot(EquipmentSlot pSlot) {
        return true;
    }

    @Override
    protected void hurtArmor(DamageSource pDamageSource, float pDamageAmount) {
        this.doHurtEquipment(pDamageSource, pDamageAmount, EquipmentSlot.BODY, EquipmentSlot.FEET);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        carriedUrns.save(output);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        carriedUrns.load(input);
        this.updateVisibleUrn();
    }

    @Override
    protected void dropEquipment(ServerLevel level) {
        super.dropEquipment(level);
        for (ItemStack urn : carriedUrns.removeAll()) {
            ItemEntity item = this.spawnAtLocation(level, urn);
            if (item != null) {
                // Loginars often die over lava, and urns can hold far too much to lose that way
                item.setPermanentlyInvulnerable(true);
                item.setUnlimitedLifetime();
            }
        }
    }

    @Override
    protected boolean canShearEquipment(Player player) {
        return this.isOwnedBy(player) && super.canShearEquipment(player);
    }

    private boolean tryEquipArmor(Player player, ItemStack stack) {
        EquipmentSlot slot = this.getEquipmentSlotForItem(stack);
        if (!stack.is(LsTags.Items.LOGINAR_ARMOR) || this.isBaby() || !this.isEquippableInSlot(stack, slot) || !this.getItemBySlot(slot).isEmpty()) {
            return false;
        }
        this.setItemSlotAndDropWhenKilled(slot, stack.copyWithCount(1));
        stack.consume(1, player);
        return true;
    }

    /**
     * Handles the owner using an urn on this loginar.
     *
     * @return True if the held item is an urn, even if the loginar can't take it
     */
    private boolean tryAddUrn(Player player, InteractionHand hand, ItemStack stack) {
        if (hand != InteractionHand.MAIN_HAND || this.isBaby() || !UrnHelper.isUrn(stack)) {
            return false;
        }
        if (!CarriedUrns.canCarry(stack)) {
            player.sendOverlayMessage(TextUtil.misc("carriedUrns.unopened"));
        } else if (carriedUrns.add(stack)) {
            stack.consume(1, player);
            if (player instanceof ServerPlayer serverPlayer) {
                LsCriteriaTriggers.GAVE_URN_TO_LOGINAR.get().trigger(serverPlayer);
            }
            this.level().playSound(null, this, LsSounds.URN_LID.get(), this.getSoundSource(), 0.5f, this.random.nextFloat() * 0.1f + 0.9f);
        } else {
            player.sendOverlayMessage(TextUtil.misc("carriedUrns.full"));
        }
        return true;
    }

    /**
     * Handles the owner clicking on this loginar while it is holding up an urn. Goes by the item held right now, since it
     * may have changed since the last tick.
     *
     * @return True if the click was used, even if no items could be moved
     */
    private boolean tryUsePresentedUrn(Player player, InteractionHand hand, ItemStack stack) {
        // Open menus could have an outdated copy of the urn's contents
        if (hand != InteractionHand.MAIN_HAND || !this.isPresentingUrn() || player.containerMenu != player.inventoryMenu || findUrnToPresent(player) < 0) {
            return false;
        }
        if (player.isSecondaryUseActive()) {
            withdrawFromUrns(player, stack);
        } else {
            depositToUrns(player, hand, stack);
        }
        this.startUrnGracePeriod();
        // Show the right urn for the next click
        this.updatePresentedUrn();
        return true;
    }

    private void depositToUrns(Player player, InteractionHand hand, ItemStack stack) {
        // Replace the held stack instead of shrinking it. If it was emptied, the item would count as used up, and supplier
        // urns would refill the player's hand.
        ItemStack remainder = stack.copy();
        int stored = carriedUrns.deposit(remainder);
        if (stored <= 0) {
            urnMessage(player, SoundEvents.BUNDLE_INSERT_FAIL, TextUtil.misc("carriedUrns.noRoom", stack.getHoverName()));
            return;
        }
        if (!player.hasInfiniteMaterials()) {
            player.setItemInHand(hand, remainder.isEmpty() ? ItemStack.EMPTY : remainder);
        }
        urnMessage(player, SoundEvents.BUNDLE_INSERT, TextUtil.misc("carriedUrns.stored", stored, stack.getHoverName(), carriedUrns.count(stack)));
    }

    private void withdrawFromUrns(Player player, ItemStack stack) {
        int roomInHand = stack.getMaxStackSize() - stack.getCount();
        int room = roomInHand > 0 ? roomInHand : Math.min(stack.getMaxStackSize(), getRoomInInventory(player.getInventory(), stack));
        if (room <= 0) {
            urnMessage(player, SoundEvents.BUNDLE_INSERT_FAIL, TextUtil.misc("carriedUrns.noRoomForPlayer"));
            return;
        }
        int taken = carriedUrns.withdraw(stack, room);
        if (roomInHand > 0) {
            stack.grow(taken);
        } else {
            player.getInventory().add(stack.copyWithCount(taken));
        }
        urnMessage(player, SoundEvents.BUNDLE_REMOVE_ONE, TextUtil.misc("carriedUrns.took", taken, stack.getHoverName(), carriedUrns.count(stack)));
    }

    /**
     * Counts how many more of the item will fit in the player's inventory.
     */
    private static int getRoomInInventory(Inventory inventory, ItemStack stack) {
        int room = 0;
        for (ItemStack stackInSlot : inventory.getNonEquipmentItems()) {
            if (stackInSlot.isEmpty()) {
                room += stack.getMaxStackSize();
            } else if (ItemStack.isSameItemSameComponents(stackInSlot, stack)) {
                room += Math.max(0, stackInSlot.getMaxStackSize() - stackInSlot.getCount());
            }
        }
        return room;
    }

    private void urnMessage(Player player, SoundEvent sound, Component message) {
        this.level().playSound(null, this, sound, this.getSoundSource(), 0.8f, this.random.nextFloat() * 0.2f + 0.9f);
        player.sendOverlayMessage(message);
    }

    private void startUrnGracePeriod() {
        urnGraceEnd = this.tickCount + URN_GRACE_TICKS;
    }

    /**
     * Whether the player's click should be ignored, because it is probably left over from moving items. Holding the button
     * down clicks faster than the grace period, so each click starts it over.
     */
    private boolean isInUrnGracePeriod() {
        if (this.tickCount >= urnGraceEnd) {
            return false;
        }
        this.startUrnGracePeriod();
        return true;
    }

    /**
     * Whether the player can use the screens for this loginar's urns.
     */
    public boolean canAccessUrns(Player player) {
        return this.isAlive() && !this.isBaby() && this.isOwnedBy(player) && this.distanceToSqr(player) <= URN_MENU_RANGE * URN_MENU_RANGE;
    }

    private void openCarriedUrnsMenu(Player player) {
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> new CarriedUrnsMenu(id, inventory, this),
                TextUtil.translate("container", "carried_urns", this.getDisplayName())
        ));
    }

    /**
     * Opens the contents of a carried urn. Does nothing if the slot is empty.
     */
    public void openCarriedUrn(ServerPlayer player, int slot) {
        ItemStack urn = carriedUrns.getItem(slot);
        if (urn.isEmpty()) {
            return;
        }
        carriedUrns.setLastUsedSlot(slot);
        player.openMenu(new ExtraDataMenuProvider(
                new SimpleMenuProvider((id, inventory, p) -> new CarriedUrnMenu(id, inventory, this, slot), urn.getHoverName()),
                buf -> LoginarUrnBackpackMenu.writeClientData(buf, urn, player.getInventory())
        ));
        this.level().playSound(null, this, LsSounds.URN_OPEN.get(), this.getSoundSource(), 0.5f, this.random.nextFloat() * 0.1f + 0.9f);
    }

    private boolean tryDyeArmor(Player player, ItemStack stack) {
        DyeColor dye = stack.get(DataComponents.DYE);
        ItemStack armor = this.getBodyArmorItem();
        if (dye == null || !armor.is(LsTags.Items.LOGINAR_ARMOR_BODY)) {
            return false;
        }
        DyedItemColor oldColor = armor.get(DataComponents.DYED_COLOR);
        DyedItemColor newColor = DyedItemColor.applyDyes(oldColor, List.of(dye));
        if (newColor.equals(oldColor)) {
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
        return (this.getAge() == 0 && this.canFallInLove()) || this.canAgeUp();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (!this.level().isClientSide() || this.isBaby() && this.isFood(heldItem)) {
            if (this.isTame()) {
                if (this.isOwnedBy(player) && (this.tryUsePresentedUrn(player, hand, heldItem) || this.tryAddUrn(player, hand, heldItem))) {
                    return InteractionResult.SUCCESS;
                } else if (this.isOwnedBy(player) && this.isInUrnGracePeriod()) {
                    return InteractionResult.SUCCESS;
                } else if (hand == InteractionHand.MAIN_HAND && heldItem.isEmpty() && player.isSecondaryUseActive() && this.canAccessUrns(player)) {
                    this.openCarriedUrnsMenu(player);
                    return InteractionResult.SUCCESS;
                } else if (this.isFood(heldItem) && this.getHealth() < this.getMaxHealth()) {
                    this.heal(4.0f);
                    heldItem.consume(1, player);
                    this.playEatAnimation();
                    this.gameEvent(GameEvent.EAT);
                    return InteractionResult.SUCCESS;
                } else {
                    if (this.isOwnedBy(player) && (this.tryDyeArmor(player, heldItem) || this.tryEquipArmor(player, heldItem))) {
                        return InteractionResult.SUCCESS;
                    } else {
                        InteractionResult result = super.mobInteract(player, hand);
                        if (!result.consumesAction() && this.isOwnedBy(player)) {
                            this.setOrderedToSit(!this.isOrderedToSit());
                            this.jumping = false;
                            this.navigation.stop();
                            this.setTarget(null);
                            return InteractionResult.SUCCESS.withoutItem();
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
