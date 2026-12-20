package net.silentchaos512.loginar.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.data.event.DatapackRegistryGatherer;
import net.silentchaos512.loginar.setup.LsEnchantments;
import net.silentchaos512.loginar.setup.LsTags;

public final class ModEnchantmentGenerator {
    private ModEnchantmentGenerator() {}

    public static DatapackRegistryGatherer gather(DatapackRegistryGatherer gatherer) {
        return gatherer.add(Registries.ENCHANTMENT, ctx -> ctx.register(
                LsEnchantments.WATER_WALKING,
                Enchantment.enchantment(
                                Enchantment.definition(
                                        ctx.lookup(Registries.ITEM).getOrThrow(LsTags.Items.LOGINAR_ARMOR_FEET),
                                        5,
                                        1,
                                        Enchantment.constantCost(10),
                                        Enchantment.constantCost(40),
                                        2,
                                        EquipmentSlotGroup.FEET
                                )
                        )
                        .withEffect(LsEnchantments.WALK_ON_WATER_EFFECT.get())
                        .build(LsEnchantments.WATER_WALKING.identifier())
        ));
    }
}
