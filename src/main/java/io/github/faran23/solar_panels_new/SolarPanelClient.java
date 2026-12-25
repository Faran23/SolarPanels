package io.github.faran23.solar_panels_new;

import io.github.faran23.solar_panels_new.panel.client.PanelTooltip;
import io.github.faran23.solar_panels_new.upgrade.client.UpgradeTooltip;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = SolarPanel.MODID, dist = Dist.CLIENT)
public class SolarPanelClient {
    public SolarPanelClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(PanelTooltip::onTooltip);
        NeoForge.EVENT_BUS.addListener(UpgradeTooltip::onTooltip);
    }

}
