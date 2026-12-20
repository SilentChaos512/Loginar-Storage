package net.silentchaos512.loginar.gametest;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.silentchaos512.gear.core.BuiltinMaterials;
import net.silentchaos512.gear.item.CraftingItems;
import net.silentchaos512.gear.item.GearItemSet;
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
}
