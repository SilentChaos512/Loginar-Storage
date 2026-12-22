package net.silentchaos512.loginar.entity;

/**
 * Where a wild loginar is in its fireball volley. Decided on the server and synced to clients, so the model can
 * telegraph the attack.
 */
public enum LoginarAttackPhase {
    /** Not shooting, or cooling down between volleys. */
    NONE,
    /** Winding up before the first fireball. */
    CHARGING,
    /** Shooting the volley, one fireball every {@link #TICKS_BETWEEN_SHOTS} ticks. */
    FIRING;

    /** Ticks between fireballs in a volley. Must match {@code WildLoginarFireballAttackGoal}. */
    public static final int TICKS_BETWEEN_SHOTS = 6;

    private static final LoginarAttackPhase[] VALUES = values();

    public static LoginarAttackPhase byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : NONE;
    }
}
