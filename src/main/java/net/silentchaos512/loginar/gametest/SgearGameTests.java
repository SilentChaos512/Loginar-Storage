package net.silentchaos512.loginar.gametest;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.silentchaos512.gear.core.BuiltinMaterials;
import net.silentchaos512.gear.item.CraftingItems;
import net.silentchaos512.gear.item.GearItemSet;
import net.silentchaos512.gear.setup.SgItems;
import net.silentchaos512.gear.setup.SgRecipes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.compat.ModularLoginarArmorItem;
import net.silentchaos512.loginar.compat.SgearLoginarArmor;
import net.silentchaos512.loginar.entity.FriendlyLoginar;
import net.silentchaos512.loginar.setup.LsEnchantments;
import net.silentchaos512.loginar.setup.LsTags;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static net.silentchaos512.loginar.gametest.LsGameTests.BASE;
import static net.silentchaos512.loginar.gametest.LsGameTests.STRUCTURE;

/**
 * Game tests for modular loginar armor. Only used when Silent Gear is loaded, see -Pwith_silentgear in build.gradle.
 */
@PrefixGameTestTemplate(false)
public final class SgearGameTests {
    private static final List<GearItemSet<ModularLoginarArmorItem>> ITEM_SETS = List.of(SgearLoginarArmor.BODY_ARMOR, SgearLoginarArmor.BOOTS);

    private SgearGameTests() {}

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearCrafting(GameTestHelper helper) {
        ItemStack paper = new ItemStack(CraftingItems.BLUEPRINT_PAPER);
        ItemStack none = ItemStack.EMPTY;
        ItemStack bodyBlueprint = craft(helper, SgearLoginarArmor.BODY_ARMOR.blueprint(), paper, paper, paper, paper, paper, paper, paper, none, paper);
        ItemStack bootsBlueprint = craft(helper, SgearLoginarArmor.BOOTS.blueprint(), none, none, none, paper, none, paper, paper, paper, paper);

        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        ItemStack diamond = new ItemStack(Items.DIAMOND);
        ItemStack bodyPlates = craft(helper, SgearLoginarArmor.BODY_ARMOR.mainPart(), bodyBlueprint, iron, iron, iron, iron, iron, iron);
        ItemStack bootPlates = craft(helper, SgearLoginarArmor.BOOTS.mainPart(), bootsBlueprint, diamond, diamond, diamond, diamond);

        ItemStack body = craft(helper, SgearLoginarArmor.BODY_ARMOR.gearItem(), bodyPlates);
        ItemStack boots = craft(helper, SgearLoginarArmor.BOOTS.gearItem(), bootPlates);
        helper.assertTrue(body.is(LsTags.Items.LOGINAR_ARMOR_BODY) && boots.is(LsTags.Items.LOGINAR_ARMOR_FEET), "Item tags are missing");
        helper.assertTrue(body.getMaxDamage() == 16 * 15 && boots.getMaxDamage() == 13 * 33, "Wrong durability: " + body.getMaxDamage() + ", " + boots.getMaxDamage());
        helper.assertTrue(body.isEnchantable() && boots.isEnchantable(), "Armor should be enchantable");
        helper.succeed();
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearEquipping(GameTestHelper helper) {
        ServerPlayer owner = LsGameTests.makeOwner(helper);
        FriendlyLoginar loginar = LsGameTests.spawnLoginar(helper, new Vec3(0.5, BASE + 1, 0.5));
        loginar.tame(owner);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(2.5, BASE + 1, 0.5));
        ItemStack body = gear(SgearLoginarArmor.BODY_ARMOR, BuiltinMaterials.IRON);
        ItemStack boots = gear(SgearLoginarArmor.BOOTS, BuiltinMaterials.DIAMOND);
        for (ItemStack stack : List.of(body, boots)) {
            for (var entity : List.of(owner, zombie)) {
                helper.assertTrue(entity.getEquipmentSlotForItem(stack) == EquipmentSlot.MAINHAND, entity.getName().getString() + " should not be able to wear " + stack);
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    helper.assertTrue(!slot.isArmor() || !stack.canEquip(slot, entity), entity.getName().getString() + " should not be able to wear " + stack + " in " + slot);
                }
            }
            owner.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
            loginar.mobInteract(owner, InteractionHand.MAIN_HAND);
            helper.assertTrue(owner.getMainHandItem().isEmpty(), stack + " was not equipped");
        }
        helper.assertTrue(loginar.getBodyArmorItem().is(body.getItem()), "Body armor is in the wrong slot");
        helper.assertTrue(loginar.getItemBySlot(EquipmentSlot.FEET).is(boots.getItem()), "Boots are in the wrong slot");

