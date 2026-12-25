package io.github.faran23.solar_panels_new.compat.top;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.compat.PanelInfo;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.ProbeMode;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Function;

public class SolarTopPlugin implements Function<ITheOneProbe, Void>, IProbeInfoProvider {
    @Override
    public Void apply(ITheOneProbe probe) {
        probe.registerProvider(this);
        return null;
    }

    @Override
    public Identifier getID() {
        return Identifier.fromNamespaceAndPath(SolarPanel.MODID, "panel");
    }

    @Override
    public void addProbeInfo(ProbeMode mode, IProbeInfo probeInfo, Player player, Level level,
                             BlockState state, IProbeHitData data) {
        if (level.getBlockEntity(data.getPos()) instanceof SolarPanelBlockEntity panel) {
            PanelInfo.of(panel).lines(mode == ProbeMode.EXTENDED).forEach(line -> probeInfo.text(line));
        }
    }
}