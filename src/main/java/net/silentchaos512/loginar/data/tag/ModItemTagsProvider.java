package net.silentchaos512.loginar.data.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.silentchaos512.lib.data.tag.LibItemTagsProvider;
import net.silentchaos512.loginar.setup.LsItems;
import net.silentchaos512.loginar.setup.LsTags;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends LibItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        new ModBlockItemTagsProvider(tagId -> BlockItemTagsProvider.wrapForItems(this.tag(tagId.item()))).run();

        builder(LsTags.Items.URNS_CANNOT_STORE); // Empty
        builder(LsTags.Items.URN_UPGRADES,
                LsItems.BACKPACK_UPGRADE,
                LsItems.VACUUM_UPGRADE,
                LsItems.ITEM_SWAPPER_UPGRADE,
                LsItems.SUPPLIER_UPGRADE
        );
        tag(LsTags.Items.FLOWER_BASKET_CAN_STORE)
                .addTag(BlockItemTags.FLOWERS.item())
                .add(keys(
                        Items.SMALL_DRIPLEAF,
                        Items.BIG_DRIPLEAF,
                        Items.LILY_PAD,
                        Items.SEAGRASS,
                        Items.SEA_PICKLE,
                        Items.KELP
                ));
        tag(LsTags.Items.GEM_BAG_CAN_STORE)
                .addTag(Tags.Items.GEMS)
                .add(key(Items.HEART_OF_THE_SEA));
        builder(LsTags.Items.LOGINAR_ARMOR_BODY, LsItems.LOGINAR_BODY_ARMOR.values().toArray(ItemLike[]::new));
        builder(LsTags.Items.LOGINAR_ARMOR_FEET, LsItems.LOGINAR_BOOTS.values().toArray(ItemLike[]::new));
        tag(LsTags.Items.LOGINAR_ARMOR)
                .addTag(LsTags.Items.LOGINAR_ARMOR_BODY)
                .addTag(LsTags.Items.LOGINAR_ARMOR_FEET);
        tag(ItemTags.CAULDRON_CAN_REMOVE_DYE).addTag(LsTags.Items.LOGINAR_ARMOR_BODY);
        tag(ItemTags.DURABILITY_ENCHANTABLE).addTag(LsTags.Items.LOGINAR_ARMOR);
        tag(LsTags.Items.LOGINAR_FOOD)
                .addTag(ItemTags.COALS)
                .add(key(Items.FIRE_CHARGE));
        tag(LsTags.Items.ORE_CRATE_CAN_STORE)
                .addTag(Tags.Items.RAW_MATERIALS)
                .addTag(Tags.BlockItems.ORES.item())
                .addTag(ItemTags.COALS);
        tag(LsTags.Items.SEED_BAG_CAN_STORE)
                .addTag(Tags.Items.SEEDS)
                .add(keys(Items.CARROT, Items.POTATO, Items.NETHER_WART));
        tag(LsTags.Items.WOOD_RACK_CAN_STORE)
                .addTag(ItemTags.LOGS)
                .addTag(Tags.Items.RODS_WOODEN)
                .add(key(Items.BAMBOO));

        tag(LsTags.Items.LOGINARS_IGNORE)
                .addTag(Tags.Items.TOOLS_SHEAR)
                .add(keys(Items.LEAD, Items.NAME_TAG));

        builder(LsTags.Items.GEMS_FIRE_PEARL, LsItems.FIRE_PEARL);
        tag(Tags.Items.GEMS).addTag(LsTags.Items.GEMS_FIRE_PEARL);

        builder(ItemTags.WOLF_FOOD, LsItems.LOGINAR_CALAMARI);
    }

    private void builder(TagKey<Item> tag, ItemLike... items) {
        tag(tag).add(keys(items));
    }

    private static ResourceKey<Item> key(ItemLike item) {
        return BuiltInRegistries.ITEM.getResourceKey(item.asItem()).orElseThrow();
    }

    @SuppressWarnings("unchecked")
    private static ResourceKey<Item>[] keys(ItemLike... items) {
        return Arrays.stream(items).map(ModItemTagsProvider::key).toArray(ResourceKey[]::new);
    }
}
