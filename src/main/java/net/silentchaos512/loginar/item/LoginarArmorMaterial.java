package net.silentchaos512.loginar.item;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;

/**
 * The materials loginar body armor and boots can be made of. Stats are taken from the matching vanilla armor material.
 */
public enum LoginarArmorMaterial {
    IRON("iron", ArmorMaterials.IRON, 15),
    GOLD("golden", ArmorMaterials.GOLD, 7),
    DIAMOND("diamond", ArmorMaterials.DIAMOND, 33),
    NETHERITE("netherite", ArmorMaterials.NETHERITE, 37);

    private final String itemPrefix;
    private final Holder<ArmorMaterial> material;
    // Not part of the armor material. These are the values vanilla uses when registering its armor items.
    private final int durabilityFactor;

    LoginarArmorMaterial(String itemPrefix, Holder<ArmorMaterial> material, int durabilityFactor) {
        this.itemPrefix = itemPrefix;
        this.material = material;
        this.durabilityFactor = durabilityFactor;
    }

    /**
     * @return The first part of the item and texture names, which follows vanilla's naming (so "golden", not "gold")
     */
    public String itemPrefix() {
        return itemPrefix;
    }

    public ArmorMaterial material() {
        return material.value();
    }

    public int getDurability(ArmorItem.Type type) {
        return type.getDurability(durabilityFactor);
    }
}
