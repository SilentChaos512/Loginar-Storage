package net.silentchaos512.loginar.client.renderer.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.loginar.entity.LoginarAntennaState;
import net.silentchaos512.loginar.entity.LoginarPersonality;
import org.jetbrains.annotations.Nullable;

public class LoginarRenderState extends LivingEntityRenderState {
    public ItemStack bodyArmorItem = ItemStack.EMPTY;
    public ItemStack bootsItem = ItemStack.EMPTY;
    /** ARGB color of the antenna lights, before pulsing. */
    public int antennaColor = 0xFF99FFFF;
    /** How strongly the antenna lights pulse, from 0 (steady) to 1 (fully pulsing). */
    public float antennaPulse;
    public LoginarAntennaState.Pulse antennaPulseStyle = LoginarAntennaState.Pulse.NONE;
    /** Progress from standing (0) to sitting (1). Wild loginars never sit. */
    public float sitAmount;
    /** Decides how the loginar sits, and its subtle standing tells. Null for wild loginars, which have none. */
    @Nullable
    public LoginarPersonality personality;
}
