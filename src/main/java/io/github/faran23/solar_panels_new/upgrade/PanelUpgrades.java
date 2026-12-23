package io.github.faran23.solar_panels_new.upgrade;


import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
}
