package io.github.faran23.solar_panels_new.upgrade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PanelUpgrades(int efficiency, int capacity, boolean lens,
                            int groupEfficiency, int groupCapacity, boolean groupLens) {
    public static final PanelUpgrades EMPTY = new PanelUpgrades(0, 0, false);

    public static final Codec<PanelUpgrades> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("efficiency", 0).forGetter(PanelUpgrades::efficiency),
                    Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("capacity", 0).forGetter(PanelUpgrades::capacity),
                    Codec.BOOL.optionalFieldOf("lens", false).forGetter(PanelUpgrades::lens),
                    Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("group_efficiency", 0).forGetter(PanelUpgrades::groupEfficiency),
                    Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("group_capacity", 0).forGetter(PanelUpgrades::groupCapacity),
                    Codec.BOOL.optionalFieldOf("group_lens", false).forGetter(PanelUpgrades::groupLens)
            ).apply(instance, PanelUpgrades::new)
    );

    public static final StreamCodec<ByteBuf, PanelUpgrades> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PanelUpgrades::efficiency,
            ByteBufCodecs.VAR_INT, PanelUpgrades::capacity,
            ByteBufCodecs.BOOL, PanelUpgrades::lens,
            ByteBufCodecs.VAR_INT, PanelUpgrades::groupEfficiency,
            ByteBufCodecs.VAR_INT, PanelUpgrades::groupCapacity,
            ByteBufCodecs.BOOL, PanelUpgrades::groupLens,
            PanelUpgrades::new
    );

    // All removable, as with panels from the old mod
    public PanelUpgrades(int efficiency, int capacity, boolean lens) {
        this(efficiency, capacity, lens, 0, 0, false);
    }

    public boolean canAdd(UpgradeType upgradeType) {
        return switch (upgradeType) {
            case EFFICIENCY -> efficiency < limit(ServerConfig.maxEfficiencyUpgrades());
            case CAPACITY -> capacity < limit(ServerConfig.maxCapacityUpgrades());
            case LENS -> !lens;
        };
    }

    public PanelUpgrades with(UpgradeType upgradeType, boolean fromGroup) {
        int permanent = fromGroup ? 1 : 0;
        return switch (upgradeType) {
            case EFFICIENCY -> new PanelUpgrades(efficiency + 1, capacity, lens,
                    groupEfficiency + permanent, groupCapacity, groupLens);
            case CAPACITY -> new PanelUpgrades(efficiency, capacity + 1, lens,
                    groupEfficiency, groupCapacity + permanent, groupLens);
            case LENS -> new PanelUpgrades(efficiency, capacity, true,
                    groupEfficiency, groupCapacity, fromGroup);
        };
    }

    // Lens first, then capacity, then efficiency. Null if nothing can be taken out
    public UpgradeType nextRemovable() {
        if (lens && !groupLens) {
            return UpgradeType.LENS;
        }
        if (capacity > groupCapacity) {
            return UpgradeType.CAPACITY;
        }
        if (efficiency > groupEfficiency) {
            return UpgradeType.EFFICIENCY;
        }
        return null;
    }

    public PanelUpgrades without(UpgradeType upgradeType) {
        return switch (upgradeType) {
            case EFFICIENCY -> new PanelUpgrades(efficiency - 1, capacity, lens,
                    groupEfficiency, groupCapacity, groupLens);
            case CAPACITY -> new PanelUpgrades(efficiency, capacity - 1, lens,
                    groupEfficiency, groupCapacity, groupLens);
            case LENS -> new PanelUpgrades(efficiency, capacity, false,
                    groupEfficiency, groupCapacity, false);
        };
    }

    // 0 in the config means no limit
    private static int limit(int configured) {
        return configured == 0 ? Integer.MAX_VALUE : configured;
    }
}