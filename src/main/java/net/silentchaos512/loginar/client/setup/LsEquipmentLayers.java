package net.silentchaos512.loginar.client.setup;

import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

/**
 * Enum extensions for equipment layers, referenced by enumextensions.json. These must stay out of common classes,
 * because {@link EquipmentClientInfo} does not exist on dedicated servers.
 */
public final class LsEquipmentLayers {
    public static final EnumProxy<EquipmentClientInfo.LayerType> LOGINAR_BODY_LAYER = new EnumProxy<>(
            EquipmentClientInfo.LayerType.class, "loginar:armor");
    public static final EnumProxy<EquipmentClientInfo.LayerType> LOGINAR_BOOTS_LAYER = new EnumProxy<>(
            EquipmentClientInfo.LayerType.class, "loginar:boots");

    private LsEquipmentLayers() {}
}
