package net.silentchaos512.loginar.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.setup.LsItems;
import net.silentchaos512.loginar.setup.LsTags;

import java.util.Arrays;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(GatherDataEvent event, BlockTagsProvider blocks) {
        super(event.getGenerator().getPackOutput(), event.getLookupProvider(), blocks.contentsGetter(), LoginarMod.MOD_ID, event.getExistingFileHelper());
    }

    @Override
    protected void addTags(HolderLookup.Provider p_256380_) {
        copy(LsTags.Blocks.URNS, LsTags.Items.URNS);
        builder(LsTags.Items.URNS_CANNOT_STORE); // Empty
        builder(LsTags.Items.URN_UPGRADES,
                LsItems.BACKPACK_UPGRADE,
                LsItems.VACUUM_UPGRADE,
                LsItems.ITEM_SWAPPER_UPGRADE,
                LsItems.SUPPLIER_UPGRADE
        );
        tag(LsTags.Items.FLOWER_BASKET_CAN_STORE)
                .addTag(ItemTags.FLOWERS);
        tag(LsTags.Items.GEM_BAG_CAN_STORE)
                .addTag(Tags.Items.GEMS);
        builder(LsTags.Items.LOGINAR_ARMOR_BODY, LsItems.LOGINAR_BODY_ARMOR.values().toArray(ItemLike[]::new));
        builder(LsTags.Items.LOGINAR_ARMOR_FEET, LsItems.LOGINAR_BOOTS.values().toArray(ItemLike[]::new));
        tag(LsTags.Items.LOGINAR_ARMOR)
                .addTag(LsTags.Items.LOGINAR_ARMOR_BODY)
                .addTag(LsTags.Items.LOGINAR_ARMOR_FEET);
        tag(ItemTags.DYEABLE).addTag(LsTags.Items.LOGINAR_ARMOR_BODY);
        tag(ItemTags.DURABILITY_ENCHANTABLE).addTag(LsTags.Items.LOGINAR_ARMOR);
        tag(LsTags.Items.LOGINAR_FOOD)
                .addTag(ItemTags.COALS)
                .add(Items.FIRE_CHARGE);
        tag(LsTags.Items.ORE_CRATE_CAN_STORE)
                .addTag(Tags.Items.RAW_MATERIALS)
                .addTag(Tags.Items.ORES)
                .addTag(ItemTags.COALS);
        tag(LsTags.Items.SEED_BAG_CAN_STORE)
                .addTag(Tags.Items.SEEDS)
                .add(Items.CARROT, Items.POTATO, Items.NETHER_WART);
        tag(LsTags.Items.WOOD_RACK_CAN_STORE)
                .addTag(ItemTags.LOGS)
                .addTag(Tags.Items.RODS_WOODEN)
                .add(Items.BAMBOO);

        builder(LsTags.Items.GEMS_FIRE_PEARL, LsItems.FIRE_PEARL);
        tag(Tags.Items.GEMS).addTag(LsTags.Items.GEMS_FIRE_PEARL);

        builder(ItemTags.WOLF_FOOD, LsItems.LOGINAR_CALAMARI);
    }

    private void builder(TagKey<Item> tag, ItemLike... items) {
        tag(tag).add(Arrays.stream(items).map(ItemLike::asItem).toArray(Item[]::new));
    }
}
