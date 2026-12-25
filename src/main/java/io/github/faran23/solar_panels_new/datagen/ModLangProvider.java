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

        add("tooltip.solar_panels.output", "Output: %s");
        add("tooltip.solar_panels.capacity", "Capacity: %s");
        add("tooltip.solar_panels.efficiency_upgrades", "Efficiency ×%s");
        add("tooltip.solar_panels.capacity_upgrades", "Capacity ×%s");
        add("tooltip.solar_panels.lens", "☾ Works at night and in rain");
        add("tooltip.solar_panels.no_lens", "Daytime only · %s%% in rain");
        add("tooltip.solar_panels.upgrades_header", "Upgrades:");

        add(SolarPanel.EFFICIENCY_UPGRADE.get(), "Efficiency Upgrade");
        add(SolarPanel.CAPACITY_UPGRADE.get(), "Capacity Upgrade");
        add(SolarPanel.CELESTIAL_LENS.get(), "Celestial Lens");
        add(SolarPanel.GROUP_EFFICIENCY_UPGRADE.get(), "Group Efficiency Upgrade");
        add(SolarPanel.GROUP_CAPACITY_UPGRADE.get(), "Group Capacity Upgrade");
        add(SolarPanel.GROUP_CELESTIAL_LENS.get(), "Group Celestial Lens");

        add("message.solar_panels.lens_disabled", "Celestial Lenses are disabled");
        add("message.solar_panels.group_disabled", "Group upgrades are disabled");
        add("message.solar_panels.has_lens", "This panel already has a lens");
        add("message.solar_panels.has_lens.group", "Every panel in this group already has a lens");
        add("message.solar_panels.at_limit", "This panel is at the upgrade limit");
        add("message.solar_panels.at_limit.group", "Every panel in this group is at the upgrade limit");

        add("tooltip.solar_panels.effect.efficiency", "+%s generation");
        add("tooltip.solar_panels.effect.capacity", "+%s capacity");
        add("tooltip.solar_panels.effect.group", "Every panel in a group");
        add("tooltip.solar_panels.use", "Right-click a panel to apply");
        add("tooltip.solar_panels.use.spread", "Sneak + right-click: one per panel in a group");

        add("tooltip.solar_panels.use.permanent", "Can't be removed once applied");
        add("tooltip.solar_panels.use.remove", "Sneak + right-click empty-handed to take one back");
        add("message.solar_panels.group_permanent", "Upgrades from group items can't be removed");

        add("tooltip.solar_panels.color", "Color: %s");
        add("tooltip.solar_panels.color_default", "Default");

        add("message.solar_panels.joins_group", "Joins group: %s → %s panels");

        add("config.jade.plugin_solar_panels.panel", "Solar Panel");
        add("info.solar_panels.generating", "Generating %s");
        add("info.solar_panels.rain", "Raining (%s%% output)");
        add("info.solar_panels.night", "Night");
        add("info.solar_panels.no_sky", "No view of the sky");
        add("info.solar_panels.full", "Full");
        add("info.solar_panels.energy", "Energy: %s");
        add("info.solar_panels.group", "Group: %s panels");

        add("jei.solar_panels.panel_upgrades", "Panel Upgrades");
        add("jei.solar_panels.info.panel", "Generates energy in daylight under open sky. Rain and night reduce it. "
                + "Panels touching side by side form a group that shares its energy and can be extracted from a single point. "
                + "Sneak and right-click a panel with a dye to color its group.");
        add("jei.solar_panels.info.lens", "A panel with a Celestial Lens works at full strength at night "
                + "and in rain. It still needs a view of the sky.");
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
