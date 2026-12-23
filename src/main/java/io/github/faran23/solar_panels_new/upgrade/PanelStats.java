package io.github.faran23.solar_panels_new.upgrade;

import io.github.faran23.solar_panels_new.config.ServerConfig;

public class PanelStats {
    public static int fullSunOutput(PanelUpgrades upgrades) {
        long total = ServerConfig.baseGeneration()
                + (long) upgrades.efficiency() * ServerConfig.efficiencyPerUpgrade();
        return (int) Math.min(total, Integer.MAX_VALUE);
    }

    public static int capacity(PanelUpgrades upgrades) {
        long total = ServerConfig.baseCapacity()
                + (long) upgrades.capacity()  * ServerConfig.capacityPerUpgrade();
        return (int) Math.min(total, Integer.MAX_VALUE);
    }
}
