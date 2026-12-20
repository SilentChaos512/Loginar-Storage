package net.silentchaos512.loginar.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * An item that friendly loginars can wear, either {@link LoginarArmorItem} or the modular armor added when Silent Gear
 * is installed. Equipping is handled by {@link net.silentchaos512.loginar.entity.FriendlyLoginar}, rendering by
 * {@link net.silentchaos512.loginar.client.renderer.LoginarArmorLayer}.
 */
public interface LoginarArmor {
    /**
     * @return The slot of the loginar that this is worn in, {@link EquipmentSlot#BODY} or {@link EquipmentSlot#FEET}
     */
    EquipmentSlot getSlot();

    Holder<SoundEvent> getEquipSound(ItemStack stack);

    /**
     * The texture of the armor itself. Body armor also has a dyeable cloth part, which is the same for all armor.
     */
    ResourceLocation getTexture(ItemStack stack);

    /**
     * @return The ARGB color the texture is tinted with
     */
    default int getTextureColor(ItemStack stack) {
        return 0xFFFFFFFF;
    }
}
