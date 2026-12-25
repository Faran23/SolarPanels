package io.github.faran23.solar_panels_new.color.client;

import io.github.faran23.solar_panels_new.color.GroupColor;
import io.github.faran23.solar_panels_new.config.ClientConfig;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;

public class PanelTintSource implements BlockTintSource {

    @Override
    public int color(BlockState state) {
        return argb(null);
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        return argb(level.getBlockEntity(pos) instanceof SolarPanelBlockEntity panel ? panel.getColor() : null);
    }

    // null means undyed
    static int argb(DyeColor dye) {
        GroupColor color = dye == null ? ClientConfig.defaultPanelColor() : GroupColor.fromDye(dye);
        return 0xFF000000 | color.rgb();
    }
}