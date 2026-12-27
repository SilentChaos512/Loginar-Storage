package net.silentchaos512.loginar.entity;

import net.minecraft.util.ARGB;

/**
 * What a loginar is up to, shown by the color of its antenna lights. Decided on the server and synced to clients.
 */
public enum LoginarAntennaState {
    /** Wild loginar minding its own business. */
    NORMAL(0x99FFFF, Pulse.NONE),
    /** Wild loginar running away from a player. A dim, washed-out version of the normal color. */
    FLEEING(0x4D8088, Pulse.NONE),
    /** Wild loginar guarding its nest, with nothing to attack. */
    GUARDING(0xFFE14D, Pulse.NONE),
    /** Wild loginar that has a target. */
    ATTACKING(0xFF8C1A, Pulse.NONE),
    /** Wild loginar whose nest was disturbed. */
    ENRAGED(0xFF2A1A, Pulse.STRONG),
    /** Friendly loginar that is not fighting. */
    FRIENDLY_IDLE(0x40E0D0, Pulse.NONE),
    /** Friendly loginar that has a target. */
    FRIENDLY_COMBAT(0x4DFF4D, Pulse.NONE),
    /** Friendly loginar at or below {@link #LOW_HEALTH_FRACTION} of its max health, in or out of combat. */
    FRIENDLY_HURT(0xFF6EC7, Pulse.SOFT),
    /** Friendly loginar begging a nearby player for the food they are holding. */
    FRIENDLY_BEGGING(0xB98CFF, Pulse.NONE),
    /** Friendly loginar holding up an urn for its owner. */
    FRIENDLY_PRESENTING(0xFFF2B0, Pulse.NONE);

    /** Friendly loginars at or below this fraction of their max health show {@link #FRIENDLY_HURT}. */
    public static final float LOW_HEALTH_FRACTION = 0.25f;

    private static final LoginarAntennaState[] VALUES = values();

    private final int color;
    private final Pulse pulse;

    LoginarAntennaState(int rgb, Pulse pulse) {
        this.color = ARGB.opaque(rgb);
        this.pulse = pulse;
    }

    /**
     * @return The opaque ARGB color of the antenna lights
     */
    public int getColor() {
        return color;
    }

    /**
     * @return How the antenna lights throb in this state
     */
    public Pulse getPulse() {
        return pulse;
    }

    public static LoginarAntennaState byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : NORMAL;
    }

    /**
     * How the antenna lights throb.
     */
    public enum Pulse {
        NONE(0f, 1f),
        /** Slow and shallow, for a hurt loginar. */
        SOFT(0.12f, 0.6f),
        /** Fast and deep, for an angry loginar. */
        STRONG(0.35f, 0.35f);

        /** How fast the lights throb, in radians per tick. */
        public final float speed;
        /** How dim the lights get at the bottom of a pulse. */
        public final float minBrightness;

        Pulse(float speed, float minBrightness) {
            this.speed = speed;
            this.minBrightness = minBrightness;
        }
    }
}
