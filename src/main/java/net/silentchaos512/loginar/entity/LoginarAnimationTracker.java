package net.silentchaos512.loginar.entity;

import net.minecraft.util.Mth;

/**
 * Client-side timers and smoothed values for loginar animations. Ticked by the entity on the client, and read by the
 * renderer with partial ticks.
 */
public class LoginarAnimationTracker {
    /** Ticks to fully sit down or stand up. */
    private static final int SIT_TICKS = 5;
    /** Ticks to fully hunch from the rain, or recover. */
    private static final int RAIN_FLINCH_TICKS = 8;
    /** Ticks to raise the front tentacles before shooting. Lowering takes a bit longer. */
    private static final int THREAT_RAISE_TICKS = 12;
    private static final int THREAT_LOWER_TICKS = 16;
    /** Length of the eating animation. */
    public static final int EAT_TICKS = 20;
    /** Ticks to fold the antennae back when starting to flee, or raise them again. */
    private static final int FLEE_TICKS = 4;
    /** Ticks to rise up and start begging, or settle back down. */
    private static final int BEG_TICKS = 6;
    /** Ticks to hold up an urn for the owner, or lower it. */
    private static final int PRESENT_TICKS = 6;
    /** Length of the reaction to a taming attempt. Newly tamed loginars wait for it to finish before sitting. */
    public static final int TAME_REACTION_TICKS = 20;

    private static final int NEVER = Integer.MIN_VALUE / 2;

    private int ticks;
    private float sitAmount;
    private float sitAmountO;
    private float rainFlinch;
    private float rainFlinchO;
    private float threatRaise;
    private float threatRaiseO;
    private float fleeAmount;
    private float fleeAmountO;
    private float begAmount;
    private float begAmountO;
    private float presentAmount;
    private float presentAmountO;
    private LoginarAttackPhase attackPhase = LoginarAttackPhase.NONE;
    private int attackPhaseStart;
    private int eatStart = NEVER;
    private int lastEatCounter;
    private boolean eatCounterSeen;
    private int tameReactionStart = NEVER;
    private boolean tameSuccess;

    /**
     * @param sitting      Whether the loginar is in its sitting pose
     * @param exposedToRain Whether rain is falling on the loginar, and nothing keeps it off
     * @param attackPhase  The synced fireball attack phase
     * @param eatCounter   A synced counter that changes each time the loginar is fed
     * @param fleeing      Whether the loginar is running away
     * @param begging      Whether the loginar is begging for food
     * @param presenting   Whether the loginar is holding up an urn for its owner
     */
    public void tick(boolean sitting, boolean exposedToRain, LoginarAttackPhase attackPhase, int eatCounter, boolean fleeing, boolean begging, boolean presenting) {
        ++ticks;
        sitAmountO = sitAmount;
        // Taming makes the loginar sit right away, so let the happy hop finish first
        boolean hopping = tameSuccess && getTameReactionProgress(0f) >= 0f;
        sitAmount = approach(sitAmount, sitting && !hopping, SIT_TICKS, SIT_TICKS);
        fleeAmountO = fleeAmount;
        fleeAmount = approach(fleeAmount, fleeing, FLEE_TICKS, FLEE_TICKS);
        begAmountO = begAmount;
        begAmount = approach(begAmount, begging, BEG_TICKS, BEG_TICKS);
        presentAmountO = presentAmount;
        presentAmount = approach(presentAmount, presenting, PRESENT_TICKS, PRESENT_TICKS);
        rainFlinchO = rainFlinch;
        rainFlinch = approach(rainFlinch, exposedToRain, RAIN_FLINCH_TICKS, RAIN_FLINCH_TICKS);
        threatRaiseO = threatRaise;
        threatRaise = approach(threatRaise, attackPhase != LoginarAttackPhase.NONE, THREAT_RAISE_TICKS, THREAT_LOWER_TICKS);

        if (attackPhase != this.attackPhase) {
            this.attackPhase = attackPhase;
            this.attackPhaseStart = ticks;
        }

        if (eatCounterSeen && eatCounter != lastEatCounter) {
            eatStart = ticks;
        }
        // The first value seen is whatever the counter was when the entity loaded, not a new feeding
        lastEatCounter = eatCounter;
        eatCounterSeen = true;
    }

    private static float approach(float value, boolean towardOne, int upTicks, int downTicks) {
        return towardOne ? Math.min(value + 1f / upTicks, 1f) : Math.max(value - 1f / downTicks, 0f);
    }

    /**
     * Starts the reaction to a taming attempt.
     */
    public void startTameReaction(boolean success) {
        tameReactionStart = ticks;
        tameSuccess = success;
    }

    /**
     * @return Progress from standing (0) to sitting (1)
     */
    public float getSitAmount(float partialTicks) {
        return Mth.lerp(partialTicks, sitAmountO, sitAmount);
    }

    /**
     * @return How hunched against the rain the loginar is, from 0 to 1
     */
    public float getRainFlinch(float partialTicks) {
        return Mth.lerp(partialTicks, rainFlinchO, rainFlinch);
    }

    /**
     * @return How far the front tentacles are raised for a fireball attack, from 0 to 1
     */
    public float getThreatRaise(float partialTicks) {
        return Mth.lerp(partialTicks, threatRaiseO, threatRaise);
    }

    /**
     * @return How far the antennae are folded back from fleeing, from 0 to 1
     */
    public float getFleeAmount(float partialTicks) {
        return Mth.lerp(partialTicks, fleeAmountO, fleeAmount);
    }

    /**
     * @return How far the loginar has risen up to beg for food, from 0 to 1
     */
    public float getBegAmount(float partialTicks) {
        return Mth.lerp(partialTicks, begAmountO, begAmount);
    }

    /**
     * @return How far the loginar is holding up an urn, from 0 to 1
     */
    public float getPresentAmount(float partialTicks) {
        return Mth.lerp(partialTicks, presentAmountO, presentAmount);
    }

    public LoginarAttackPhase getAttackPhase() {
        return attackPhase;
    }

    /**
     * @return Ticks since the attack phase last changed
     */
    public float getAttackPhaseTicks(float partialTicks) {
        return ticks - attackPhaseStart + partialTicks;
    }

    /**
     * @return Progress through the eating animation from 0 to 1, or -1 if not eating
     */
    public float getEatProgress(float partialTicks) {
        return progress(eatStart, EAT_TICKS, partialTicks);
    }

    /**
     * @return Progress through the taming reaction from 0 to 1, or -1 if not reacting
     */
    public float getTameReactionProgress(float partialTicks) {
        return progress(tameReactionStart, TAME_REACTION_TICKS, partialTicks);
    }

    public boolean wasTameSuccess() {
        return tameSuccess;
    }

    private float progress(int start, int length, float partialTicks) {
        float elapsed = ticks - start + partialTicks;
        return elapsed >= 0f && elapsed < length ? elapsed / length : -1f;
    }
}
