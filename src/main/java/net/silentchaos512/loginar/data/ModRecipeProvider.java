package net.silentchaos512.loginar.data;

import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.silentchaos512.lib.data.recipe.ExtendedShapedRecipeBuilder;
import net.silentchaos512.lib.data.recipe.LibRecipeProvider;
import net.silentchaos512.lib.util.Color;
import net.silentchaos512.lib.util.NameUtils;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.block.urn.UrnHelper;
import net.silentchaos512.loginar.crafting.recipe.UrnBaseRecipe;
import net.silentchaos512.loginar.crafting.recipe.UrnModificationRecipe;
import net.silentchaos512.loginar.crafting.recipe.UrnUpgradeRecipe;
import net.silentchaos512.loginar.item.LoginarArmorItem;
import net.silentchaos512.loginar.item.LoginarArmorMaterial;
import net.silentchaos512.loginar.setup.LsBlocks;
import net.silentchaos512.loginar.setup.LsItems;
import net.silentchaos512.loginar.setup.LsTags;

import java.util.Map;
import java.util.Objects;

public class ModRecipeProvider extends LibRecipeProvider {
    public ModRecipeProvider(GatherDataEvent event) {
        super(event.getGenerator().getPackOutput(), event.getLookupProvider(), LoginarMod.MOD_ID);
    }

