package net.silentchaos512.loginar.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.core.BuiltinMaterials;
import net.silentchaos512.gear.item.GearItemSet;
import net.silentchaos512.gear.setup.SgCreativeTabs;
import net.silentchaos512.gear.setup.SgRegistries;
import net.silentchaos512.gear.setup.gear.GearProperties;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.loginar.LoginarMod;

import java.util.List;

/**
 * Modular loginar armor, which only exists when Silent Gear is installed. The recipes, tags, models, etc. are in a
 * separate pack (resources/packs/silentgear), because they would cause errors without Silent Gear.
 */
public final class SgearLoginarArmor {
    private static final DeferredRegister<GearType> GEAR_TYPES = DeferredRegister.create(SgRegistries.GEAR_TYPE_KEY, LoginarMod.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LoginarMod.MOD_ID);

    // The parents decide which armor value of a material is used
    private static final DeferredHolder<GearType, GearType> BODY_ARMOR_TYPE = GEAR_TYPES.register("loginar_armor",
            () -> GearType.Builder.of(GearTypes.CHESTPLATE)
                    .durabilityStat(GearProperties.ARMOR_DURABILITY)
                    .armorDurabilityMultiplier(16)
                    .build()
    );
    private static final DeferredHolder<GearType, GearType> BOOTS_TYPE = GEAR_TYPES.register("loginar_boots",
            () -> GearType.Builder.of(GearTypes.BOOTS)
                    .durabilityStat(GearProperties.ARMOR_DURABILITY)
                    .armorDurabilityMultiplier(13)
                    .build()
    );

    public static final GearItemSet<ModularLoginarArmorItem> BODY_ARMOR = itemSet(BODY_ARMOR_TYPE, "loginar_armor_plates", ArmorType.BODY);
    public static final GearItemSet<ModularLoginarArmorItem> BOOTS = itemSet(BOOTS_TYPE, "loginar_boot_plates", ArmorType.BOOTS);

    private SgearLoginarArmor() {}

    private static GearItemSet<ModularLoginarArmorItem> itemSet(DeferredHolder<GearType, GearType> type, String partName, ArmorType armorType) {
        var itemSet = new GearItemSet<>(
                type,
                partName,
                (gearType, properties) -> new ModularLoginarArmorItem(gearType, armorType, properties),
                GearHelper::applyBasicItemProperties
        );
        itemSet.registerGearItem(ITEMS);
        itemSet.registerMainPartItem(ITEMS);
        itemSet.registerBlueprintItem(ITEMS);
        itemSet.registerTemplateItem(ITEMS);
        return itemSet;
    }

    static void register(IEventBus modEventBus) {
        GEAR_TYPES.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(SgearLoginarArmor::addPacks);
        modEventBus.addListener(SgearLoginarArmor::addToCreativeTabs);
    }

    private static void addPacks(AddPackFindersEvent event) {
        event.addPackFinders(
                LoginarMod.getId("packs/silentgear"),
                event.getPackType(),
                Component.literal("Loginar Storage: Silent Gear"),
                PackSource.BUILT_IN,
                true,
                Pack.Position.BOTTOM
        );
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        for (var itemSet : List.of(BODY_ARMOR, BOOTS)) {
            if (event.getTab() == SgCreativeTabs.MAIN.get()) {
                event.accept(itemSet.blueprint());
                event.accept(itemSet.template());
            } else if (event.getTab() == SgCreativeTabs.GEAR.get()) {
                for (BuiltinMaterials material : BuiltinMaterials.EXAMPLE_SUB_ITEM_MATERIALS) {
                    event.accept(itemSet.constructBasicItem(material));
                }
            }
        }
    }
}
