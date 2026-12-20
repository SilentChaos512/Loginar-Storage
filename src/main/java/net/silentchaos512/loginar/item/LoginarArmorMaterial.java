package net.silentchaos512.loginar.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.setup.LsEntityTypes;

/**
 * The materials loginar body armor and boots can be made of. Stats are taken from the matching vanilla armor material.
 */
public enum LoginarArmorMaterial {
    COPPER("copper", ArmorMaterials.COPPER),
    IRON("iron", ArmorMaterials.IRON),
    GOLD("golden", ArmorMaterials.GOLD),
    DIAMOND("diamond", ArmorMaterials.DIAMOND),
    NETHERITE("netherite", ArmorMaterials.NETHERITE);

    private final String itemPrefix;
    private final ArmorMaterial material;
    private final ResourceKey<EquipmentAsset> asset;

    LoginarArmorMaterial(String itemPrefix, ArmorMaterial material) {
        this.itemPrefix = itemPrefix;
        this.material = material;
        this.asset = ResourceKey.create(EquipmentAssets.ROOT_ID, LoginarMod.getId(itemPrefix));
    }

    /**
     * @return The first part of the item and texture names, which follows vanilla's naming (so "golden", not "gold")
     */
    public String itemPrefix() {
        return itemPrefix;
    }

    public ResourceKey<EquipmentAsset> asset() {
        return asset;
    }

    public Item.Properties bodyArmor(Item.Properties properties) {
        return armor(properties, ArmorType.BODY, EquipmentSlot.BODY);
    }

    public Item.Properties boots(Item.Properties properties) {
        return armor(properties, ArmorType.BOOTS, EquipmentSlot.FEET);
    }

    private Item.Properties armor(Item.Properties properties, ArmorType type, EquipmentSlot slot) {
        if (this == NETHERITE) {
            properties.fireResistant();
        }
        // Equipping is handled by FriendlyLoginar, because only the owner should be able to do it. The equippable
        // component has no such restriction, so it must not allow equipping on interact or by dispenser.
        return properties
                .durability(type.getDurability(material.durability()))
                .attributes(material.createAttributes(type))
                .enchantable(material.enchantmentValue())
                .repairable(material.repairIngredient())
                .component(
                        DataComponents.EQUIPPABLE,
                        Equippable.builder(slot)
                                .setEquipSound(material.equipSound())
                                .setAsset(asset)
                                .setAllowedEntities(LsEntityTypes.FRIENDLY_LOGINAR.get())
                                .setDispensable(false)
                                .setCanBeSheared(true)
                                .setShearingSound(SoundEvents.SADDLE_UNEQUIP)
                                .build()
                );
    }
}
