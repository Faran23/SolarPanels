package io.github.faran23.solar_panels_new.upgrade;

import io.github.faran23.solar_panels_new.config.ServerConfig;

public record PanelStats(int generation, int transfer, int capacity) {
    public static PanelStats of(PanelUpgrades upgrades) {
        long generation = (long) ServerConfig.baseGeneration() + upgrades.bonusGeneration();
        long transfer = (long) ServerConfig.baseTransfer() + upgrades.bonusTransfer();
        long capacity = (long) ServerConfig.baseCapacity() + upgrades.bonusCapacity();

        for (int i = 0; i < ServerConfig.TIERS.size(); i++) {
            ServerConfig.Tier tier = ServerConfig.TIERS.get(i);
            long count = upgrades.count(i);
            generation = Math.min(generation + count * tier.generation(), ServerConfig.maxGeneration());
            transfer = Math.min(transfer + count * tier.transfer(), ServerConfig.maxTransfer());
            capacity = Math.min(capacity + count * tier.capacity(), ServerConfig.maxCapacity());
        }
        return new PanelStats((int) generation, (int) transfer, (int) capacity);
    }
}