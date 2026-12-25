package io.github.faran23.solar_panels_new.compat.jade;

import io.github.faran23.solar_panels_new.compat.PanelInfo;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum PanelJadeData implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof SolarPanelBlockEntity panel) {
            data.store(SolarJadePlugin.DATA_KEY, PanelInfo.CODEC, PanelInfo.of(panel));
        }
    }

    @Override
    public Identifier getUid() {
        return SolarJadePlugin.ID;
    }
}