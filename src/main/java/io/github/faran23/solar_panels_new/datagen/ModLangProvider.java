package io.github.faran23.solar_panels_new.datagen;

import io.github.faran23.solar_panels_new.SolarPanel;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLangProvider extends LanguageProvider {
    public ModLangProvider(PackOutput output) {
        super(output, SolarPanel.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.solar_panels", "Solar Panel");
        add("tooltip.solar_panels.shift", "Hold [Shift] for details");

        add("solar_panels.configuration.title", "Solar Panel Settings");
        section("synced", "Server Settings");
        section("client", "Client Settings");

        config("baseGeneration", "Base Generation");
        config("efficiencyPerUpgrade", "Generation per Efficiency Upgrade");
        config("baseCapacity", "Base Capacity");
        config("capacityPerUpgrade", "Capacity per Capacity Upgrade");
        config("baseOutput", "Base Output");
        config("maxEfficiencyUpgrades", "Max Efficiency Upgrades");
        config("maxCapacityUpgrades", "Max Capacity Upgrades");
        config("rainMultiplier", "Rain Multiplier");
        config("nightMultiplier", "Night Multiplier");
        config("enableCelestialLens", "Enable Celestial Lens");
        config("enableGroupUpgrades", "Enable Group Upgrades");
        config("maxGroupSize", "Max Group Size");

        config("showPlacementPreview", "Show Placement Preview");
        config("previewColor", "Preview Color");
        config("showDetailedTooltips", "Show Detailed Tooltips");
        config("defaultPanelColor", "Default Panel Color");

        add(SolarPanel.SOLAR_PANEL.get(), "Solar Panel");
    }

    private void config(String key, String name) {
        add("solar_panels.configuration." + key, name);
    }

    private void section(String type, String name) {
        String key = "solar_panels.configuration.section.solar.panels." + type + ".toml";
        add(key, name);
        add(key + ".title", name);
    }
}
