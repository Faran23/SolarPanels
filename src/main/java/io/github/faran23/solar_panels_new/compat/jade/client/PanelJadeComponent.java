package io.github.faran23.solar_panels_new.compat.jade.client;

import io.github.faran23.solar_panels_new.compat.PanelInfo;
import io.github.faran23.solar_panels_new.compat.jade.SolarJadePlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum PanelJadeComponent implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        accessor.getServerData().read(SolarJadePlugin.DATA_KEY, PanelInfo.CODEC).ifPresent(info ->
                info.lines(Minecraft.getInstance().hasShiftDown()).forEach(tooltip::add));
    }

    @Override
    public Identifier getUid() {
        return SolarJadePlugin.ID;
    }
}