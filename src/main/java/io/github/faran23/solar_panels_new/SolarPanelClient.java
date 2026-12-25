package io.github.faran23.solar_panels_new;

import io.github.faran23.solar_panels_new.color.client.PanelItemTint;
import io.github.faran23.solar_panels_new.color.client.PanelTintSource;
import io.github.faran23.solar_panels_new.config.ClientConfig;
import io.github.faran23.solar_panels_new.panel.client.PanelTooltip;
import io.github.faran23.solar_panels_new.preview.client.PlacementPreview;
import io.github.faran23.solar_panels_new.upgrade.client.UpgradeTooltip;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

@Mod(value = SolarPanel.MODID, dist = Dist.CLIENT)
public class SolarPanelClient {
    public SolarPanelClient(ModContainer container, IEventBus modEventBus) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(PanelTooltip::onTooltip);
        NeoForge.EVENT_BUS.addListener(UpgradeTooltip::onTooltip);
        NeoForge.EVENT_BUS.addListener(PlacementPreview::onClientTick);

        modEventBus.addListener((RegisterColorHandlersEvent.BlockTintSources event) ->
                event.register(List.of(new PanelTintSource()), SolarPanel.SOLAR_PANEL.get()));
        modEventBus.addListener((RegisterColorHandlersEvent.ItemTintSources event) ->
                event.register(Identifier.fromNamespaceAndPath(SolarPanel.MODID, "panel_color"), PanelItemTint.MAP_CODEC));

        // Redraws when the default color may have changed
        modEventBus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getSpec() == ClientConfig.SPEC) {
                Minecraft minecraft = Minecraft.getInstance();
                minecraft.execute(() -> {
                    if (minecraft.level != null) {
                        minecraft.levelExtractor.allChanged();
                    }
                });
            }
        });
    }
}