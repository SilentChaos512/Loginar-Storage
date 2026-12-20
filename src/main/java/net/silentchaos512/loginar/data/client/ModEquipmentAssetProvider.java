package net.silentchaos512.loginar.data.client;

import net.minecraft.client.data.models.EquipmentAssetProvider;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.client.setup.LsEquipmentLayers;
import net.silentchaos512.loginar.item.LoginarArmorMaterial;

import java.util.function.BiConsumer;

public class ModEquipmentAssetProvider extends EquipmentAssetProvider {
    public ModEquipmentAssetProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(BiConsumer<ResourceKey<EquipmentAsset>, EquipmentClientInfo> output) {
        for (LoginarArmorMaterial material : LoginarArmorMaterial.values()) {
            var metalLayer = new EquipmentClientInfo.Layer(LoginarMod.getId(material.itemPrefix()));
            output.accept(
                    material.asset(),
                    EquipmentClientInfo.builder()
                            .addLayers(
                                    LsEquipmentLayers.LOGINAR_BODY_LAYER.getValue(),
                                    // The cloth is leather-colored until dyed
                                    EquipmentClientInfo.Layer.leatherDyeable(LoginarMod.getId("cloth"), true),
                                    metalLayer
                            )
                            .addLayers(LsEquipmentLayers.LOGINAR_BOOTS_LAYER.getValue(), metalLayer)
                            .build()
            );
        }
    }

    @Override
    public String getName() {
        return "Loginar Storage - Equipment Asset Definitions";
    }
}
