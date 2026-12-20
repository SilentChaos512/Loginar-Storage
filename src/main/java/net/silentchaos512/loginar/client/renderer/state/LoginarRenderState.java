package net.silentchaos512.loginar.client.renderer.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.loginar.entity.LoginarAntennaState;

public class LoginarRenderState extends LivingEntityRenderState {
    public ItemStack bodyArmorItem = ItemStack.EMPTY;
    public ItemStack bootsItem = ItemStack.EMPTY;
    /** ARGB color of the antenna lights, before pulsing. */
    public int antennaColor = 0xFF99FFFF;
    /** How strongly the antenna lights pulse, from 0 (steady) to 1 (fully pulsing). */
    public float antennaPulse;
    public LoginarAntennaState.Pulse antennaPulseStyle = LoginarAntennaState.Pulse.NONE;
}
