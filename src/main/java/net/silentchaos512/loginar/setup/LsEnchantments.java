package net.silentchaos512.loginar.setup;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.loginar.LoginarMod;

import java.util.function.Supplier;

public final class LsEnchantments {
    public static final DeferredRegister<DataComponentType<?>> EFFECT_COMPONENTS = DeferredRegister.create(Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, LoginarMod.MOD_ID);

    /** Any enchantment with this effect lets a friendly loginar walk on water, when applied to its boots. */
    public static final Supplier<DataComponentType<Unit>> WALK_ON_WATER_EFFECT = EFFECT_COMPONENTS.register(
            "walk_on_water",
            () -> DataComponentType.<Unit>builder().persistent(Unit.CODEC).build()
    );

    // The enchantment itself is data-driven. See ModWorldGenGenerator.
    public static final ResourceKey<Enchantment> WATER_WALKING = ResourceKey.create(Registries.ENCHANTMENT, LoginarMod.getId("water_walking"));

    private LsEnchantments() {}
}
