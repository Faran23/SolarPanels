package io.github.faran23.solar_panels_new.upgrade;

import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.util.Tooltips;
import net.minecraft.network.chat.Component;

public enum UpgradeType {
    EFFICIENCY, CAPACITY, LENS;

    // for jei
    public Component effectText() {
        return switch (this) {
            case EFFICIENCY -> effect("efficiency", Tooltips.formatFE(ServerConfig.efficiencyPerUpgrade()) + "/t");
            case CAPACITY -> effect("capacity", Tooltips.formatFE(ServerConfig.capacityPerUpgrade()));
            case LENS -> Component.translatable("tooltip.solar_panels.lens").withStyle(Tooltips.LENS);
        };
    }

    private static Component effect(String key, String amount) {
        return Component.translatable("tooltip.solar_panels.effect." + key,
                Component.literal(amount).withStyle(Tooltips.VALUE)).withStyle(Tooltips.LABEL);
    }
}