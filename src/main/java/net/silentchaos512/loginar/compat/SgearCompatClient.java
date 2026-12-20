package net.silentchaos512.loginar.compat;

import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.silentchaos512.gear.item.gear.GearArmorItem;

final class SgearCompatClient {
    private SgearCompatClient() {}

    static void register(IEventBus modEventBus) {
        modEventBus.addListener(SgearCompatClient::registerClientExtensions);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new ArmorExtensions(), SgearLoginarArmor.BODY_ARMOR.gearItem(), SgearLoginarArmor.BOOTS.gearItem());
    }

    private static class ArmorExtensions implements IClientItemExtensions {
        @Override
        public int getArmorLayerTintColor(ItemStack stack, EquipmentClientInfo.Layer layer, int layerIdx, int fallbackColor) {
            if (layer.dyeable().isPresent()) {
                // Cloth
                return IClientItemExtensions.super.getArmorLayerTintColor(stack, layer, layerIdx, fallbackColor);
            }
            return ARGB.opaque(GearArmorItem.getArmorColor(stack));
        }
    }
}
