package net.silentchaos512.loginar.gametest;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.SeededContainerLoot;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.lib.util.Color;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.block.urn.LoginarUrnBackpackMenu;
import net.silentchaos512.loginar.block.urn.LoginarUrnBlockEntity;
import net.silentchaos512.loginar.block.urn.UrnHelper;
import net.silentchaos512.loginar.compat.SgearCompat;
import net.silentchaos512.loginar.entity.CarriedUrnMenu;
import net.silentchaos512.loginar.entity.CarriedUrns;
import net.silentchaos512.loginar.entity.CarriedUrnsMenu;
import net.silentchaos512.loginar.entity.FriendlyLoginar;
import net.silentchaos512.loginar.entity.LoginarAntennaState;
import net.silentchaos512.loginar.item.LoginarArmorMaterial;
import net.silentchaos512.loginar.setup.LsBlocks;
import net.silentchaos512.loginar.setup.LsDataComponents;
import net.silentchaos512.loginar.setup.LsEnchantments;
import net.silentchaos512.loginar.setup.LsEntityTypes;
import net.silentchaos512.loginar.setup.LsItems;
import net.silentchaos512.loginar.setup.UrnTypes;
import net.silentchaos512.loginar.util.Const;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/**
 * Game tests for loginars and urns. Run with the gameTestServer task.
 */
