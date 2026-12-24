package io.github.faran23.solar_panels_new.upgrade;


import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PanelUpgrades(int efficiency, int capacity, boolean lens) {
    public static final PanelUpgrades EMPTY = new PanelUpgrades(0, 0, false);

    public static final Codec<PanelUpgrades> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("efficiency", 0).forGetter(PanelUpgrades::efficiency),
                    Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("capacity", 0).forGetter(PanelUpgrades::capacity),
                    Codec.BOOL.optionalFieldOf("lens", false).forGetter(PanelUpgrades::lens)
            ).apply(instance, PanelUpgrades::new)
    );

    public static final StreamCodec<ByteBuf, PanelUpgrades> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PanelUpgrades::efficiency,
            ByteBufCodecs.VAR_INT, PanelUpgrades::capacity,
            ByteBufCodecs.BOOL, PanelUpgrades::lens,
            PanelUpgrades::new
    );

    public boolean canAdd(UpgradeType upgradeType) {
        return switch (upgradeType) {
            case EFFICIENCY -> efficiency < limit(ServerConfig.maxEfficiencyUpgrades());
            case CAPACITY -> capacity < limit(ServerConfig.maxCapacityUpgrades());
            case LENS -> !lens;
        };
    }

    public PanelUpgrades with(UpgradeType upgradeType) {
        return switch (upgradeType) {
            case EFFICIENCY -> new PanelUpgrades(efficiency + 1, capacity, lens);
            case CAPACITY -> new PanelUpgrades(efficiency, capacity + 1, lens);
            case LENS -> new PanelUpgrades(efficiency, capacity, true);
        };
    }

    // 0 in the config means no limit
    private static int limit(int configured) {
        return configured == 0 ? Integer.MAX_VALUE : configured;
    }

}