    @Override
    protected void buildRecipes(RecipeOutput consumer) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(LsItems.LOGINAR_TENTACLE), RecipeCategory.FOOD, LsItems.LOGINAR_CALAMARI, 0.35f, 200)
                .unlockedBy("has_item", has(LsItems.LOGINAR_TENTACLE))
                .save(consumer, LoginarMod.getId("loginar_calamari_smelting"));
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(LsItems.LOGINAR_TENTACLE), RecipeCategory.FOOD, LsItems.LOGINAR_CALAMARI, 0.35f, 100)
                .unlockedBy("has_item", has(LsItems.LOGINAR_TENTACLE))
                .save(consumer, LoginarMod.getId("loginar_calamari_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(LsItems.LOGINAR_TENTACLE), RecipeCategory.FOOD, LsItems.LOGINAR_CALAMARI, 0.35f, 600)
                .unlockedBy("has_item", has(LsItems.LOGINAR_TENTACLE))
                .save(consumer, LoginarMod.getId("loginar_calamari_campfire_cooking"));

        // Crafting items

        // Tiny Crystal
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LsItems.TINY_CRYSTAL)
                .requires(LsBlocks.FIRE_FLOWER)
                .unlockedBy("has_item", has(LsBlocks.FIRE_FLOWER))
                .save(consumer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LsItems.TINY_CRYSTAL, 2)
                .requires(LsItems.SMALL_CRYSTAL)
                .unlockedBy("has_item", has(LsItems.SMALL_CRYSTAL))
                .save(consumer, modId("tiny_crystal_from_small"));
        // Small Crystal
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LsItems.SMALL_CRYSTAL)
                .pattern("#a#")
                .pattern("#*#")
                .pattern("#b#")
                .define('*', LsItems.TINY_CRYSTAL)
                .define('#', Tags.Items.INGOTS_COPPER)
                .define('a', Tags.Items.GEMS_AMETHYST)
                .define('b', Items.GLOW_BERRIES)
                .unlockedBy("has_item", has(LsItems.TINY_CRYSTAL))
                .save(consumer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LsItems.SMALL_CRYSTAL, 2)
                .requires(LsItems.SMALL_CRYSTAL)
                .requires(Tags.Items.INGOTS_COPPER)
                .requires(Tags.Items.INGOTS_COPPER)
                .requires(Tags.Items.INGOTS_COPPER)
                .requires(Tags.Items.INGOTS_COPPER)
                .unlockedBy("has_item", has(LsItems.SMALL_CRYSTAL))
                .save(consumer, modId("small_crystal_clone"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LsItems.SMALL_CRYSTAL)
                .requires(LsItems.LOGINAR_ANTENNA)
                .unlockedBy("has_item", has(LsItems.LOGINAR_ANTENNA))
                .save(consumer, modId("easy_small_crystal"));
        // Medium Crystal
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LsItems.MEDIUM_CRYSTAL)
                .pattern("/g/")
                .pattern("q*q")
                .pattern("###")
                .define('*', LsItems.SMALL_CRYSTAL)
                .define('/', Tags.Items.RODS_BLAZE)
                .define('g', Tags.Items.INGOTS_GOLD)
                .define('q', Tags.Items.GEMS_QUARTZ)
                .define('#', Blocks.BLACKSTONE)
                .unlockedBy("has_item", has(LsItems.SMALL_CRYSTAL))
                .save(consumer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LsItems.MEDIUM_CRYSTAL, 2)
                .requires(LsItems.MEDIUM_CRYSTAL)
                .requires(Tags.Items.GEMS_QUARTZ)
                .requires(Tags.Items.GEMS_QUARTZ)
                .requires(Tags.Items.GEMS_QUARTZ)
                .requires(Tags.Items.GEMS_QUARTZ)
                .unlockedBy("has_item", has(LsItems.MEDIUM_CRYSTAL))
                .save(consumer, modId("medium_crystal_clone"));
        // Large Crystal
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LsItems.LARGE_CRYSTAL)
                .pattern("cnw")
                .pattern("o*o")
                .pattern("###")
                .define('*', LsItems.MEDIUM_CRYSTAL)
                .define('o', Items.ENDER_EYE)
                .define('n', Tags.Items.INGOTS_NETHERITE)
                .define('c', Items.CRIMSON_FUNGUS)
                .define('w', Items.WARPED_FUNGUS)
                .define('#', Blocks.CRYING_OBSIDIAN)
                .unlockedBy("has_item", has(LsItems.MEDIUM_CRYSTAL))
                .save(consumer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LsItems.LARGE_CRYSTAL, 2)
                .requires(LsItems.LARGE_CRYSTAL)
                .requires(Items.ENDER_EYE, 3)
                .unlockedBy("has_item", has(LsItems.LARGE_CRYSTAL))
                .save(consumer, modId("large_crystal_clone"));
        // Huge Crystal
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LsItems.HUGE_CRYSTAL)
                .pattern("csc")
                .pattern("e*e")
                .pattern("###")
                .define('*', LsItems.LARGE_CRYSTAL)
                .define('c', Items.CHORUS_FLOWER)
                .define('s', Items.SHULKER_SHELL)
                .define('e', Tags.Items.GEMS_EMERALD)
                .define('#', Blocks.PURPUR_BLOCK)
                .unlockedBy("has_item", has(LsItems.LARGE_CRYSTAL))
                .save(consumer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LsItems.HUGE_CRYSTAL, 2)
                .requires(LsItems.HUGE_CRYSTAL)
                .requires(Items.CHORUS_FLOWER, 2)
                .unlockedBy("has_item", has(LsItems.HUGE_CRYSTAL))
                .save(consumer, modId("huge_crystal_clone"));
        // Super Crystal
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LsItems.SUPER_CRYSTAL)
                .pattern("wsw")
                .pattern("p*p")
                .pattern("###")
                .define('*', LsItems.HUGE_CRYSTAL)
                .define('w', Items.WITHER_ROSE)
                .define('s', Items.SCULK)
                .define('p', Tags.Items.GEMS_PRISMARINE)
                .define('#', Blocks.PRISMARINE)
                .unlockedBy("has_item", has(LsItems.HUGE_CRYSTAL))
                .save(consumer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LsItems.SUPER_CRYSTAL, 2)
                .requires(LsItems.SUPER_CRYSTAL)
                .requires(Items.WITHER_ROSE)
                .unlockedBy("has_item", has(LsItems.SUPER_CRYSTAL))
                .save(consumer, modId("super_crystal_clone"));

        // Loginar Urn recipes

        registerCustomRecipe(consumer, UrnModificationRecipe::new, LoginarMod.getId("urn_modification"));

        baseUrn(consumer, Blocks.TERRACOTTA, UrnHelper.DEFAULT_CLAY_COLOR.getColor());
        baseUrn(consumer, Blocks.WHITE_TERRACOTTA, 0xD1B1A1);
        baseUrn(consumer, Blocks.ORANGE_TERRACOTTA, 0xA05325);
        baseUrn(consumer, Blocks.MAGENTA_TERRACOTTA, 0x95576C);
        baseUrn(consumer, Blocks.LIGHT_BLUE_TERRACOTTA, 0x706C8A);
        baseUrn(consumer, Blocks.YELLOW_TERRACOTTA, 0xB98423);
        baseUrn(consumer, Blocks.LIME_TERRACOTTA, 0x677534);
        baseUrn(consumer, Blocks.PINK_TERRACOTTA, 0xA04D4E);
        baseUrn(consumer, Blocks.GRAY_TERRACOTTA, 0x392A24);
        baseUrn(consumer, Blocks.LIGHT_GRAY_TERRACOTTA, 0x876A61);
        baseUrn(consumer, Blocks.CYAN_TERRACOTTA, 0x565A5B);
        baseUrn(consumer, Blocks.PURPLE_TERRACOTTA, 0x764556);
        baseUrn(consumer, Blocks.BLUE_TERRACOTTA, 0x4A3B5B);
        baseUrn(consumer, Blocks.BROWN_TERRACOTTA, 0x4D3224);
        baseUrn(consumer, Blocks.GREEN_TERRACOTTA, 0x4B522A);
        baseUrn(consumer, Blocks.RED_TERRACOTTA, 0x8E3C2E);
        baseUrn(consumer, Blocks.BLACK_TERRACOTTA, 0x251610);

        upgradedUrn(LsBlocks.SMALL_LOGINAR_URN)
                .pattern("/")
                .pattern("*")
                .define('*', LsBlocks.TINY_LOGINAR_URN)
                .define('/', LsItems.SMALL_CRYSTAL)
                .unlockedBy("has_item", has(LsBlocks.TINY_LOGINAR_URN))
                .save(consumer);

        upgradedUrn(LsBlocks.MEDIUM_LOGINAR_URN)
                .pattern("/")
                .pattern("*")
                .define('*', LsBlocks.SMALL_LOGINAR_URN)
                .define('/', LsItems.MEDIUM_CRYSTAL)
                .unlockedBy("has_item", has(LsBlocks.SMALL_LOGINAR_URN))
                .save(consumer);

        upgradedUrn(LsBlocks.LARGE_LOGINAR_URN)
                .pattern("/")
                .pattern("*")
                .define('*', LsBlocks.MEDIUM_LOGINAR_URN)
                .define('/', LsItems.LARGE_CRYSTAL)
                .unlockedBy("has_item", has(LsBlocks.MEDIUM_LOGINAR_URN))
                .save(consumer);

        upgradedUrn(LsBlocks.HUGE_LOGINAR_URN)
                .pattern("/")
                .pattern("*")
                .define('*', LsBlocks.LARGE_LOGINAR_URN)
                .define('/', LsItems.HUGE_CRYSTAL)
                .unlockedBy("has_item", has(LsBlocks.LARGE_LOGINAR_URN))
                .save(consumer);

        upgradedUrn(LsBlocks.SUPER_LOGINAR_URN)
                .pattern("/")
                .pattern("*")
                .define('*', LsBlocks.HUGE_LOGINAR_URN)
                .define('/', LsItems.SUPER_CRYSTAL)
                .unlockedBy("has_item", has(LsBlocks.HUGE_LOGINAR_URN))
                .save(consumer);

        // Upgrade recipes
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LsItems.BACKPACK_UPGRADE)
                .pattern(" e ")
                .pattern(" l ")
                .pattern("lal")
                .define('a', LsItems.LOGINAR_ANTENNA)
                .define('e', Tags.Items.ENDER_PEARLS)
                .define('l', Tags.Items.LEATHERS)
                .unlockedBy("has_item", has(LsItems.LOGINAR_ANTENNA))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LsItems.ITEM_SWAPPER_UPGRADE)
                .pattern(" w ")
                .pattern("i i")
                .pattern("waw")
                .define('a', LsItems.LOGINAR_ANTENNA)
                .define('i', Tags.Items.INGOTS_GOLD)
                .define('w', ItemTags.WOOL)
                .unlockedBy("has_item", has(LsItems.LOGINAR_ANTENNA))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LsItems.VACUUM_UPGRADE)
                .pattern(" i ")
                .pattern("rhr")
                .pattern("iai")
                .define('a', LsItems.LOGINAR_ANTENNA)
                .define('h', Items.HOPPER)
                .define('i', Tags.Items.INGOTS_COPPER)
                .define('r', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_item", has(LsItems.LOGINAR_ANTENNA))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LsItems.SUPPLIER_UPGRADE)
                .pattern(" / ")
                .pattern("/a/")
                .pattern("###")
                .define('a', LsItems.LOGINAR_ANTENNA)
                .define('#', Blocks.BAMBOO_BLOCK)
                .define('/', Tags.Items.INGOTS_COPPER)
                .unlockedBy("has_item", has(LsItems.LOGINAR_ANTENNA))
                .save(consumer);

        // Container items

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, LsItems.LUNCH_BOX)
                .pattern(" / ")
                .pattern("#a#")
                .pattern("#c#")
                .define('/', Tags.Items.RODS_WOODEN)
                .define('#', Blocks.RED_TERRACOTTA)
                .define('a', LsItems.SMALL_CRYSTAL)
                .define('c', LsItems.LOGINAR_CALAMARI)
                .unlockedBy("has_item", has(LsItems.SMALL_CRYSTAL))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.BREWING, LsItems.POTION_POUCH)
                .pattern("#/#")
                .pattern("#a#")
                .pattern(" # ")
                .define('a', LsItems.SMALL_CRYSTAL)
                .define('/', Tags.Items.RODS_BLAZE)
                .define('#', Tags.Items.LEATHERS)
                .unlockedBy("has_item", has(LsItems.SMALL_CRYSTAL))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, LsItems.GEM_BAG)
                .pattern("/~/")
                .pattern("#g#")
                .pattern("###")
                .define('~', LsItems.SMALL_CRYSTAL)
                .define('/', Tags.Items.NUGGETS_GOLD)
                .define('#', ItemTags.WOOL)
                .define('g', Tags.Items.GEMS)
                .unlockedBy("has_item", has(LsItems.SMALL_CRYSTAL))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, LsItems.FLOWER_BASKET)
                .pattern("/~/")
                .pattern("#g#")
                .pattern("###")
                .define('~', LsItems.SMALL_CRYSTAL)
                .define('/', Tags.Items.NUGGETS_GOLD)
                .define('#', Ingredient.of(Items.SUGAR_CANE, Items.BAMBOO))
                .define('g', ItemTags.FLOWERS)
                .unlockedBy("has_item", has(LsItems.SMALL_CRYSTAL))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, LsItems.ORE_CRATE)
                .pattern("ooo")
                .pattern("#~#")
                .pattern("###")
                .define('o', Tags.Items.RAW_MATERIALS)
                .define('~', LsItems.SMALL_CRYSTAL)
                .define('#', ItemTags.PLANKS)
                .unlockedBy("has_item", has(LsItems.SMALL_CRYSTAL))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, LsItems.SEED_BAG)
                .pattern(" ~ ")
                .pattern("#s#")
                .pattern(" # ")
                .define('~', LsItems.SMALL_CRYSTAL)
                .define('#', ItemTags.WOOL)
                .define('s', Tags.Items.SEEDS)
                .unlockedBy("has_item", has(LsItems.SMALL_CRYSTAL))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, LsItems.WOOD_RACK)
                .pattern("/ /")
                .pattern("/~/")
                .pattern("# #")
                .define('~', LsItems.SMALL_CRYSTAL)
                .define('/', Tags.Items.RODS_WOODEN)
                .define('#', ItemTags.LOGS)
                .unlockedBy("has_item", has(LsItems.SMALL_CRYSTAL))
                .save(consumer);

        // Misc

        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, LsItems.FIRE_FLINGER)
                .requires(LsItems.LOGINAR_ANTENNA)
                .requires(LsTags.Items.GEMS_FIRE_PEARL)
                .unlockedBy("has_item", has(LsItems.FIRE_PEARL))
                .save(consumer);

        // Loginar armor

        loginarArmor(consumer, LoginarArmorMaterial.IRON, Tags.Items.INGOTS_IRON);
        loginarArmor(consumer, LoginarArmorMaterial.GOLD, Tags.Items.INGOTS_GOLD);
        loginarArmor(consumer, LoginarArmorMaterial.DIAMOND, Tags.Items.GEMS_DIAMOND);
        netheriteLoginarArmor(consumer, LsItems.LOGINAR_BODY_ARMOR);
        netheriteLoginarArmor(consumer, LsItems.LOGINAR_BOOTS);
    }

    private void loginarArmor(RecipeOutput consumer, LoginarArmorMaterial material, TagKey<Item> ingredient) {
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, LsItems.LOGINAR_BODY_ARMOR.get(material))
                .pattern("###")
                .pattern("#l#")
                .pattern("l l")
                .define('#', ingredient)
                .define('l', Tags.Items.LEATHERS)
                .unlockedBy("has_item", has(ingredient))
                .save(consumer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, LsItems.LOGINAR_BOOTS.get(material))
                .pattern("#l#")
                .pattern(" # ")
                .define('#', ingredient)
                .define('l', Tags.Items.LEATHERS)
                .unlockedBy("has_item", has(ingredient))
                .save(consumer);
    }

    private void netheriteLoginarArmor(RecipeOutput consumer, Map<LoginarArmorMaterial, DeferredItem<LoginarArmorItem>> items) {
        DeferredItem<LoginarArmorItem> result = items.get(LoginarArmorMaterial.NETHERITE);
        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(items.get(LoginarArmorMaterial.DIAMOND)),
                        Ingredient.of(Tags.Items.INGOTS_NETHERITE),
                        RecipeCategory.COMBAT,
                        result.get()
                )
                .unlocks("has_netherite_ingot", has(Tags.Items.INGOTS_NETHERITE))
                .save(consumer, modId(result.getId().getPath() + "_smithing"));
    }

    private void baseUrn(RecipeOutput consumer, ItemLike clay, int clayColor) {
        String blockName = NameUtils.fromItem(clay).getPath();
        int i = blockName.lastIndexOf('_');
        String colorName = "";
        if (i > -1) {
            colorName = blockName.substring(0, i + 1);
        }

        new UrnRecipeBuilder(clayColor)
                .group("loginar:tiny_urns")
                .pattern("#~#")
                .pattern("#0#")
                .pattern("###")
                .define('#', clay)
                .define('~', LsItems.TINY_CRYSTAL)
                .define('0', Tags.Items.GEMS)
                .unlockedBy("has_item", has(LsItems.TINY_CRYSTAL))
                .save(consumer, modId(colorName + "tiny_loginar_urn"));
    }

    private UrnUpgradeRecipeBuilder upgradedUrn(ItemLike upgradedUrn) {
        return new UrnUpgradeRecipeBuilder(upgradedUrn);
    }

    private static class UrnRecipeBuilder extends ExtendedShapedRecipeBuilder<UrnBaseRecipe> {
        private final int clayColor;

        public UrnRecipeBuilder(int clayColor) {
            super(RecipeCategory.DECORATIONS, new ItemStack(LsBlocks.TINY_LOGINAR_URN));
            this.clayColor = clayColor;
        }

        @Override
        public UrnBaseRecipe createRecipe(ResourceLocation id) {
            ShapedRecipePattern pattern = ShapedRecipePattern.of(this.key, this.rows);
            return new UrnBaseRecipe(
                    Objects.requireNonNullElse(this.group, ""),
                    RecipeBuilder.determineBookCategory(this.category),
                    pattern,
                    this.result,
                    new Color(clayColor)
            );
        }
    }

    private static class UrnUpgradeRecipeBuilder extends ExtendedShapedRecipeBuilder<UrnUpgradeRecipe> {
        public UrnUpgradeRecipeBuilder(ItemLike upgradedUrn) {
            super(RecipeCategory.DECORATIONS, new ItemStack(upgradedUrn));
        }

        @Override
        public UrnUpgradeRecipe createRecipe(ResourceLocation id) {
            ShapedRecipePattern pattern = ShapedRecipePattern.of(this.key, this.rows);
            return new UrnUpgradeRecipe(
                    Objects.requireNonNullElse(this.group, ""),
                    RecipeBuilder.determineBookCategory(this.category),
                    pattern,
                    this.result
            );
        }
    }
}
