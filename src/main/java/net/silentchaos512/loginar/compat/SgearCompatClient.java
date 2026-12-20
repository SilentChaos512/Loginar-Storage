package net.silentchaos512.loginar.compat;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.component.DyedItemColor;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.silentchaos512.gear.client.util.GearColorUtils;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.loginar.LoginarMod;

import java.util.List;

final class SgearCompatClient {
    /** Same as the default color of the cloth in LoginarArmorLayer */
    private static final int DEFAULT_CLOTH_COLOR = DyedItemColor.LEATHER_COLOR;

    private SgearCompatClient() {}

    static void register(IEventBus modEventBus) {
        modEventBus.addListener(SgearCompatClient::registerItemProperties);
        // Silent Gear registers colors for all gear items, which must be replaced
        modEventBus.addListener(EventPriority.LOWEST, SgearCompatClient::registerItemColors);
    }

    private static void registerItemProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var itemSet : List.of(SgearLoginarArmor.BODY_ARMOR, SgearLoginarArmor.BOOTS)) {
                ItemProperties.register(itemSet.gearItem(), LoginarMod.getId("broken"),
                        (stack, level, entity, seed) -> GearHelper.isBroken(stack) ? 1 : 0);
            }
        });
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        // Body armor: cloth, then metal
        event.register((stack, tintIndex) -> switch (tintIndex) {
            case 0 -> DyedItemColor.getOrDefault(stack, DEFAULT_CLOTH_COLOR);
            case 1 -> GearColorUtils.getBlendedColorForPartInGear(stack, PartTypes.MAIN.get());
            default -> -1;
        }, SgearLoginarArmor.BODY_ARMOR.gearItem());
        // Boots: metal
        event.register((stack, tintIndex) -> tintIndex == 0
                ? GearColorUtils.getBlendedColorForPartInGear(stack, PartTypes.MAIN.get())
                : -1, SgearLoginarArmor.BOOTS.gearItem());
    }
}
