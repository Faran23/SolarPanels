package io.github.faran23.solar_panels_new.upgrade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

// bonus values only come from old mod panels, which saved totals instead of counts
public record PanelUpgrades(List<Integer> tiers, boolean glass,
                            int bonusGeneration, int bonusTransfer, int bonusCapacity) {

    public static final PanelUpgrades EMPTY = new PanelUpgrades(List.of(), false, 0, 0, 0);

    public static final Codec<PanelUpgrades> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.intRange(0, Integer.MAX_VALUE).listOf().optionalFieldOf("tiers", List.of()).forGetter(PanelUpgrades::tiers),
                    Codec.BOOL.optionalFieldOf("glass", false).forGetter(PanelUpgrades::glass),
                    Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("bonus_generation", 0).forGetter(PanelUpgrades::bonusGeneration),
                    Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("bonus_transfer", 0).forGetter(PanelUpgrades::bonusTransfer),
                    Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("bonus_capacity", 0).forGetter(PanelUpgrades::bonusCapacity)
            ).apply(instance, PanelUpgrades::new)
    );

    public static final StreamCodec<ByteBuf, PanelUpgrades> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), PanelUpgrades::tiers,
            ByteBufCodecs.BOOL, PanelUpgrades::glass,
            ByteBufCodecs.VAR_INT, PanelUpgrades::bonusGeneration,
            ByteBufCodecs.VAR_INT, PanelUpgrades::bonusTransfer,
            ByteBufCodecs.VAR_INT, PanelUpgrades::bonusCapacity,
            PanelUpgrades::new
    );

    // Always one count per tier, so that equal panels stack
    public PanelUpgrades {
        Integer[] counts = new Integer[ServerConfig.TIERS.size()];
        for (int i = 0; i < counts.length; i++) {
            counts[i] = i < tiers.size() ? tiers.get(i) : 0;
        }
        tiers = List.of(counts);
    }

    public int count(int tier) {
        return tiers.get(tier);
    }

    public PanelUpgrades with(int tier) {
        return withCount(tier, count(tier) + 1);
    }

    public PanelUpgrades without(int tier) {
        return withCount(tier, count(tier) - 1);
    }

    public PanelUpgrades withGlass(boolean value) {
        return new PanelUpgrades(tiers, value, bonusGeneration, bonusTransfer, bonusCapacity);
    }

    public boolean canAdd(int tier) {
        return !PanelStats.of(this).equals(PanelStats.of(with(tier)));
    }

    public int highestTier() {
        for (int i = tiers.size() - 1; i >= 0; i--) {
            if (count(i) > 0 && ServerConfig.TIERS.get(i).item() != Items.AIR) {
                return i;
            }
        }
        return -1;
    }

    private PanelUpgrades withCount(int tier, int count) {
        List<Integer> counts = new ArrayList<>(tiers);
        counts.set(tier, count);
        return new PanelUpgrades(counts, glass, bonusGeneration, bonusTransfer, bonusCapacity);
    }
}