package net.silentchaos512.loginar.entity;

import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * Client-side only. Fades the antenna lights from one state's color to the next, instead of snapping.
 */
public class LoginarAntennaLight {
    /** How many ticks a color change takes. */
    private static final int FADE_TICKS = 10;

    private LoginarAntennaState target = LoginarAntennaState.NORMAL;
    private int fromColor = target.getColor();
    private float fromPulse = 0f;
    /** The pulse style to draw. Kept from the previous state while a pulse fades out. */
    private LoginarAntennaState.Pulse pulseStyle = LoginarAntennaState.Pulse.NONE;
    private int fadeTicks = FADE_TICKS;
    private boolean initialized = false;

    /**
     * Call once per client tick with the entity's current state.
     */
    public void tick(LoginarAntennaState state) {
        if (!initialized) {
            // Entities that just loaded in should not fade in from the default color
            initialized = true;
            target = state;
            pulseStyle = state.getPulse();
            fadeTicks = FADE_TICKS;
            return;
        }

        if (state != target) {
            // Start from wherever the light is now, so a change mid-fade does not jump
            fromColor = getColor(0f);
            fromPulse = getPulse(0f);
            target = state;
            if (state.getPulse() != LoginarAntennaState.Pulse.NONE) {
                pulseStyle = state.getPulse();
            }
            fadeTicks = 0;
        } else if (fadeTicks < FADE_TICKS) {
            ++fadeTicks;
        }
    }

    private float getProgress(float partialTick) {
        return Mth.clamp((fadeTicks + partialTick) / FADE_TICKS, 0f, 1f);
    }

    /**
     * @return The ARGB color of the lights, before pulsing is applied
     */
    public int getColor(float partialTick) {
        return FastColor.ARGB32.lerp(getProgress(partialTick), fromColor, target.getColor());
    }

    /**
     * @return How strongly the lights pulse, from 0 (steady) to 1 (fully pulsing)
     */
    public float getPulse(float partialTick) {
        float targetPulse = target.getPulse() != LoginarAntennaState.Pulse.NONE ? 1f : 0f;
        return Mth.lerp(getProgress(partialTick), fromPulse, targetPulse);
    }

    /**
     * @return The speed and depth of the pulse to draw, scaled by {@link #getPulse(float)}
     */
    public LoginarAntennaState.Pulse getPulseStyle() {
        return pulseStyle;
    }
}