public final class LsGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, LoginarMod.MOD_ID);

    /**
     * An empty structure as large as the pool (8x6x4). The game only keeps the chunks inside the structure loaded, so
     * entities outside of it may not tick.
     */
    private static final Identifier STRUCTURE = LoginarMod.getId("game_test/pool");

    /** Length of the pool along the X axis. The pool is at X = 1 to POOL_LENGTH, with solid ground at both ends. */
    private static final int POOL_LENGTH = 6;

    private static final int TINY_URN_SIZE = UrnTypes.TINY.totalInventorySize();

    static {
        FUNCTIONS.register("loginar_armor_equipping", () -> LsGameTests::armorEquipping);
        FUNCTIONS.register("loginar_armor_dyeing", () -> LsGameTests::armorDyeing);
        FUNCTIONS.register("loginar_armor_rain_protection", () -> LsGameTests::rainProtection);
        FUNCTIONS.register("loginar_hurt_by_water", () -> LsGameTests::hurtByWater);
        FUNCTIONS.register("loginar_stands_on_water", () -> LsGameTests::standsOnWater);
        FUNCTIONS.register("loginar_rises_to_surface", () -> LsGameTests::risesToSurface);
        FUNCTIONS.register("loginar_walks_across_water", () -> LsGameTests::walksAcrossWater);
        FUNCTIONS.register("friendly_loginar_stands_on_lava", () -> helper -> standsOnLava(helper, LsEntityTypes.FRIENDLY_LOGINAR.get()));
        FUNCTIONS.register("wild_loginar_stands_on_lava", () -> helper -> standsOnLava(helper, LsEntityTypes.LOGINAR.get()));
        FUNCTIONS.register("loginar_armor_advancement", () -> LsGameTests::armorAdvancement);
        FUNCTIONS.register("loginar_breeding_drops_egg", () -> helper -> breedingLaysEgg(helper, false));
        FUNCTIONS.register("loginar_breeding_lays_egg_on_magma", () -> helper -> breedingLaysEgg(helper, true));
        FUNCTIONS.register("loginar_beg_only_when_wanting_food", () -> LsGameTests::wantsFood);
        FUNCTIONS.register("urn_insert_merges_first", () -> LsGameTests::urnInsertMergesFirst);
        FUNCTIONS.register("urn_insert_overflow", () -> LsGameTests::urnInsertOverflow);
        FUNCTIONS.register("backpack_urn_locked_in_hotbar", () -> helper -> backpackUrnLocked(helper, 0));
        FUNCTIONS.register("backpack_urn_locked_in_inventory", () -> helper -> backpackUrnLocked(helper, 20));
        FUNCTIONS.register("backpack_urn_locked_in_offhand", () -> helper -> backpackUrnLocked(helper, Inventory.SLOT_OFFHAND));
        FUNCTIONS.register("backpack_urn_closes_when_removed", () -> LsGameTests::backpackUrnClosesWhenRemoved);
        FUNCTIONS.register("backpack_urn_offhand_swap", () -> LsGameTests::backpackUrnOffhandSwap);
        FUNCTIONS.register("carried_urn_adding", () -> LsGameTests::carriedUrnAdding);
        FUNCTIONS.register("carried_urn_save_load", () -> LsGameTests::carriedUrnSaveLoad);
        FUNCTIONS.register("carried_urn_death_drops", () -> LsGameTests::carriedUrnDeathDrops);
        FUNCTIONS.register("carried_urn_visible", () -> LsGameTests::carriedUrnVisible);
        FUNCTIONS.register("carried_urn_advancement", () -> LsGameTests::carriedUrnAdvancement);
        FUNCTIONS.register("carried_urns_menu", () -> LsGameTests::carriedUrnsMenu);
        FUNCTIONS.register("carried_urn_menu_contents", () -> LsGameTests::carriedUrnMenuContents);
        FUNCTIONS.register("carried_urn_menu_validity", () -> LsGameTests::carriedUrnMenuValidity);
        FUNCTIONS.register("urn_extract", () -> LsGameTests::urnExtract);
        FUNCTIONS.register("carried_urn_presenting", () -> LsGameTests::carriedUrnPresenting);
        FUNCTIONS.register("carried_urn_presenting_food", () -> LsGameTests::carriedUrnPresentingFood);
        FUNCTIONS.register("carried_urn_presenting_best_urn", () -> LsGameTests::carriedUrnPresentingBestUrn);
        FUNCTIONS.register("carried_urn_deposit", () -> LsGameTests::carriedUrnDeposit);
        FUNCTIONS.register("carried_urn_deposit_ignores_supplier", () -> LsGameTests::carriedUrnDepositIgnoresSupplier);
        FUNCTIONS.register("carried_urn_withdraw", () -> LsGameTests::carriedUrnWithdraw);
        FUNCTIONS.register("carried_urn_grace_period", () -> LsGameTests::carriedUrnGracePeriod);
        FUNCTIONS.register("carried_urn_holds_still", () -> LsGameTests::carriedUrnHoldsStill);
        if (SgearCompat.isLoaded()) {
            SgearGameTests.register(FUNCTIONS);
        }
    }

    private LsGameTests() {}

    public static void register(IEventBus modEventBus) {
        FUNCTIONS.register(modEventBus);
        modEventBus.addListener(LsGameTests::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(LoginarMod.getId("default"));
        var data = new TestData<>(
                environment, Level.OVERWORLD, STRUCTURE, 200, 1, true, Rotation.NONE, false, 1, 1, true, 12
        );
        for (DeferredHolder<Consumer<GameTestHelper>, ? extends Consumer<GameTestHelper>> function : FUNCTIONS.getEntries()) {
            ResourceKey<Consumer<GameTestHelper>> key = ResourceKey.create(Registries.TEST_FUNCTION, function.getId());
            event.registerTest(function.getId(), d -> new FunctionGameTestInstance(key, d), data);
        }
    }

    private static void armorEquipping(GameTestHelper helper) {
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        Player stranger = helper.makeMockPlayer(GameType.SURVIVAL);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        loginar.tame(owner);

        ItemStack armor = bodyArmor(LoginarArmorMaterial.IRON);
        stranger.setItemInHand(InteractionHand.MAIN_HAND, armor);
        loginar.mobInteract(stranger, InteractionHand.MAIN_HAND);
        helper.assertTrue(loginar.getBodyArmorItem().isEmpty(), "Only the owner should be able to equip armor");

        owner.setItemInHand(InteractionHand.MAIN_HAND, armor);
        loginar.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.assertTrue(loginar.getBodyArmorItem().is(LsItems.LOGINAR_BODY_ARMOR.get(LoginarArmorMaterial.IRON)), "Body armor was not equipped");
        helper.assertTrue(owner.getMainHandItem().isEmpty(), "Body armor was not consumed");

        owner.setItemInHand(InteractionHand.MAIN_HAND, boots(LoginarArmorMaterial.DIAMOND));
        loginar.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.assertTrue(loginar.getItemBySlot(EquipmentSlot.FEET).is(LsItems.LOGINAR_BOOTS.get(LoginarArmorMaterial.DIAMOND)), "Boots were not equipped");

        // Attribute modifiers are applied on the next tick
        helper.runAtTickTime(5, () -> {
            helper.assertTrue(loginar.getArmorValue() == 5 + 3, "Wrong armor value: " + loginar.getArmorValue());
            float health = loginar.getHealth();
            loginar.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1f);
            loginar.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(loginar), 10f);
            helper.assertTrue(health - loginar.getHealth() < 10f, "Armor did not reduce damage");
            helper.assertTrue(loginar.getBodyArmorItem().isDamaged(), "Body armor did not lose durability");
            helper.assertTrue(loginar.getItemBySlot(EquipmentSlot.FEET).isDamaged(), "Boots did not lose durability");
            helper.succeed();
        });
    }

    private static void armorDyeing(GameTestHelper helper) {
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        loginar.tame(owner);
        loginar.setItemSlot(EquipmentSlot.BODY, bodyArmor(LoginarArmorMaterial.GOLD));
        owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DYE.pick(DyeColor.LIME), 2));

        loginar.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.assertTrue(loginar.getBodyArmorItem().has(DataComponents.DYED_COLOR), "Armor was not dyed");
        helper.assertTrue(owner.getMainHandItem().getCount() == 1, "Dye was not consumed");

        loginar.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.assertTrue(owner.getMainHandItem().getCount() == 1, "Dye should not be wasted on armor which already has that color");
        helper.succeed();
    }

    private static void rainProtection(GameTestHelper helper) {
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        // Wait for sky light to be updated
        helper.runAtTickTime(40, () -> {
            whileRaining(helper, loginar, () -> {
                helper.assertTrue(loginar.isInWaterOrRain(), "Loginar without armor should be hurt by rain");
                loginar.setItemSlot(EquipmentSlot.FEET, waterWalkingBoots(helper));
                helper.assertTrue(loginar.isInWaterOrRain(), "Boots should not protect from rain");
                loginar.setItemSlot(EquipmentSlot.BODY, bodyArmor(LoginarArmorMaterial.COPPER));
                helper.assertTrue(!loginar.isInWaterOrRain(), "Body armor should protect from rain");
            });
            helper.succeed();
        });
    }

    /** Makes it rain on the loginar while running the checks. Sky light must be up to date. */
    static void whileRaining(GameTestHelper helper, FriendlyLoginar loginar, Runnable checks) {
        ServerLevel level = helper.getLevel();
        float oldRain = level.getRainLevel(1f);
        try {
            // The biome of the test world is random, and may not have rain
            FillBiomeCommand.fill(level, loginar.blockPosition(), loginar.blockPosition(), level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS));
            // Only rains for the duration of the checks, so other tests are not affected
            level.setRainLevel(1f);
            BlockPos pos = loginar.blockPosition();
            helper.assertTrue(level.isRainingAt(pos), "It should be raining, biome is " + level.getBiome(pos).getRegisteredName() + ", can see sky: " + level.canSeeSky(pos));
            checks.run();
        } finally {
            level.setRainLevel(oldRain);
        }
    }

    private static void hurtByWater(GameTestHelper helper) {
        buildPool(helper);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(3.5, 3.5, 1.5));
        loginar.setItemSlot(EquipmentSlot.BODY, bodyArmor(LoginarArmorMaterial.NETHERITE));
        loginar.setItemSlot(EquipmentSlot.FEET, boots(LoginarArmorMaterial.NETHERITE));
        helper.succeedWhen(() -> helper.assertTrue(loginar.getHealth() < loginar.getMaxHealth(), "Body armor and plain boots should not protect a loginar in water. Position: " + helper.relativeVec(loginar.position()) + ", in water: " + loginar.isInWater() + ", health: " + loginar.getHealth()));
    }

    private static void standsOnWater(GameTestHelper helper) {
        buildPool(helper);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(3.5, 4, 1.5));
        loginar.setItemSlot(EquipmentSlot.FEET, waterWalkingBoots(helper));
        helper.runAtTickTime(60, () -> {
            assertOnSurface(helper, loginar);
            helper.assertTrue(loginar.getHealth() == loginar.getMaxHealth(), "Loginar standing on water was hurt");
            helper.succeed();
        });
    }

    private static void risesToSurface(GameTestHelper helper) {
        buildPool(helper);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(3.5, 1, 1.5));
        loginar.setItemSlot(EquipmentSlot.FEET, waterWalkingBoots(helper));
        helper.runAtTickTime(60, () -> {
            assertOnSurface(helper, loginar);
            helper.succeed();
        });
    }

    private static void walksAcrossWater(GameTestHelper helper) {
        buildPool(helper);
        FriendlyLoginar loginar = helper.spawn(LsEntityTypes.FRIENDLY_LOGINAR.get(), new Vec3(0.5, 3, 1.5));
        // Only follow the path set by this test
        loginar.goalSelector.removeAllGoals(goal -> true);
        loginar.targetSelector.removeAllGoals(goal -> true);
        loginar.setItemSlot(EquipmentSlot.FEET, waterWalkingBoots(helper));
        Vec3 target = helper.absoluteVec(new Vec3(POOL_LENGTH + 1.5, 3, 1.5));
        helper.runAtTickTime(10, () -> helper.assertTrue(loginar.getNavigation().moveTo(target.x, target.y, target.z, 1.0), "No path across the water"));
        helper.succeedWhen(() -> {
            helper.assertTrue(loginar.position().distanceTo(target) < 1.0, "Loginar did not cross the water");
            helper.assertTrue(loginar.getHealth() == loginar.getMaxHealth(), "Loginar was hurt while crossing the water");
        });
    }

    private static void standsOnLava(GameTestHelper helper, EntityType<? extends Mob> type) {
        buildPool(helper, Blocks.LAVA);
        Mob loginar = helper.spawnWithNoFreeWill(type, new Vec3(3.5, 4, 1.5));
        helper.runAtTickTime(60, () -> {
            double height = helper.relativeVec(loginar.position()).y;
            helper.assertTrue(loginar.onGround() && !loginar.isInLava() && height > 2.9 && height < 3.0, "Loginar is not standing on the lava, height is " + height);
            helper.assertTrue(loginar.getHealth() == loginar.getMaxHealth(), "Loginar standing on lava was hurt");
            helper.succeed();
        });
    }

    private static void armorAdvancement(GameTestHelper helper) {
        ServerPlayer owner = helper.makeMockServerPlayerInLevel();
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        loginar.tame(owner);
        var advancement = helper.getLevel().getServer().getAdvancements().get(LoginarMod.getId("armored_loginar"));
        helper.assertTrue(advancement != null, "Advancement is missing");
        var progress = owner.getAdvancements().getOrStartProgress(advancement);

        useOn(owner, loginar, bodyArmor(LoginarArmorMaterial.IRON));
        helper.assertTrue(!progress.isDone(), "Advancement was granted for body armor alone");
        useOn(owner, loginar, boots(LoginarArmorMaterial.GOLD));
        helper.assertTrue(progress.isDone(), "Advancement was not granted for body armor and boots");
        owner.discard();
        helper.succeed();
    }

    /** Same as what the server does when a player right-clicks an entity. */
    private static void breedingLaysEgg(GameTestHelper helper, boolean onMagma) {
        for (int x = 0; x <= 2; x++) {
            helper.setBlock(new BlockPos(x, 0, 0), onMagma ? Blocks.MAGMA_BLOCK : Blocks.STONE);
        }
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        FriendlyLoginar partner = spawnLoginar(helper, new Vec3(2.5, 1, 0.5));
        loginar.setInLove(null);
        partner.setInLove(null);
        helper.assertFalse(loginar.canMate(partner), "Untamed loginars should not breed");

        loginar.tame(owner);
        partner.tame(owner);
        partner.setInSittingPose(true);
        helper.assertFalse(loginar.canMate(partner), "Sitting loginars should not breed");
        partner.setInSittingPose(false);
        helper.assertTrue(loginar.canMate(partner), "Tamed loginars in love should breed");

        loginar.spawnChildFromBreeding(helper.getLevel(), partner);
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(FriendlyLoginar.class, loginar.getBoundingBox().inflate(4)).size() == 2, "Breeding should not spawn a baby");
        helper.assertTrue(loginar.getAge() > 0 && !loginar.isInLove() && !partner.isInLove(), "Parents should be on breeding cooldown");
        BlockPos eggPos = new BlockPos(0, 1, 0);
        if (onMagma) {
            helper.assertBlockPresent(LsBlocks.LOGINAR_EGG.get(), eggPos);
        } else {
            helper.assertBlockNotPresent(LsBlocks.LOGINAR_EGG.get(), eggPos);
            helper.assertItemEntityPresent(LsBlocks.LOGINAR_EGG.get().asItem(), eggPos, 2.0);
        }
        helper.succeed();
    }

    private static void wantsFood(GameTestHelper helper) {
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        helper.assertTrue(loginar.wantsFood(), "Untamed loginars want food for taming");

        loginar.tame(owner);
        helper.assertTrue(loginar.wantsFood(), "Newly tamed loginars want food to heal up to their new max health");
        loginar.setHealth(loginar.getMaxHealth());
        helper.assertTrue(loginar.wantsFood(), "Healthy adults want food for breeding");
        loginar.setInLove(null);
        helper.assertFalse(loginar.wantsFood(), "Loginars already in love do not want food");

        loginar.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 2f);
        helper.assertTrue(loginar.wantsFood(), "Hurt loginars want food for healing");
        loginar.setHealth(loginar.getMaxHealth());

        loginar.resetLove();
        loginar.setAge(6000);
        helper.assertFalse(loginar.wantsFood(), "Loginars on breeding cooldown do not want food");
        loginar.setBaby(true);
        helper.assertTrue(loginar.wantsFood(), "Babies want food for growing up");
        helper.succeed();
    }

    private static void urnInsertMergesFirst(GameTestHelper helper) {
        LoginarUrnBlockEntity urn = placeTinyUrn(helper);
        // Slot 0 is empty, and slot 1 does not match
        urn.setItem(1, new ItemStack(Items.DIRT, 10));
        urn.setItem(2, new ItemStack(Items.COBBLESTONE, 60));
        urn.setItem(3, new ItemStack(Items.COBBLESTONE, 62));

        ItemStack stack = new ItemStack(Items.COBBLESTONE, 5);
        helper.assertTrue(UrnHelper.tryAddItem(urn, stack), "Items were not added");
        assertSlot(helper, urn, 0, ItemStack.EMPTY);
        assertSlot(helper, urn, 1, new ItemStack(Items.DIRT, 10));
        assertSlot(helper, urn, 2, new ItemStack(Items.COBBLESTONE, 64));
        assertSlot(helper, urn, 3, new ItemStack(Items.COBBLESTONE, 63));
        helper.assertTrue(stack.isEmpty(), "Added items were not removed from the stack");

        // Whatever does not fit in partial stacks goes in the first empty slot
        stack = new ItemStack(Items.COBBLESTONE, 11);
        helper.assertTrue(UrnHelper.tryAddItem(urn, stack), "Items were not added");
        assertSlot(helper, urn, 0, new ItemStack(Items.COBBLESTONE, 10));
        assertSlot(helper, urn, 3, new ItemStack(Items.COBBLESTONE, 64));
        helper.assertTrue(stack.isEmpty(), "Added items were not removed from the stack");
        helper.succeed();
    }

    private static void urnInsertOverflow(GameTestHelper helper) {
        LoginarUrnBlockEntity urn = placeTinyUrn(helper);
        for (int i = 0; i < urn.getContainerSize(); ++i) {
            urn.setItem(i, new ItemStack(Items.DIRT, 64));
        }
        urn.setItem(4, new ItemStack(Items.ENDER_PEARL, 14));
        urn.setItem(7, new ItemStack(Items.ENDER_PEARL, 15));

        ItemStack stack = new ItemStack(Items.ENDER_PEARL, 10);
        helper.assertTrue(UrnHelper.tryAddItem(urn, stack), "Items were not added");
        assertSlot(helper, urn, 4, new ItemStack(Items.ENDER_PEARL, 16));
        assertSlot(helper, urn, 7, new ItemStack(Items.ENDER_PEARL, 16));
        helper.assertTrue(stack.getCount() == 7, "Wrong amount left over: " + stack.getCount());

        helper.assertFalse(UrnHelper.tryAddItem(urn, stack), "Items were added to a full urn");
        helper.assertTrue(stack.getCount() == 7, "Items were lost to a full urn");

        urn.setItem(0, ItemStack.EMPTY);
        ItemStack otherUrn = new ItemStack(LsBlocks.TINY_LOGINAR_URN.get());
        helper.assertFalse(UrnHelper.tryAddItem(urn, otherUrn), "Urns should not store other urns");
        helper.assertTrue(otherUrn.getCount() == 1, "Refused items were lost");
        helper.succeed();
    }

    /** Tries every way of moving the open urn, then checks that items stored afterward end up in it. */
    private static void backpackUrnLocked(GameTestHelper helper, int urnInventorySlot) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        ItemStack urn = new ItemStack(LsBlocks.TINY_LOGINAR_URN.get());
        player.getInventory().setItem(urnInventorySlot, urn);
        player.getInventory().setItem(10, new ItemStack(Items.DIRT, 64));
        LoginarUrnBackpackMenu menu = openBackpackUrn(player, urn);
        final int dirtSlot = TINY_URN_SIZE + 1;

        if (urnInventorySlot != Inventory.SLOT_OFFHAND) {
            int urnSlot = TINY_URN_SIZE + (urnInventorySlot < 9 ? urnInventorySlot + 27 : urnInventorySlot - 9);
            helper.assertTrue(menu.getSlot(urnSlot).getItem() == urn, "Test is clicking the wrong slot");
            menu.clicked(urnSlot, 0, ContainerInput.PICKUP, player);
            menu.clicked(urnSlot, 1, ContainerInput.PICKUP, player);
            menu.clicked(urnSlot, 0, ContainerInput.QUICK_MOVE, player);
            menu.clicked(urnSlot, 0, ContainerInput.THROW, player);
            menu.clicked(urnSlot, 1, ContainerInput.THROW, player);
            menu.clicked(urnSlot, 3, ContainerInput.SWAP, player);
            menu.clicked(urnSlot, Inventory.SLOT_OFFHAND, ContainerInput.SWAP, player);
        }
        if (urnInventorySlot < 9 || urnInventorySlot == Inventory.SLOT_OFFHAND) {
            // Swap from other slots, using the key for the slot the urn is in
            menu.clicked(dirtSlot, urnInventorySlot, ContainerInput.SWAP, player);
            menu.clicked(0, urnInventorySlot, ContainerInput.SWAP, player);
        }
        helper.assertTrue(player.getInventory().getItem(urnInventorySlot) == urn && !urn.isEmpty(), "The open urn was moved");
        helper.assertTrue(menu.getCarried().isEmpty(), "The open urn was picked up");
        helper.assertTrue(menu.stillValid(player), "The menu should stay open");

        menu.clicked(dirtSlot, 0, ContainerInput.QUICK_MOVE, player);
        helper.assertTrue(player.getInventory().getItem(10).isEmpty(), "Dirt was not moved to the urn");
        ItemStack stored = UrnHelper.getItemsMutableCopy(urn).getFirst();
        helper.assertTrue(ItemStack.matches(stored, new ItemStack(Items.DIRT, 64)), "Urn has " + stored + " instead of the dirt");
        player.discard();
        helper.succeed();
    }

    private static void backpackUrnClosesWhenRemoved(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        ItemStack urn = new ItemStack(LsBlocks.TINY_LOGINAR_URN.get());
        player.getInventory().setItem(20, urn);
        LoginarUrnBackpackMenu menu = openBackpackUrn(player, urn);
        helper.assertTrue(menu.stillValid(player), "The menu should be valid at first");
        // An equal urn is still not the one the menu is editing
        player.getInventory().setItem(20, urn.copy());
        helper.assertFalse(menu.stillValid(player), "The menu should close when the urn is replaced");
        player.getInventory().setItem(20, ItemStack.EMPTY);
        helper.assertFalse(menu.stillValid(player), "The menu should close when the urn is removed");
        player.discard();
        helper.succeed();
    }

    private static void backpackUrnOffhandSwap(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        ItemStack urn = new ItemStack(LsBlocks.TINY_LOGINAR_URN.get());
        player.getInventory().setItem(20, urn);
        player.getInventory().setItem(10, new ItemStack(Items.DIRT, 64));
        LoginarUrnBackpackMenu menu = openBackpackUrn(player, urn);
        menu.clicked(TINY_URN_SIZE + 1, Inventory.SLOT_OFFHAND, ContainerInput.SWAP, player);
        helper.assertTrue(player.getOffhandItem().is(Items.DIRT), "Dirt was not swapped to the offhand");
        menu.clicked(0, Inventory.SLOT_OFFHAND, ContainerInput.SWAP, player);
        helper.assertTrue(player.getOffhandItem().isEmpty(), "Dirt was not swapped out of the offhand");
        ItemStack stored = UrnHelper.getItemsMutableCopy(urn).getFirst();
        helper.assertTrue(ItemStack.matches(stored, new ItemStack(Items.DIRT, 64)), "Urn has " + stored + " instead of the dirt");
        player.discard();
        helper.succeed();
    }

    /** Skips sending the menu, because mock players cannot receive it. */
    private static LoginarUrnBackpackMenu openBackpackUrn(ServerPlayer player, ItemStack urn) {
        LoginarUrnBackpackMenu menu = new LoginarUrnBackpackMenu(1, player.getInventory(), urn);
        player.containerMenu = menu;
        return menu;
    }

    private static void carriedUrnAdding(GameTestHelper helper) {
        ServerPlayer owner = helper.makeMockServerPlayerInLevel();
        // Mock server players start in creative mode, which keeps used items
        owner.setGameMode(GameType.SURVIVAL);
        Player stranger = helper.makeMockPlayer(GameType.SURVIVAL);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        ItemStack urn = filledUrn(UrnTypes.SMALL, 11);

        assertUrnRefused(helper, loginar, owner, InteractionHand.MAIN_HAND, urn, "Untamed loginars should not take urns");
        loginar.tame(owner);
        loginar.setOrderedToSit(false);
        assertUrnRefused(helper, loginar, stranger, InteractionHand.MAIN_HAND, urn, "Only the owner should be able to add urns");
        assertUrnRefused(helper, loginar, owner, InteractionHand.OFF_HAND, urn, "Urns should not be added from the offhand");
        loginar.setBaby(true);
        assertUrnRefused(helper, loginar, owner, InteractionHand.MAIN_HAND, urn, "Babies should not take urns");
        loginar.setBaby(false);
        loginar.setOrderedToSit(false);

        ItemStack unopened = new ItemStack(LsBlocks.TINY_LOGINAR_URN.get());
        unopened.set(DataComponents.CONTAINER_LOOT, new SeededContainerLoot(Const.CHESTS_LOGINAR_DUNGEON, 0));
        assertUrnRefused(helper, loginar, owner, InteractionHand.MAIN_HAND, unopened, "Urns with unopened loot should be refused");

        for (int i = 0; i < CarriedUrns.SIZE; ++i) {
            owner.setItemInHand(InteractionHand.MAIN_HAND, filledUrn(UrnTypes.SMALL, i + 1));
            loginar.mobInteract(owner, InteractionHand.MAIN_HAND);
            helper.assertTrue(owner.getMainHandItem().isEmpty(), "Urn " + i + " was not taken from the player");
            helper.assertTrue(ItemStack.matches(loginar.getCarriedUrns().getItem(i), filledUrn(UrnTypes.SMALL, i + 1)), "Urn " + i + " was not added intact");
            helper.assertTrue(loginar.getCarriedUrns().getLastUsedSlot() == i, "The added urn should be the last used");
        }
        owner.setItemInHand(InteractionHand.MAIN_HAND, urn);
        loginar.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.assertTrue(owner.getMainHandItem() == urn && urn.getCount() == 1, "A fifth urn should be refused");
        helper.assertFalse(loginar.isOrderedToSit(), "Using urns should not make the loginar sit");
        owner.discard();
        helper.succeed();
    }

    private static void assertUrnRefused(GameTestHelper helper, FriendlyLoginar loginar, Player player, InteractionHand hand, ItemStack urn, String message) {
        player.setItemInHand(hand, urn);
        loginar.mobInteract(player, hand);
        helper.assertTrue(loginar.getCarriedUrns().isEmpty() && player.getItemInHand(hand) == urn && urn.getCount() == 1, message);
        player.setItemInHand(hand, ItemStack.EMPTY);
    }

    private static void carriedUrnSaveLoad(GameTestHelper helper) {
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        ItemStack first = filledUrn(UrnTypes.SUPER, 64);
        ItemStack second = filledUrn(UrnTypes.TINY, 5);
        loginar.getCarriedUrns().add(first);
        loginar.getCarriedUrns().add(second);

        FriendlyLoginar loaded = copyThroughSave(helper, loginar);
        helper.assertTrue(ItemStack.matches(loaded.getCarriedUrns().getItem(0), first), "First urn changed");
        helper.assertTrue(ItemStack.matches(loaded.getCarriedUrns().getItem(1), second), "Second urn changed");
        helper.assertTrue(loaded.getCarriedUrns().getItem(2).isEmpty(), "Extra urn appeared");
        helper.assertTrue(loaded.getCarriedUrns().getLastUsedSlot() == 1, "Last used slot was not saved");

        // Same as a loginar from before urns could be carried
        loginar.getCarriedUrns().removeAll();
        loaded = copyThroughSave(helper, loginar);
        helper.assertTrue(loaded.getCarriedUrns().isEmpty(), "Loginar without urns loaded with some");
        helper.assertTrue(loaded.getCarriedUrns().getLastUsedSlot() == -1, "There should be no last used urn");
        helper.succeed();
    }

    private static FriendlyLoginar copyThroughSave(GameTestHelper helper, FriendlyLoginar loginar) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        loginar.saveWithoutId(output);
        FriendlyLoginar copy = new FriendlyLoginar(LsEntityTypes.FRIENDLY_LOGINAR.get(), helper.getLevel());
        copy.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));
        return copy;
    }

    private static void carriedUrnDeathDrops(GameTestHelper helper) {
        buildPool(helper, Blocks.LAVA);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(3.5, 3, 1.5));
        ItemStack first = filledUrn(UrnTypes.HUGE, 64);
        ItemStack second = filledUrn(UrnTypes.TINY, 5);
        loginar.getCarriedUrns().add(first);
        loginar.getCarriedUrns().add(second);
        ItemStack original = loginar.getCarriedUrns().getItem(0);
        // A control, to show that the lava does destroy items
        ItemEntity control = helper.spawnItem(Items.DIRT, new Vec3(3.5, 3, 1.5));

        loginar.kill(helper.getLevel());
        helper.assertTrue(loginar.getCarriedUrns().isEmpty(), "Dead loginar still has its urns");
        helper.runAtTickTime(100, () -> {
            helper.assertTrue(control.isRemoved(), "Lava did not destroy the control item");
            var drops = helper.getEntities(EntityTypes.ITEM).stream().map(ItemEntity::getItem).filter(UrnHelper::isUrn).toList();
            helper.assertTrue(drops.size() == 2, "Expected 2 urns, found " + drops.size());
            helper.assertTrue(drops.stream().anyMatch(s -> ItemStack.matches(s, first)), "First urn was lost or changed");
            helper.assertTrue(drops.stream().anyMatch(s -> ItemStack.matches(s, second)), "Second urn was lost or changed");
            helper.assertTrue(drops.stream().noneMatch(s -> s == original), "Dropped urns should be copies");
            helper.succeed();
        });
    }

    private static void carriedUrnVisible(GameTestHelper helper) {
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        CarriedUrns urns = loginar.getCarriedUrns();
        ItemStack tiny = filledUrn(UrnTypes.TINY, 1);
        ItemStack huge = filledUrn(UrnTypes.HUGE, 64);
        urns.add(tiny);
        urns.add(huge);
        loginar.tick();
        ItemStack visible = loginar.getVisibleUrn();
        helper.assertTrue(ItemStack.matches(visible, UrnTypes.HUGE.block().get().makeStack(new Color(0x123456), new Color(0x654321))),
                "Should show the last urn used, with its colors and without its contents or upgrades");

        // Changing the contents must not send another update to every nearby player
        urns.getItem(1).remove(LsDataComponents.CONTAINED_ITEMS);
        loginar.tick();
        helper.assertTrue(loginar.getVisibleUrn() == visible, "Visible urn should not be updated when only the contents change");
        helper.assertTrue(CarriedUrns.hasSameAppearance(copyThroughSave(helper, loginar).getVisibleUrn(), huge), "Visible urn should be set as soon as the loginar loads");

        urns.getItem(1).set(LsDataComponents.URN_GEM_COLOR, new Color(0xFFFFFF));
        loginar.tick();
        helper.assertTrue(CarriedUrns.hasSameAppearance(loginar.getVisibleUrn(), urns.getItem(1)), "Visible urn should be updated when its color changes");

        urns.removeItemNoUpdate(1);
        loginar.tick();
        helper.assertTrue(CarriedUrns.hasSameAppearance(loginar.getVisibleUrn(), tiny), "Should show the first remaining urn");
        urns.removeItemNoUpdate(0);
        loginar.tick();
        helper.assertTrue(loginar.getVisibleUrn().isEmpty(), "Should not show an urn after they are all removed");
        helper.succeed();
    }

    private static void carriedUrnAdvancement(GameTestHelper helper) {
        var advancement = helper.getLevel().getServer().getAdvancements().get(LoginarMod.getId("urn_carrier"));
        helper.assertTrue(advancement != null, "Advancement is missing");
        ItemStack unopened = new ItemStack(LsBlocks.TINY_LOGINAR_URN.get());
        unopened.set(DataComponents.CONTAINER_LOOT, new SeededContainerLoot(Const.CHESTS_LOGINAR_DUNGEON, 0));

        // By using the urn on the loginar
        ServerPlayer owner = makeOwnerNear(helper);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        loginar.tame(owner);
        var progress = owner.getAdvancements().getOrStartProgress(advancement);
        useOn(owner, loginar, unopened.copy());
        helper.assertFalse(progress.isDone(), "Advancement was granted for an urn the loginar can't carry");
        useOn(owner, loginar, filledUrn(UrnTypes.TINY, 1));
        helper.assertTrue(progress.isDone(), "Advancement was not granted for using an urn on the loginar");

        // Through the screen
        ServerPlayer other = makeOwnerNear(helper);
        FriendlyLoginar second = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        second.tame(other);
        progress = other.getAdvancements().getOrStartProgress(advancement);
        CarriedUrnsMenu menu = new CarriedUrnsMenu(1, other.getInventory(), second);
        other.getInventory().setItem(9, unopened.copy());
        other.getInventory().setItem(10, filledUrn(UrnTypes.TINY, 1));
        menu.clicked(CarriedUrns.SIZE, 0, ContainerInput.QUICK_MOVE, other);
        helper.assertFalse(progress.isDone(), "Advancement was granted for an urn the loginar can't carry in the screen");
        menu.clicked(CarriedUrns.SIZE + 1, 0, ContainerInput.QUICK_MOVE, other);
        helper.assertTrue(progress.isDone(), "Advancement was not granted for adding an urn in the screen");
        owner.discard();
        other.discard();
        helper.succeed();
    }

    private static void carriedUrnsMenu(GameTestHelper helper) {
        ServerPlayer owner = makeOwnerNear(helper);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        loginar.tame(owner);
        CarriedUrns urns = loginar.getCarriedUrns();
        CarriedUrnsMenu menu = new CarriedUrnsMenu(1, owner.getInventory(), loginar);
        ItemStack urn = filledUrn(UrnTypes.SMALL, 11);
        ItemStack unopened = new ItemStack(LsBlocks.TINY_LOGINAR_URN.get());
        unopened.set(DataComponents.CONTAINER_LOOT, new SeededContainerLoot(Const.CHESTS_LOGINAR_DUNGEON, 0));
        owner.getInventory().setItem(9, urn.copy());
        owner.getInventory().setItem(10, unopened);
        owner.getInventory().setItem(11, new ItemStack(Items.DIRT, 64));
        final int inventory = CarriedUrns.SIZE;

        // Only urns can go in, by shift-clicking or placing
        for (int i = 0; i < 3; ++i) {
            menu.clicked(inventory + i, 0, ContainerInput.QUICK_MOVE, owner);
        }
        helper.assertTrue(ItemStack.matches(urns.getItem(0), urn), "Urn was not moved to the loginar intact");
        helper.assertTrue(owner.getInventory().getItem(9).isEmpty(), "Urn was duplicated");
        helper.assertTrue(urns.getItem(1).isEmpty(), "Loginar took something it should not carry");
        menu.clicked(inventory + 2, 0, ContainerInput.PICKUP, owner);
        menu.clicked(1, 0, ContainerInput.PICKUP, owner);
        helper.assertTrue(urns.getItem(1).isEmpty() && menu.getCarried().getCount() == 64, "Dirt was placed in an urn slot");
        menu.clicked(inventory + 2, 0, ContainerInput.PICKUP, owner);

        // Move between slots, then take it back
        menu.clicked(0, 0, ContainerInput.PICKUP, owner);
        helper.assertTrue(urns.isEmpty() && urns.getLastUsedSlot() == -1, "Urn was not picked up");
        menu.clicked(3, 0, ContainerInput.PICKUP, owner);
        helper.assertTrue(ItemStack.matches(urns.getItem(3), urn) && urns.getLastUsedSlot() == 3, "Urn was not placed in the last slot");
        helper.assertTrue(menu.canOpenUrn(3), "Should be able to open the urn");
        for (int slot : new int[]{-1, 0, CarriedUrns.SIZE, inventory + 2}) {
            helper.assertFalse(menu.canOpenUrn(slot) || menu.clickMenuButton(owner, slot), "Should not be able to open slot " + slot);
        }
        menu.clicked(3, 0, ContainerInput.QUICK_MOVE, owner);
        helper.assertTrue(urns.isEmpty(), "Urn was not taken back");
        int found = 0;
        for (ItemStack stack : owner.getInventory()) {
            found += ItemStack.matches(stack, urn) ? 1 : 0;
        }
        helper.assertTrue(found == 1, "Player should have one intact urn, found " + found);
        owner.discard();
        helper.succeed();
    }

    private static void carriedUrnMenuContents(GameTestHelper helper) {
        ServerPlayer owner = makeOwnerNear(helper);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        loginar.tame(owner);
        loginar.getCarriedUrns().add(filledUrn(UrnTypes.TINY, 11));
        owner.getInventory().setItem(9, new ItemStack(Items.DIRT, 64));
        CarriedUrnMenu menu = new CarriedUrnMenu(1, owner.getInventory(), loginar, 0);

        menu.clicked(TINY_URN_SIZE, 0, ContainerInput.QUICK_MOVE, owner);
        menu.clicked(TINY_URN_SIZE - 1, 0, ContainerInput.PICKUP, owner);
        var items = UrnHelper.getItemsMutableCopy(loginar.getCarriedUrns().getItem(0));
        helper.assertTrue(ItemStack.matches(items.getFirst(), new ItemStack(Items.DIRT, 64)), "Dirt was not stored in the carried urn");
        helper.assertTrue(items.getLast().isEmpty(), "Cobblestone was not removed from the carried urn");
        helper.assertTrue(ItemStack.matches(menu.getCarried(), new ItemStack(Items.COBBLESTONE, 11)), "Cobblestone was lost");
        helper.assertTrue(owner.getInventory().getItem(9).isEmpty(), "Dirt was duplicated");
        owner.discard();
        helper.succeed();
    }

    private static void carriedUrnMenuValidity(GameTestHelper helper) {
        ServerPlayer owner = makeOwnerNear(helper);
        ServerPlayer stranger = makeOwnerNear(helper);
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        loginar.tame(owner);
        loginar.getCarriedUrns().add(filledUrn(UrnTypes.TINY, 11));
        CarriedUrnsMenu urnsMenu = new CarriedUrnsMenu(1, owner.getInventory(), loginar);
        CarriedUrnMenu urnMenu = new CarriedUrnMenu(2, owner.getInventory(), loginar, 0);
        helper.assertTrue(urnsMenu.stillValid(owner) && urnMenu.stillValid(owner), "Menus should be valid at first");
        helper.assertFalse(urnsMenu.stillValid(stranger) || urnMenu.stillValid(stranger), "Only the owner should be able to use the menus");

        Vec3 pos = owner.position();
        owner.setPos(pos.add(0, 20, 0));
        helper.assertFalse(urnsMenu.stillValid(owner) || urnMenu.stillValid(owner), "Menus should close when too far away");
        owner.setPos(pos);

        ItemStack urn = loginar.getCarriedUrns().getItem(0);
        loginar.getCarriedUrns().setItem(0, urn.copy());
        helper.assertTrue(urnsMenu.stillValid(owner), "The urns menu does not depend on a certain urn");
        helper.assertFalse(urnMenu.stillValid(owner), "The urn's menu should close when the urn is replaced");
        loginar.getCarriedUrns().setItem(0, urn);
        helper.assertTrue(urnMenu.stillValid(owner), "Menu should be valid with the original urn");

        loginar.kill(helper.getLevel());
        helper.assertFalse(urnsMenu.stillValid(owner) || urnMenu.stillValid(owner), "Menus should close when the loginar dies");
        owner.discard();
        stranger.discard();
        helper.succeed();
    }

    private static void urnExtract(GameTestHelper helper) {
        NonNullList<ItemStack> slots = NonNullList.withSize(5, ItemStack.EMPTY);
        slots.set(0, new ItemStack(Items.DIRT, 64));
        slots.set(1, new ItemStack(Items.COBBLESTONE, 40));
        slots.set(3, new ItemStack(Items.DIRT, 10));
        slots.set(4, new ItemStack(Items.DIRT, 20));
        helper.assertTrue(UrnHelper.extract(slots, new ItemStack(Items.DIRT), 15) == 15, "Should take exactly as many as asked for");
        helper.assertTrue(slots.get(3).isEmpty() && slots.get(4).getCount() == 15 && slots.get(0).getCount() == 64, "Should empty the smallest stacks first");
        helper.assertTrue(UrnHelper.extract(slots, new ItemStack(Items.DIRT), 200) == 79, "Should take everything if there is not enough");
        helper.assertTrue(slots.get(1).getCount() == 40, "Should not take other items");
        helper.assertTrue(UrnHelper.extract(slots, new ItemStack(Items.DIRT), 1) == 0, "Should take nothing if there is none");
        helper.succeed();
    }

    private static void carriedUrnPresenting(GameTestHelper helper) {
        ServerPlayer owner = makeOwnerNear(helper);
        ServerPlayer stranger = makeOwnerNear(helper);
        FriendlyLoginar loginar = spawnTamed(helper, owner);
        ItemStack namedCobble = new ItemStack(Items.COBBLESTONE);
        namedCobble.set(DataComponents.CUSTOM_NAME, Component.literal("Rocky"));
        ItemStack shears = new ItemStack(Items.SHEARS);
        loginar.getCarriedUrns().add(urnWith(UrnTypes.SMALL, new ItemStack(Items.COBBLESTONE, 5), shears.copy()));

        assertPresenting(helper, loginar, owner, new ItemStack(Items.COBBLESTONE), true, "Should present for a stored item");
        assertPresenting(helper, loginar, owner, new ItemStack(Items.DIRT), false, "Should stop right away when the item does not match");
        assertPresenting(helper, loginar, owner, namedCobble, false, "Should not present for an item with other components");
        assertPresenting(helper, loginar, owner, shears, false, "Should not present for ignored items");
        assertPresenting(helper, loginar, owner, ItemStack.EMPTY, false, "Should not present for an empty hand");
        owner.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.COBBLESTONE));
        assertPresenting(helper, loginar, owner, ItemStack.EMPTY, false, "Should not present for the offhand");
        owner.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        assertPresenting(helper, loginar, stranger, new ItemStack(Items.COBBLESTONE), false, "Should only present to the owner");
        stranger.discard();

        loginar.setOrderedToSit(true);
        loginar.setInSittingPose(true);
        assertPresenting(helper, loginar, owner, new ItemStack(Items.COBBLESTONE), true, "Should present while sitting");
        loginar.setOrderedToSit(false);
        loginar.setInSittingPose(false);
        helper.assertTrue(loginar.getAntennaState() == LoginarAntennaState.FRIENDLY_PRESENTING, "Antennae should show that it is presenting");

        // Looking away
        owner.setXRot(-90);
        for (int i = 0; i < 10; ++i) {
            loginar.tick();
            helper.assertTrue(loginar.isPresentingUrn(), "Should keep presenting for a moment after the owner looks away");
        }
        loginar.tick();
        helper.assertFalse(loginar.isPresentingUrn(), "Should stop presenting after the owner looks away");
        assertPresenting(helper, loginar, owner, new ItemStack(Items.COBBLESTONE), true, "Should present again");

        loginar.setBaby(true);
        assertPresenting(helper, loginar, owner, new ItemStack(Items.COBBLESTONE), false, "Babies should not present");
        loginar.setBaby(false);
        assertPresenting(helper, loginar, owner, new ItemStack(Items.COBBLESTONE), true, "Should present again after growing up");
        loginar.getCarriedUrns().removeAll();
        assertPresenting(helper, loginar, owner, new ItemStack(Items.COBBLESTONE), false, "Should stop when the urn is gone");
        owner.discard();
        helper.succeed();
    }

    private static void carriedUrnPresentingFood(GameTestHelper helper) {
        ServerPlayer owner = makeOwnerNear(helper);
        FriendlyLoginar loginar = spawnTamed(helper, owner);
        CarriedUrns urns = loginar.getCarriedUrns();
        urns.add(urnWith(UrnTypes.TINY, new ItemStack(Items.COAL, 5)));

        loginar.setHealth(10);
        assertPresenting(helper, loginar, owner, new ItemStack(Items.COAL, 8), false, "Hurt loginars should not present for food");
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(loginar.getHealth() > 10 && owner.getMainHandItem().getCount() == 7 && urns.count(new ItemStack(Items.COAL)) == 5, "Food should heal a hurt loginar");

        loginar.setHealth(loginar.getMaxHealth());
        assertPresenting(helper, loginar, owner, new ItemStack(Items.CHARCOAL, 8), false, "Should not present for food that is not stored");
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(loginar.isInLove() && owner.getMainHandItem().getCount() == 7, "Food that is not stored should be used for breeding");
        loginar.resetLove();

        assertPresenting(helper, loginar, owner, new ItemStack(Items.COAL, 8), true, "Healthy loginars should present for stored food");
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(!loginar.isInLove() && owner.getMainHandItem().isEmpty() && urns.count(new ItemStack(Items.COAL)) == 13, "Stored food should be deposited");
        owner.discard();
        helper.succeed();
    }

    private static void carriedUrnPresentingBestUrn(GameTestHelper helper) {
        CarriedUrns urns = new CarriedUrns();
        ItemStack dirt = new ItemStack(Items.DIRT);
        ItemStack[] full = new ItemStack[TINY_URN_SIZE];
        Arrays.setAll(full, i -> new ItemStack(Items.DIRT, 64));
        urns.add(urnWith(UrnTypes.TINY, new ItemStack(Items.COBBLESTONE)));
        helper.assertTrue(urns.findMatch(dirt) == -1, "Should not match an urn without the item");
        urns.add(urnWith(UrnTypes.TINY, full));
        helper.assertTrue(urns.findMatch(dirt) == 1, "Should match a full urn if there are no others");
        urns.add(urnWith(UrnTypes.TINY, new ItemStack(Items.DIRT, 64)));
        helper.assertTrue(urns.findMatch(dirt) == 2, "Should prefer an urn with an empty slot");
        urns.add(urnWith(UrnTypes.TINY, new ItemStack(Items.DIRT, 63)));
        helper.assertTrue(urns.findMatch(dirt) == 3, "Should prefer an urn with a partial stack");
        urns.deposit(dirt.copy());
        helper.assertTrue(urns.findMatch(dirt) == 2, "Should choose again when the contents change");
        helper.succeed();
    }

    private static void carriedUrnDeposit(GameTestHelper helper) {
        ServerPlayer owner = makeOwnerNear(helper);
        FriendlyLoginar loginar = spawnTamed(helper, owner);
        CarriedUrns urns = loginar.getCarriedUrns();
        ItemStack dirt = new ItemStack(Items.DIRT);
        // Two urns with room for 14 and 20, and an empty one
        for (int count : new int[]{50, 44}) {
            ItemStack[] items = new ItemStack[TINY_URN_SIZE];
            Arrays.setAll(items, i -> new ItemStack(Items.DIRT, i == 0 ? count : 64));
            urns.add(urnWith(UrnTypes.TINY, items));
        }
        urns.add(new ItemStack(LsBlocks.TINY_LOGINAR_URN.get()));
        final int total = urns.count(dirt) + 64;

        assertPresenting(helper, loginar, owner, new ItemStack(Items.DIRT, 64), true, "Should present");
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(owner.getMainHandItem().getCount() == 30, "Leftover items should stay in the hand");
        helper.assertTrue(urns.count(dirt) + 30 == total, "Items were lost or duplicated");
        helper.assertTrue(CarriedUrns.hasSameAppearance(urns.getItem(2), new ItemStack(LsBlocks.TINY_LOGINAR_URN.get())) && UrnHelper.getItemsMutableCopy(urns.getItem(2)).stream().allMatch(ItemStack::isEmpty),
                "Should not deposit to an urn that does not have the item");

        // Now they are full
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(owner.getMainHandItem().getCount() == 30 && urns.count(dirt) + 30 == total, "Nothing should happen if there is no room");
        helper.assertFalse(loginar.isOrderedToSit(), "Should not sit when an urn is full");

        // Items must not be written to an urn while a menu has it open
        urns.withdraw(dirt, 100);
        owner.containerMenu = new CarriedUrnMenu(1, owner.getInventory(), loginar, 0);
        loginar.tick();
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(owner.getMainHandItem().getCount() == 30, "Should not deposit while a menu is open");
        owner.containerMenu = owner.inventoryMenu;
        owner.discard();
        helper.succeed();
    }

    private static void carriedUrnDepositIgnoresSupplier(GameTestHelper helper) {
        ServerPlayer owner = makeOwnerNear(helper);
        FriendlyLoginar loginar = spawnTamed(helper, owner);
        loginar.getCarriedUrns().add(urnWith(UrnTypes.TINY, new ItemStack(Items.DIRT, 5)));
        ItemStack supplier = urnWith(UrnTypes.TINY, new ItemStack(Items.DIRT, 33));
        UrnHelper.tryAddUpgrade(supplier, new ItemStack(LsItems.SUPPLIER_UPGRADE.get()));
        owner.getInventory().setItem(20, supplier);

        assertPresenting(helper, loginar, owner, new ItemStack(Items.DIRT, 10), true, "Should present");
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(loginar.getCarriedUrns().count(new ItemStack(Items.DIRT)) == 15, "Dirt was not deposited");
        helper.assertTrue(owner.getMainHandItem().isEmpty() && UrnHelper.getItemsMutableCopy(supplier).getFirst().getCount() == 33, "A supplier urn should not refill the hand after a deposit");
        owner.discard();
        helper.succeed();
    }

    private static void carriedUrnWithdraw(GameTestHelper helper) {
        ServerPlayer owner = makeOwnerNear(helper);
        FriendlyLoginar loginar = spawnTamed(helper, owner);
        CarriedUrns urns = loginar.getCarriedUrns();
        ItemStack dirt = new ItemStack(Items.DIRT);
        urns.add(urnWith(UrnTypes.TINY, new ItemStack(Items.DIRT, 64), new ItemStack(Items.DIRT, 30)));
        urns.add(urnWith(UrnTypes.TINY, new ItemStack(Items.DIRT, 64), new ItemStack(Items.DIRT, 64)));

        assertPresenting(helper, loginar, owner, new ItemStack(Items.DIRT, 10), true, "Should present");
        owner.setShiftKeyDown(true);
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(owner.getMainHandItem().getCount() == 64 && urns.count(dirt) == 168, "Should top up the held stack");
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(owner.getMainHandItem().getCount() == 64 && owner.getInventory().countItem(Items.DIRT) == 128 && urns.count(dirt) == 104, "Should put another stack in the inventory");

        // Room for only 7 more
        for (int i = 0; i < Inventory.INVENTORY_SIZE; ++i) {
            if (owner.getInventory().getItem(i).isEmpty()) {
                owner.getInventory().setItem(i, new ItemStack(Items.COBBLESTONE, 64));
            }
        }
        owner.getInventory().setItem(20, new ItemStack(Items.DIRT, 57));
        final int total = owner.getInventory().countItem(Items.DIRT) + urns.count(dirt);
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(urns.count(dirt) == 97, "Should only take as much as will fit");
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(urns.count(dirt) == 97 && owner.getInventory().countItem(Items.DIRT) + 97 == total, "A full inventory should not lose items");
        helper.assertItemEntityNotPresent(Items.DIRT);
        owner.discard();
        helper.succeed();
    }

    private static void carriedUrnGracePeriod(GameTestHelper helper) {
        ServerPlayer owner = makeOwnerNear(helper);
        FriendlyLoginar loginar = spawnTamed(helper, owner);
        loginar.getCarriedUrns().add(urnWith(UrnTypes.TINY, new ItemStack(Items.DIRT, 5)));
        assertPresenting(helper, loginar, owner, new ItemStack(Items.DIRT, 10), true, "Should present");
        owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(owner.getMainHandItem().isEmpty(), "Dirt was not deposited");
        // Hold the button down for much longer than the grace period
        for (int i = 1; i <= 40; i += 4) {
            helper.runAtTickTime(i, () -> {
                owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
                helper.assertFalse(loginar.isOrderedToSit(), "Should not sit while the button is held down");
            });
        }
        helper.runAtTickTime(50, () -> {
            owner.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO);
            helper.assertTrue(loginar.isOrderedToSit(), "Should sit when clicked again later");
            owner.discard();
            helper.succeed();
        });
    }

    /** Uses a loginar with its normal AI, which would otherwise keep walking. */
    private static void carriedUrnHoldsStill(GameTestHelper helper) {
        for (int x = 0; x < 4; ++x) {
            for (int z = 0; z < 3; ++z) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        ServerPlayer owner = makeOwnerNear(helper);
        FriendlyLoginar loginar = helper.spawn(LsEntityTypes.FRIENDLY_LOGINAR.get(), new Vec3(0.5, 1, 0.5));
        loginar.tame(owner);
        loginar.setHealth(loginar.getMaxHealth());
        loginar.getCarriedUrns().add(urnWith(UrnTypes.TINY, new ItemStack(Items.DIRT, 5)));
        Runnable walk = () -> {
            Vec3 target = helper.absoluteVec(new Vec3(3.5, 1, 1.5));
            // Slow enough that it can't arrive before the next check
            helper.assertTrue(loginar.getNavigation().moveTo(target.x, target.y, target.z, 0.1), "No path to walk");
        };
        Consumer<String> assertStopped = message -> {
            helper.assertTrue(loginar.isAttendingToOwner() && loginar.getNavigation().isDone(), message);
        };
        // Wait for it to land, since it can't walk in the air
        helper.startSequence().thenIdle(20)
                .thenExecute(walk).thenIdle(4)
                .thenExecute(() -> {
                    helper.assertFalse(loginar.getNavigation().isDone() || loginar.isAttendingToOwner(), "Loginar should be walking at first");
                    assertPresenting(helper, loginar, owner, new ItemStack(Items.DIRT), true, "Should present");
                }).thenIdle(4)
                .thenExecute(() -> {
                    assertStopped.accept("Should stop walking to present an urn");
                    owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                }).thenIdle(4)
                .thenExecute(() -> {
                    helper.assertFalse(loginar.isAttendingToOwner(), "Should be free to walk again");
                    owner.containerMenu = new CarriedUrnsMenu(1, owner.getInventory(), loginar);
                    walk.run();
                }).thenIdle(4)
                .thenExecute(() -> {
                    assertStopped.accept("Should hold still while the urns screen is open");
                    owner.containerMenu = new CarriedUrnMenu(1, owner.getInventory(), loginar, 0);
                    walk.run();
                }).thenIdle(4)
                .thenExecute(() -> {
                    assertStopped.accept("Should hold still while an urn is open");
                    owner.containerMenu = owner.inventoryMenu;
                    owner.discard();
                }).thenSucceed();
    }

    private static FriendlyLoginar spawnTamed(GameTestHelper helper, ServerPlayer owner) {
        FriendlyLoginar loginar = spawnLoginar(helper, new Vec3(0.5, 1, 0.5));
        loginar.tame(owner);
        loginar.setHealth(loginar.getMaxHealth());
        return loginar;
    }

    /**
     * Has the player hold the item and look at the loginar, then checks whether it holds up an urn.
     */
    private static void assertPresenting(GameTestHelper helper, FriendlyLoginar loginar, ServerPlayer player, ItemStack stack, boolean expected, String message) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, loginar.getBoundingBox().getCenter());
        loginar.tick();
        helper.assertTrue(loginar.isPresentingUrn() == expected, message);
    }

    private static ItemStack urnWith(UrnTypes type, ItemStack... stacks) {
        ItemStack urn = new ItemStack(type.block().get());
        NonNullList<ItemStack> items = NonNullList.withSize(type.totalInventorySize(), ItemStack.EMPTY);
        for (int i = 0; i < stacks.length; ++i) {
            items.set(i, stacks[i]);
        }
        urn.set(LsDataComponents.CONTAINED_ITEMS, ItemContainerContents.fromItems(items));
        return urn;
    }

    private static ServerPlayer makeOwnerNear(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(1.5, 1, 0.5)));
        return player;
    }

    /** An urn with items, colors, and an upgrade. */
    private static ItemStack filledUrn(UrnTypes type, int count) {
        ItemStack urn = type.block().get().makeStack(new Color(0x123456), new Color(0x654321));
        NonNullList<ItemStack> items = NonNullList.withSize(type.totalInventorySize(), ItemStack.EMPTY);
        items.set(items.size() - 1, new ItemStack(Items.COBBLESTONE, count));
        urn.set(LsDataComponents.CONTAINED_ITEMS, ItemContainerContents.fromItems(items));
        UrnHelper.tryAddUpgrade(urn, new ItemStack(LsItems.BACKPACK_UPGRADE.get()));
        return urn;
    }

    private static LoginarUrnBlockEntity placeTinyUrn(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, LsBlocks.TINY_LOGINAR_URN.get());
        return helper.getBlockEntity(pos, LoginarUrnBlockEntity.class);
    }

    private static void assertSlot(GameTestHelper helper, LoginarUrnBlockEntity urn, int slot, ItemStack expected) {
        ItemStack actual = urn.getItem(slot);
        helper.assertTrue(ItemStack.matches(actual, expected), "Slot " + slot + " has " + actual + ", expected " + expected);
    }

    private static void useOn(ServerPlayer player, FriendlyLoginar loginar, ItemStack stack) {
        ItemStack usedStack = stack.copy();
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        if (player.interactOn(loginar, InteractionHand.MAIN_HAND, Vec3.ZERO) instanceof InteractionResult.Success) {
            CriteriaTriggers.PLAYER_INTERACTED_WITH_ENTITY.trigger(player, usedStack, loginar);
        }
    }

    static void assertOnSurface(GameTestHelper helper, FriendlyLoginar loginar) {
        double height = helper.relativeVec(loginar.position()).y;
        helper.assertTrue(loginar.onGround() && !loginar.isInWater() && height > 2.9 && height < 3.0, "Loginar is not standing on the water, height is " + height);
    }

    /** Builds a walled, two block deep pool, with the surface at Y = 2. */
    static void buildPool(GameTestHelper helper) {
        buildPool(helper, Blocks.WATER);
    }

    private static void buildPool(GameTestHelper helper, Block fluid) {
        for (int x = 0; x <= POOL_LENGTH + 1; x++) {
            for (int z = 0; z <= 3; z++) {
                boolean inside = x > 0 && x <= POOL_LENGTH && z > 0 && z < 3;
                Block block = inside ? fluid : Blocks.STONE;
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
                helper.setBlock(new BlockPos(x, 1, z), block);
                helper.setBlock(new BlockPos(x, 2, z), block);
            }
        }
    }

    static FriendlyLoginar spawnLoginar(GameTestHelper helper, Vec3 pos) {
        return helper.spawnWithNoFreeWill(LsEntityTypes.FRIENDLY_LOGINAR.get(), pos);
    }

    private static ItemStack bodyArmor(LoginarArmorMaterial material) {
        return new ItemStack(LsItems.LOGINAR_BODY_ARMOR.get(material).get());
    }

    private static ItemStack boots(LoginarArmorMaterial material) {
        return new ItemStack(LsItems.LOGINAR_BOOTS.get(material).get());
    }

    private static ItemStack waterWalkingBoots(GameTestHelper helper) {
        ItemStack stack = boots(LoginarArmorMaterial.IRON);
        stack.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(LsEnchantments.WATER_WALKING), 1);
        return stack;
    }
}
