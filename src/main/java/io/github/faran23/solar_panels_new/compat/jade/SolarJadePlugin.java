package io.github.faran23.solar_panels_new.compat.jade;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.compat.jade.client.PanelJadeComponent;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlock;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import net.minecraft.resources.Identifier;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class SolarJadePlugin implements IWailaPlugin {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(SolarPanel.MODID, "panel");
    public static final String DATA_KEY = "solar_panels:panel";

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(PanelJadeData.INSTANCE, SolarPanelBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(PanelJadeComponent.INSTANCE, SolarPanelBlock.class);
    }
}