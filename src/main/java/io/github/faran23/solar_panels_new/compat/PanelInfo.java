package io.github.faran23.solar_panels_new.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.group.PanelGroup;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import io.github.faran23.solar_panels_new.upgrade.PanelUpgrades;
import io.github.faran23.solar_panels_new.util.Tooltips;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public record PanelInfo(SolarPanelBlockEntity.Status status, int output, long stored, long capacity,
                        int groupSize, PanelUpgrades upgrades) {
    private static final Codec<SolarPanelBlockEntity.Status> STATUS_CODEC =
            Codec.STRING.xmap(SolarPanelBlockEntity.Status::valueOf, SolarPanelBlockEntity.Status::name);

    public static final Codec<PanelInfo> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    STATUS_CODEC.fieldOf("status").forGetter(PanelInfo::status),
                    Codec.INT.fieldOf("output").forGetter(PanelInfo::output),
                    Codec.LONG.fieldOf("stored").forGetter(PanelInfo::stored),
                    Codec.LONG.fieldOf("capacity").forGetter(PanelInfo::capacity),
                    Codec.INT.fieldOf("group_size").forGetter(PanelInfo::groupSize),
                    PanelUpgrades.CODEC.fieldOf("upgrades").forGetter(PanelInfo::upgrades)
            ).apply(instance, PanelInfo::new)
    );

    // Server side only
    public static PanelInfo of(SolarPanelBlockEntity panel) {
        PanelGroup group = panel.getGroup();
        return new PanelInfo(panel.status(), panel.currentOutput(), group.stored(), group.capacity(),
                group.size(), panel.getUpgrades());
    }

    public List<Component> lines(boolean details) {
        List<Component> lines = new ArrayList<>();
        lines.add(statusLine());
//        lines.add(text("energy", value(Tooltips.formatFE(stored) + " / " + Tooltips.formatFE(capacity))));
//        lines.add(Tooltips.bar(stored, capacity));
        if (groupSize > 1) {
            lines.add(text("group", value(groupSize)));
        }

        if (details) {
            lines.add(Component.translatable("tooltip.solar_panels.upgrades_header").withStyle(Tooltips.TITLE));
            lines.add(Component.translatable("tooltip.solar_panels.efficiency_upgrades",
                    value(upgrades.efficiency())).withStyle(Tooltips.LABEL));
            lines.add(Component.translatable("tooltip.solar_panels.capacity_upgrades",
                    value(upgrades.capacity())).withStyle(Tooltips.LABEL));
            if (upgrades.lens()) {
                lines.add(Component.translatable("tooltip.solar_panels.lens").withStyle(Tooltips.LENS));
            }
        }
        return lines;
    }

    private Component statusLine() {
        return switch (status) {
            case GENERATING -> text("generating", value(Tooltips.formatFE(output) + "/t"));
            case RAIN -> text("rain", value(Math.round(ServerConfig.rainMultiplier() * 100)));
            case NIGHT -> text("night");
            case NO_SKY -> text("no_sky");
            case FULL -> text("full");
        };
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("info.solar_panels." + key, args).withStyle(Tooltips.LABEL);
    }

    private static Component value(Object value) {
        return Component.literal(String.valueOf(value)).withStyle(Tooltips.VALUE);
    }
}