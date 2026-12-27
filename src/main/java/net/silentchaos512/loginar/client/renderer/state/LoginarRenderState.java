package net.silentchaos512.loginar.client.renderer.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.loginar.entity.LoginarAntennaState;
import net.silentchaos512.loginar.entity.LoginarAttackPhase;
import net.silentchaos512.loginar.entity.LoginarPersonality;
import org.jetbrains.annotations.Nullable;

public class LoginarRenderState extends LivingEntityRenderState {
    public ItemStack bodyArmorItem = ItemStack.EMPTY;
    public ItemStack bootsItem = ItemStack.EMPTY;
    /** The urn on the loginar's head. Empty if it is not carrying any. */
    public final ItemStackRenderState urn = new ItemStackRenderState();
    /** ARGB color of the antenna lights, before pulsing. */
    public int antennaColor = 0xFF99FFFF;
    /** How strongly the antenna lights pulse, from 0 (steady) to 1 (fully pulsing). */
    public float antennaPulse;
    public LoginarAntennaState.Pulse antennaPulseStyle = LoginarAntennaState.Pulse.NONE;
    /** What the loginar is up to, which also drives several animations. */
    public LoginarAntennaState antennaState = LoginarAntennaState.NORMAL;
    /** How far the front tentacles are raised for a fireball attack, from 0 to 1. */
    public float threatRaise;
    public LoginarAttackPhase attackPhase = LoginarAttackPhase.NONE;
    /** Ticks since {@link #attackPhase} last changed. */
    public float attackPhaseTicks;
    /** How far the antennae are folded back from fleeing, from 0 to 1. */
    public float fleeAmount;
    /** How hunched against the rain the loginar is, from 0 to 1. */
    public float rainFlinch;
    /** How far the loginar has risen up to beg for food, from 0 to 1. */
    public float begAmount;
    /** How far the loginar is holding up an urn for its owner, from 0 to 1. */
    public float presentAmount;
    /** Progress through the eating animation from 0 to 1, or -1 if not eating. */
    public float eatProgress = -1f;
    /** Progress through the reaction to a taming attempt from 0 to 1, or -1 if not reacting. */
    public float tameReactionProgress = -1f;
    public boolean tameReactionSuccess;
    /** Standing on the surface of water, thanks to its boots. */
    public boolean walkingOnWater;
    /** Progress from standing (0) to sitting (1). Wild loginars never sit. */
    public float sitAmount;
    /** Decides how the loginar sits, and its subtle standing tells. Null for wild loginars, which have none. */
    @Nullable
    public LoginarPersonality personality;
}