        // Attribute modifiers are applied on the next tick
        helper.runAtTickTime(5, () -> {
            // Iron chestplate (6) + 25%, and diamond boots (3)
            helper.assertTrue(loginar.getArmorValue() == 10, "Wrong armor value: " + loginar.getArmorValue());
            loginar.hurt(helper.getLevel().damageSources().mobAttack(loginar), 10f);
            helper.assertTrue(loginar.getBodyArmorItem().isDamaged(), "Body armor did not lose durability");
            helper.assertTrue(loginar.getItemBySlot(EquipmentSlot.FEET).isDamaged(), "Boots did not lose durability");
            owner.discard();
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearDyeing(GameTestHelper helper) {
        ItemStack undyed = gear(SgearLoginarArmor.BODY_ARMOR, BuiltinMaterials.GOLD);
        helper.assertTrue(!undyed.has(DataComponents.DYED_COLOR), "The material should not dye the cloth");

        ItemStack armor = craft(helper, SgearLoginarArmor.BODY_ARMOR.gearItem(), undyed, new ItemStack(DyeItem.byColor(DyeColor.LIME)));
        var color = armor.get(DataComponents.DYED_COLOR);
        helper.assertTrue(color != null, "Armor was not dyed");
        helper.assertTrue(GearData.getConstruction(armor).parts().equals(GearData.getConstruction(undyed).parts()), "Dyeing should not change the parts");
        GearData.recalculateGearData(armor, null);
        helper.assertTrue(color.equals(armor.get(DataComponents.DYED_COLOR)), "The dye color should be kept when the gear is recalculated");
        helper.succeed();
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearBrokenBodyArmor(GameTestHelper helper) {
        FriendlyLoginar loginar = LsGameTests.spawnLoginar(helper, new Vec3(0.5, BASE + 1, 0.5));
        loginar.setItemSlot(EquipmentSlot.BODY, gear(SgearLoginarArmor.BODY_ARMOR, BuiltinMaterials.IRON));
        // Wait for sky light to be updated
        helper.runAtTickTime(40, () -> {
            LsGameTests.whileRaining(helper, loginar, () -> {
                helper.assertTrue(!loginar.isInWaterRainOrBubble(), "Body armor should protect from rain");
                ItemStack armor = loginar.getBodyArmorItem();
                armor.hurtAndBreak(armor.getMaxDamage(), loginar, EquipmentSlot.BODY);
                helper.assertTrue(!loginar.getBodyArmorItem().isEmpty() && GearHelper.isBroken(loginar.getBodyArmorItem()), "Armor should be broken, but not gone");
                helper.assertTrue(loginar.isInWaterRainOrBubble(), "Broken armor should not protect from rain");
            });
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearWaterWalking(GameTestHelper helper) {
        LsGameTests.buildPool(helper);
        var waterWalking = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(LsEnchantments.WATER_WALKING);
        ItemStack boots = gear(SgearLoginarArmor.BOOTS, BuiltinMaterials.IRON);
        helper.assertTrue(boots.supportsEnchantment(waterWalking), "Boots should support Water Walking");
        boots.enchant(waterWalking, 1);
        FriendlyLoginar loginar = LsGameTests.spawnLoginar(helper, new Vec3(3.5, BASE + 4, 1.5));
        loginar.setItemSlot(EquipmentSlot.FEET, boots);
        helper.runAtTickTime(60, () -> {
            LsGameTests.assertOnSurface(helper, loginar);
            ItemStack equipped = loginar.getItemBySlot(EquipmentSlot.FEET);
            equipped.hurtAndBreak(equipped.getMaxDamage(), loginar, EquipmentSlot.FEET);
        });
        helper.runAtTickTime(100, () -> {
            helper.assertTrue(loginar.isInWater(), "Loginar should sink when its boots are broken");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearTemplates(GameTestHelper helper) {
        ItemStack board = new ItemStack(CraftingItems.TEMPLATE_BOARD);
        ItemStack none = ItemStack.EMPTY;
        ItemStack bodyTemplate = craft(helper, SgearLoginarArmor.BODY_ARMOR.template(), board, board, board, board, board, board, board, none, board);
        ItemStack bootsTemplate = craft(helper, SgearLoginarArmor.BOOTS.template(), none, none, none, board, none, board, board, board, board);

        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        craft(helper, SgearLoginarArmor.BODY_ARMOR.mainPart(), bodyTemplate, iron, iron, iron, iron, iron, iron);
        craft(helper, SgearLoginarArmor.BOOTS.mainPart(), bootsTemplate, iron, iron, iron, iron);
        helper.succeed();
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearLining(GameTestHelper helper) {
        ItemStack lining = craft(helper, SgItems.LINING.get(), new ItemStack(SgItems.LINING_TEMPLATE.get()), new ItemStack(Items.LEATHER));
        for (var itemSet : ITEM_SETS) {
            ItemStack plates = GearData.getPartOfType(gear(itemSet, BuiltinMaterials.IRON), PartTypes.MAIN.get()).getItem();
            ItemStack armor = craft(helper, itemSet.gearItem(), plates, lining);
            helper.assertTrue(GearData.hasPartOfType(armor, PartTypes.MAIN.get()) && GearData.hasPartOfType(armor, PartTypes.LINING.get()), armor + " should have plates and a lining");
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearCoating(GameTestHelper helper) {
        for (var itemSet : ITEM_SETS) {
            ItemStack armor = gear(itemSet, BuiltinMaterials.DIAMOND);
            armor.setDamageValue(10);
            ItemStack result = smith(helper, new ItemStack(SgItems.COATING_SMITHING_TEMPLATE.get()), armor, new ItemStack(Items.GOLD_INGOT));
            helper.assertTrue(GearData.hasPartOfType(result, PartTypes.COATING.get()), result + " should have a coating");
            helper.assertTrue(!GearData.hasPartOfType(armor, PartTypes.COATING.get()), "Smithing should not change the input");
            helper.assertTrue(!result.isDamaged(), "Coating should repair the armor");
        }

        ItemStack dyed = gear(SgearLoginarArmor.BODY_ARMOR, BuiltinMaterials.DIAMOND);
        dyed = craft(helper, dyed.getItem(), dyed, new ItemStack(DyeItem.byColor(DyeColor.LIME)));
        ItemStack coated = smith(helper, new ItemStack(SgItems.COATING_SMITHING_TEMPLATE.get()), dyed, new ItemStack(Items.GOLD_INGOT));
        var color = dyed.get(DataComponents.DYED_COLOR);
        helper.assertTrue(color != null && color.equals(coated.get(DataComponents.DYED_COLOR)), "Coating should not change the cloth color");
        helper.succeed();
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearUpgrade(GameTestHelper helper) {
        for (var itemSet : ITEM_SETS) {
            ItemStack armor = gear(itemSet, BuiltinMaterials.IRON);
            ItemStack result = smith(helper, new ItemStack(Items.STICK), armor, new ItemStack(CraftingItems.RED_CARD_UPGRADE));
            helper.assertTrue(GearData.hasPartOfType(result, PartTypes.MISC_UPGRADE.get()), result + " should have an upgrade");
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearSalvaging(GameTestHelper helper) {
        ItemStack bodyBlueprint = new ItemStack(SgearLoginarArmor.BODY_ARMOR.blueprint());
        ItemStack bootsBlueprint = new ItemStack(SgearLoginarArmor.BOOTS.blueprint());
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        ItemStack bodyPlates = craft(helper, SgearLoginarArmor.BODY_ARMOR.mainPart(), bodyBlueprint, iron, iron, iron, iron, iron, iron);
        ItemStack bootPlates = craft(helper, SgearLoginarArmor.BOOTS.mainPart(), bootsBlueprint, iron, iron, iron, iron);
        assertSalvaged(helper, craft(helper, SgearLoginarArmor.BODY_ARMOR.gearItem(), bodyPlates), SgearLoginarArmor.BODY_ARMOR.mainPart(), 1);
        assertSalvaged(helper, craft(helper, SgearLoginarArmor.BOOTS.gearItem(), bootPlates), SgearLoginarArmor.BOOTS.mainPart(), 1);
        // Plates are salvaged separately
        assertSalvaged(helper, bodyPlates, Items.IRON_INGOT, 6);
        assertSalvaged(helper, bootPlates, Items.IRON_INGOT, 4);
        helper.succeed();
    }

    private static void assertSalvaged(GameTestHelper helper, ItemStack stack, Item expected, int expectedCount) {
        var recipe = helper.getLevel().getRecipeManager().getRecipeFor(SgRecipes.SALVAGING_TYPE.get(), new SingleRecipeInput(stack), helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "No salvaging recipe for " + stack);
        int count = 0;
        for (var result : recipe.get().value().getPossibleResults(new SimpleContainer(stack))) {
            helper.assertTrue(result.is(expected), stack + " salvaged into " + result);
            count += result.getCount();
        }
        helper.assertTrue(count == expectedCount, stack + " salvaged into " + count + " " + expected + " instead of " + expectedCount);
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearRepairing(GameTestHelper helper) {
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        Item kitItem = SgItems.STURDY_REPAIR_KIT.get();
        ItemStack kit = craft(helper, kitItem, new ItemStack(kitItem), iron, iron, iron, iron, iron, iron);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        for (var itemSet : ITEM_SETS) {
            ItemStack broken = gear(itemSet, BuiltinMaterials.IRON);
            broken.setDamageValue(broken.getMaxDamage() - 1);
            GearData.recalculateGearData(broken, null);
            helper.assertTrue(GearHelper.isBroken(broken), broken + " should be broken");

            assertRepaired(helper, broken, craft(helper, broken.getItem(), broken, kit), "a filled repair kit");
            assertRepaired(helper, broken, craft(helper, broken.getItem(), broken, new ItemStack(kitItem), iron, iron), "an empty repair kit and ingots");

            AnvilMenu anvil = new AnvilMenu(0, player.getInventory());
            anvil.getSlot(AnvilMenu.INPUT_SLOT).set(broken.copy());
            anvil.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(new ItemStack(Items.IRON_INGOT, 4));
            anvil.createResult();
            assertRepaired(helper, broken, anvil.getSlot(AnvilMenu.RESULT_SLOT).getItem(), "an anvil");
        }
        helper.succeed();
    }

    private static void assertRepaired(GameTestHelper helper, ItemStack broken, ItemStack repaired, String method) {
        helper.assertTrue(repaired.is(broken.getItem()), broken + " could not be repaired with " + method);
        helper.assertTrue(!GearHelper.isBroken(repaired) && repaired.getDamageValue() < broken.getDamageValue(), broken + " is still broken after using " + method);
    }

    @GameTest(templateNamespace = LoginarMod.MOD_ID, template = STRUCTURE, timeoutTicks = 200, skyAccess = true)
    public static void silentgearRepairedBodyArmor(GameTestHelper helper) {
        FriendlyLoginar loginar = LsGameTests.spawnLoginar(helper, new Vec3(0.5, BASE + 1, 0.5));
        ItemStack armor = gear(SgearLoginarArmor.BODY_ARMOR, BuiltinMaterials.IRON);
        armor.setDamageValue(armor.getMaxDamage() - 1);
        GearData.recalculateGearData(armor, null);
        loginar.setItemSlot(EquipmentSlot.BODY, armor);
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        ItemStack kit = new ItemStack(SgItems.STURDY_REPAIR_KIT.get());

        helper.runAtTickTime(5, () -> {
            helper.assertTrue(loginar.getArmorValue() == 0, "Broken armor should have no armor value, but has " + loginar.getArmorValue());
            loginar.setItemSlot(EquipmentSlot.BODY, craft(helper, armor.getItem(), armor, kit, iron, iron));
        });
        // Wait for sky light to be updated
        helper.runAtTickTime(40, () -> {
            // Iron chestplate (6) + 25%
            helper.assertTrue(loginar.getArmorValue() == 7, "Wrong armor value after repairing: " + loginar.getArmorValue());
            LsGameTests.whileRaining(helper, loginar, () -> helper.assertTrue(!loginar.isInWaterRainOrBubble(), "Repaired armor should protect from rain"));
            helper.succeed();
        });
    }

    private static ItemStack gear(GearItemSet<ModularLoginarArmorItem> itemSet, BuiltinMaterials material) {
        return itemSet.constructBasicItem(material);
    }

    /** Crafts the items in a 3x3 grid, and checks that the result is the expected item. */
    private static ItemStack craft(GameTestHelper helper, Item expected, ItemStack... items) {
        List<ItemStack> grid = new ArrayList<>(Arrays.asList(items));
        while (grid.size() < 9) {
            grid.add(ItemStack.EMPTY);
        }
        CraftingInput input = CraftingInput.of(3, 3, grid);
        var recipe = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "No recipe for " + expected);
        ItemStack result = recipe.get().value().assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(expected), "Crafted " + result + " instead of " + expected);
        return result;
    }

    /** Uses the items in a smithing table, and checks that the result is the same kind of item as the base. */
    private static ItemStack smith(GameTestHelper helper, ItemStack template, ItemStack base, ItemStack addition) {
        SmithingRecipeInput input = new SmithingRecipeInput(template, base, addition);
        var recipe = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "No smithing recipe for " + base + " and " + addition);
        ItemStack result = recipe.get().value().assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(base.getItem()), "Smithed " + result + " instead of " + base);
        return result;
    }
}
