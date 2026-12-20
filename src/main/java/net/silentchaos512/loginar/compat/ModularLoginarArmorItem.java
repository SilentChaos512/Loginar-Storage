package net.silentchaos512.loginar.compat;

import net.minecraft.core.Holder;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.item.gear.GearArmorItem;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.entity.FriendlyLoginar;
import net.silentchaos512.loginar.item.LoginarArmor;

import java.util.function.Supplier;

/**
 * Loginar body armor or boots made of Silent Gear parts.
 * <p>
 * Both are body armor as far as Minecraft is concerned. Players and most mobs cannot use the body slot, so only
 * {@link FriendlyLoginar} can wear this, which uses {@link #getSlot()} instead.
 */
public class ModularLoginarArmorItem extends GearArmorItem implements LoginarArmor {
    private static final ResourceLocation BODY_ARMOR_ID = ResourceLocation.withDefaultNamespace("armor." + ArmorItem.Type.BODY.getName());
    private static final ResourceLocation BOOTS_ID = ResourceLocation.withDefaultNamespace("armor." + ArmorItem.Type.BOOTS.getName());

    private final EquipmentSlot slot;
    /** All materials use the same texture, which is tinted with the material color */
    private final ResourceLocation texture;

    public ModularLoginarArmorItem(Supplier<GearType> gearType, EquipmentSlot slot) {
        super(gearType, ArmorItem.Type.BODY);
        this.slot = slot;
        String folder = slot == EquipmentSlot.BODY ? "armor" : "boots";
        this.texture = LoginarMod.getId("textures/entity/equipment/loginar/" + folder + "/modular.png");
        // Armor items are put on entities in front of dispensers, but loginars must be equipped by their owner
        DispenserBlock.registerBehavior(this, new DefaultDispenseItemBehavior());
    }

    @Override
    public EquipmentSlot getSlot() {
        return this.slot;
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack) {
        return this.getEquipSound();
    }

    @Override
    public ResourceLocation getTexture(ItemStack stack) {
        return this.texture;
    }

    @Override
    public int getTextureColor(ItemStack stack) {
        return 0xFF000000 | GearArmorItem.getArmorColor(stack);
    }

    @Override
    public boolean canEquip(ItemStack stack, EquipmentSlot armorType, LivingEntity entity) {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    /**
     * Silent Gear puts the modifiers in the slot of the armor type, and those of traits in the slot of the parent gear
     * type (chest for body armor). They must be in the slot the loginar wears it in.
     */
    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(this.slot);
        var builder = ItemAttributeModifiers.builder();
        for (var entry : super.getDefaultAttributeModifiers(stack).modifiers()) {
            AttributeModifier modifier = entry.modifier();
            EquipmentSlotGroup entrySlot = entry.slot();
            if (entrySlot == EquipmentSlotGroup.BODY || entrySlot == EquipmentSlotGroup.CHEST) {
                entrySlot = slotGroup;
                if (this.slot == EquipmentSlot.FEET && modifier.id().equals(BODY_ARMOR_ID)) {
                    // Must not have the same ID as the modifiers of body armor
                    modifier = new AttributeModifier(BOOTS_ID, modifier.amount(), modifier.operation());
                }
            }
            builder.add(entry.attribute(), modifier, entrySlot);
        }
        return builder.build();
    }
}
