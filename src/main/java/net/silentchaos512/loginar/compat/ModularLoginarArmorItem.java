package net.silentchaos512.loginar.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.core.component.GearPropertiesData;
import net.silentchaos512.gear.item.gear.GearArmorItem;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.setup.LsEntityTypes;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * Loginar body armor or boots made of Silent Gear parts.
 */
public class ModularLoginarArmorItem extends GearArmorItem {
    /** All materials use the same textures. The metal is tinted with the material color, see {@link SgearCompatClient}. */
    private static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, LoginarMod.getId("modular"));

    private final ArmorType armorType;

    public ModularLoginarArmorItem(Supplier<GearType> gearType, ArmorType armorType, Properties properties) {
        super(gearType, armorType, properties);
        this.armorType = armorType;
    }

    @Override
    public void buildAttributes(ItemStack gear, ItemAttributeModifiers.Builder builder) {
        // Silent Gear does not remove the armor value of broken armor
        if (!GearHelper.isBroken(gear)) {
            super.buildAttributes(gear, builder);
        }
    }

    @Override
    public void onRecalculatePost(ItemStack gear, @Nullable Player player, GearPropertiesData finalProperties) {
        // Silent Gear puts the material color in this component, but here it is the color of the cloth
        DyedItemColor clothColor = gear.get(DataComponents.DYED_COLOR);
        super.onRecalculatePost(gear, player, finalProperties);
        if (clothColor != null) {
            gear.set(DataComponents.DYED_COLOR, clothColor);
        } else {
            gear.remove(DataComponents.DYED_COLOR);
        }

        // Keep the sound of the material, but only loginars can wear this
        Equippable base = gear.get(DataComponents.EQUIPPABLE);
        gear.set(
                DataComponents.EQUIPPABLE,
                Equippable.builder(this.armorType.getSlot())
                        .setEquipSound(base != null ? base.equipSound().orElse(SoundEvents.ARMOR_EQUIP_GENERIC) : SoundEvents.ARMOR_EQUIP_GENERIC)
                        .setAsset(ASSET)
                        .setAllowedEntities(LsEntityTypes.FRIENDLY_LOGINAR.get())
                        .setDispensable(false)
                        .setCanBeSheared(true)
                        .setShearingSound(SoundEvents.SADDLE_UNEQUIP)
                        .build()
        );
    }
}
