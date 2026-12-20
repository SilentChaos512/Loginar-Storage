package net.silentchaos512.loginar.entity;

public interface Loginar {
    /**
     * @return The current state, as synced from the server
     */
    LoginarAntennaState getAntennaState();

    /**
     * @return The client-side tracker that fades the antenna lights between colors
     */
    LoginarAntennaLight getAntennaLight();
}
