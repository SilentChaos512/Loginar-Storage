package net.silentchaos512.loginar.data;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.entity.EntityEquipmentPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.ConsumeItemTrigger;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.PlayerInteractTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.ItemLike;
import net.silentchaos512.lib.util.NameUtils;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.item.LoginarArmorMaterial;
import net.silentchaos512.loginar.setup.LsBlocks;
import net.silentchaos512.loginar.setup.LsCriteriaTriggers;
import net.silentchaos512.loginar.setup.LsEntityTypes;
import net.silentchaos512.loginar.setup.LsItems;
import net.silentchaos512.loginar.setup.LsTags;

import java.util.Optional;


public class ModAdvancementProvider extends AdvancementSubProvider {
    public ModAdvancementProvider(BootstrapContext<Advancement> output) {
        super(output);
    }

    @Override
    public void generate() {
        var consumer = this.output;
        var itemHolderGetter = this.output.lookup(Registries.ITEM);
        AdvancementHolder root = Advancement.Builder.advancement()
                .rootDisplay(
                        new ItemStackTemplate(LsItems.LOGINAR_ANTENNA),
                        title("root"),
                        description("root"),
                        Identifier.withDefaultNamespace("block/deepslate_bricks"),
                        AdvancementType.TASK,
                        false,
                        false,
                        false
                )
                .addCriterion("get_item", getItem(LsItems.LOGINAR_ANTENNA))
                .save(consumer, id("root"));

        // Loginar Urns
        var tinyUrn = simpleGetItem(consumer, LsBlocks.TINY_LOGINAR_URN, root);
        var smallUrn = simpleGetItem(consumer, LsBlocks.SMALL_LOGINAR_URN, tinyUrn);
        var mediumUrn = simpleGetItem(consumer, LsBlocks.MEDIUM_LOGINAR_URN, smallUrn);
        var largeUrn = simpleGetItem(consumer, LsBlocks.LARGE_LOGINAR_URN, mediumUrn);
        var hugeUrn = simpleGetItem(consumer, LsBlocks.HUGE_LOGINAR_URN, largeUrn);
        var superUrn = simpleGetItem(consumer, LsBlocks.SUPER_LOGINAR_URN, hugeUrn, AdvancementType.GOAL);

        var loginarCalamari = Advancement.Builder.advancement()
                .parent(root)
                .display(
                        LsItems.LOGINAR_CALAMARI.get(),
                        title("loginar_calamari"),
                        description("loginar_calamari"),
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion("eat_item", ConsumeItemTrigger.TriggerInstance.usedItem(itemHolderGetter, LsItems.LOGINAR_CALAMARI))
                .save(consumer, id("loginar_calamari"));

        // The entity is checked after the item is used, so this is granted when equipping the second piece
        var fullyArmored = EntityPredicate.Builder.entity()
                .of(this.output.lookup(Registries.ENTITY_TYPE), LsEntityTypes.FRIENDLY_LOGINAR.get())
                .equipment(EntityEquipmentPredicate.Builder.equipment()
                        .body(ItemPredicate.Builder.item().of(itemHolderGetter, LsTags.Items.LOGINAR_ARMOR_BODY))
                        .feet(ItemPredicate.Builder.item().of(itemHolderGetter, LsTags.Items.LOGINAR_ARMOR_FEET))
                );
        var armoredLoginar = Advancement.Builder.advancement()
                .parent(root)
                .display(
                        LsItems.LOGINAR_BODY_ARMOR.get(LoginarArmorMaterial.DIAMOND).get(),
                        title("armored_loginar"),
                        description("armored_loginar"),
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion("equip_armor", PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(
                        ItemPredicate.Builder.item().of(itemHolderGetter, LsTags.Items.LOGINAR_ARMOR),
                        Optional.of(EntityPredicate.wrap(fullyArmored))
                ))
                .save(consumer, id("armored_loginar"));

        var urnCarrier = Advancement.Builder.advancement()
                .parent(root)
                .display(
                        LsBlocks.SMALL_LOGINAR_URN.asItem(),
                        title("urn_carrier"),
                        description("urn_carrier"),
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion("give_urn", LsCriteriaTriggers.GAVE_URN_TO_LOGINAR.get().createCriterion(new PlayerTrigger.TriggerInstance(Optional.empty())))
                .save(consumer, id("urn_carrier"));
    }

    private static AdvancementHolder simpleGetItem(BootstrapContext<Advancement> consumer, ItemLike item, AdvancementHolder parent) {
        return simpleGetItem(consumer, item, parent, NameUtils.fromItem(item).getPath());
    }

    private static AdvancementHolder simpleGetItem(BootstrapContext<Advancement> consumer, ItemLike item, AdvancementHolder parent, AdvancementType advancementType) {
        return simpleGetItem(consumer, item, new ItemStackTemplate(item.asItem()), parent, NameUtils.fromItem(item).getPath(), advancementType);
    }

    private static AdvancementHolder simpleGetItem(BootstrapContext<Advancement> consumer, ItemLike item, AdvancementHolder parent, String key) {
        return simpleGetItem(consumer, item, new ItemStackTemplate(item.asItem()), parent, key, AdvancementType.TASK);
    }

    private static AdvancementHolder simpleGetItem(BootstrapContext<Advancement> consumer, ItemLike item, ItemStackTemplate icon, AdvancementHolder parent, String key, AdvancementType advancementType) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, title(key), description(key), advancementType, true, true, false)
                .addCriterion("get_item", getItem(item))
                .save(consumer, id(key));
    }

    private static String id(String path) {
        return LoginarMod.getId(path).toString();
    }

    private static Criterion<InventoryChangeTrigger.TriggerInstance> getItem(ItemLike... items) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(items);
    }

    private static Criterion<InventoryChangeTrigger.TriggerInstance> getItem(HolderGetter<Item> itemHolderGetter, TagKey<Item> tag) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(
                ItemPredicate.Builder.item().of(itemHolderGetter, tag).build()
        );
    }

    private static Component title(String key) {
        return Component.translatable("advancement.loginar." + key + ".title");
    }

    private static Component description(String key) {
        return Component.translatable("advancement.loginar." + key + ".description");
    }
}
