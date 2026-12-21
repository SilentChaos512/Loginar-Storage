package net.silentchaos512.loginar.entity;

import java.util.UUID;

/**
 * How a friendly loginar behaves when sitting. Derived from the entity's UUID, so it is stable across reloads and the
 * same on every client without being saved or synced.
 */
public enum LoginarPersonality {
    /** Curls its tentacles underneath to keep warm. The most common. */
    TUCKED(50),
    /** Tucked, with drooping antennae that sway slowly and the occasional sleepy nod. */
    DROWSY(30),
    /** Doesn't mind the cold, and sprawls its tentacles out flat. */
    SPRAWLER(20);

    private static final LoginarPersonality[] VALUES = values();
    private static final int TOTAL_WEIGHT;

    static {
        int total = 0;
        for (LoginarPersonality personality : VALUES) {
            total += personality.weight;
        }
        TOTAL_WEIGHT = total;
    }

    private final int weight;

    LoginarPersonality(int weight) {
        this.weight = weight;
    }

    public static LoginarPersonality fromUuid(UUID uuid) {
        long bits = uuid.getMostSignificantBits() ^ uuid.getLeastSignificantBits();
        // Mix the bits so similar UUIDs don't all land on the same personality
        bits ^= bits >>> 33;
        bits *= 0xFF51AFD7ED558CCDL;
        bits ^= bits >>> 33;
        int roll = (int) Math.floorMod(bits, (long) TOTAL_WEIGHT);
        for (LoginarPersonality personality : VALUES) {
            roll -= personality.weight;
            if (roll < 0) {
                return personality;
            }
        }
        return TUCKED;
    }
}
