package net.silentchaos512.loginar.setup;

import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.loginar.LoginarMod;

public class LsCriteriaTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> REGISTER = DeferredRegister.create(Registries.TRIGGER_TYPE, LoginarMod.MOD_ID);

    /** The player gave an urn to a friendly loginar, either by using it on the loginar or through the screen. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> GAVE_URN_TO_LOGINAR = REGISTER.register(
            "gave_urn_to_loginar",
            PlayerTrigger::new
    );
}
