package net.silentchaos512.loginar.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.silentchaos512.loginar.LoginarMod;

/**
 * Body armor or boots for friendly loginars. This is intentionally not an {@link ArmorItem} or
 * {@link net.minecraft.world.item.Equipable}, because players and other mobs must not be able to wear it. Equipping is
 * handled by {@link net.silentchaos512.loginar.entity.FriendlyLoginar}.
 */
public class LoginarArmorItem extends Item implements LoginarArmor {
    private final LoginarArmorMaterial material;
    private final ArmorItem.Type type;
    private final ResourceLocation texture;

    public LoginarArmorItem(LoginarArmorMaterial material, ArmorItem.Type type, Properties properties) {
        super(properties.durability(material.getDurability(type)));
        this.material = material;
        this.type = type;
        String folder = type == ArmorItem.Type.BODY ? "armor" : "boots";
        this.texture = LoginarMod.getId("textures/entity/equipment/loginar/" + folder + "/" + material.itemPrefix() + ".png");
    }

    public ArmorMaterial getMaterial() {
        return material.material();
    }

    @Override
    public EquipmentSlot getSlot() {
        return type.getSlot();
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack) {
        return getMaterial().equipSound();
    }

    @Override
    public ResourceLocation getTexture(ItemStack stack) {
        return texture;
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        EquipmentSlotGroup slots = EquipmentSlotGroup.bySlot(getSlot());
        ResourceLocation id = ResourceLocation.withDefaultNamespace("armor." + type.getName());
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(id, getMaterial().getDefense(type), AttributeModifier.Operation.ADD_VALUE), slots)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, getMaterial().toughness(), AttributeModifier.Operation.ADD_VALUE), slots);
        if (getMaterial().knockbackResistance() > 0f) {
            builder.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, getMaterial().knockbackResistance(), AttributeModifier.Operation.ADD_VALUE), slots);
        }
        return builder.build();
    }

    @Override
    public int getEnchantmentValue() {
        return getMaterial().enchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return getMaterial().repairIngredient().get().test(repairCandidate) || super.isValidRepairItem(stack, repairCandidate);
    }
}
