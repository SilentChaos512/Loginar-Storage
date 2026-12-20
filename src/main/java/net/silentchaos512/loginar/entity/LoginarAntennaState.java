package net.silentchaos512.loginar.entity;

import net.minecraft.util.FastColor;

/**
 * What a loginar is up to, shown by the color of its antenna lights. Decided on the server and synced to clients.
 */
public enum LoginarAntennaState {
    /** Wild loginar minding its own business. */
    NORMAL(0x99FFFF, false),
    /** Wild loginar running away from a player. A dim, washed-out version of the normal color. */
    FLEEING(0x4D8088, false),
    /** Wild loginar guarding its nest, with nothing to attack. */
    GUARDING(0xFFE14D, false),
    /** Wild loginar that has a target. */
    ATTACKING(0xFF8C1A, false),
    /** Wild loginar whose nest was disturbed. */
    ENRAGED(0xFF2A1A, true),
    /** Friendly loginar that is not fighting. */
    FRIENDLY_IDLE(0x40E0D0, false),
    /** Friendly loginar that has a target. */
    FRIENDLY_COMBAT(0x4DFF4D, false);

    private static final LoginarAntennaState[] VALUES = values();

    private final int color;
    private final boolean pulses;

    LoginarAntennaState(int rgb, boolean pulses) {
        this.color = FastColor.ARGB32.opaque(rgb);
        this.pulses = pulses;
    }

    /**
     * @return The opaque ARGB color of the antenna lights
     */
    public int getColor() {
        return color;
    }

    /**
     * @return Whether the antenna lights throb in this state
     */
    public boolean pulses() {
        return pulses;
    }

    public static LoginarAntennaState byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : NORMAL;
    }
}
