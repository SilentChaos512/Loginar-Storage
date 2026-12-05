package net.silentchaos512.loginar.setup;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.level.placement.LoginarChunkFilter;

public class LsPlacementModifierTypes {
    public static final DeferredRegister<MapCodec<? extends PlacementModifier>> REGISTER = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, LoginarMod.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends PlacementModifier>, MapCodec<LoginarChunkFilter>> LOGINAR_CHUNK = REGISTER.register(
            "loginar_chunk",
            () -> LoginarChunkFilter.CODEC
    );
}
