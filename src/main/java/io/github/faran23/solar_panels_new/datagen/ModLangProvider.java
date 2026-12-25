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
        section("common", "Server Settings");
        section("client", "Client Settings");

        config("always_generate", "Always Generate");
        config("default_color", "Default Panel Color");
        config("initial_generation_rate", "Initial Generation Rate");
        config("initial_transfer_rate", "Initial Transfer Rate");
        config("initial_capacity", "Initial Capacity");
        config("max_generation_rate", "Max Generation Rate");
        config("max_transfer_rate", "Max Transfer Rate");
        config("max_capacity", "Max Capacity");
        config("rain_multiplier", "Rain Multiplier");
        config("night_multiplier", "Night Multiplier");
        config("enable_glass_upgrade", "Enable Glass Upgrade");
        config("max_group_size", "Max Group Size");

        for (int i = 1; i <= 4; i++) {
            config("tier" + i, "Tier " + i);
            config("tier" + i + ".title", "Tier " + i);
        }
        config("upgrade_item", "Upgrade Item");
        config("gen_increase", "Generation Increase");
        config("transfer_increase", "Transfer Increase");
        config("capacity_increase", "Capacity Increase");
        config("tooltip_color", "Tooltip Color");
        config("color", "Tooltip Color");

        config("show_placement_preview", "Show Placement Preview");
        config("preview_color", "Preview Color");
        config("show_detailed_tooltips", "Show Detailed Tooltips");

        add(SolarPanel.SOLAR_PANEL.get(), "Solar Panel");

        add("tooltip.solar_panels.output", "Generation: %s");
        add("tooltip.solar_panels.capacity", "Capacity: %s");
        add("tooltip.solar_panels.transfer", "Transfer: %s");
        add("tooltip.solar_panels.upgrades_header", "Upgrades:");
        add("tooltip.solar_panels.glass", "☾ Works at night, in rain and covered");
        add("tooltip.solar_panels.no_glass", "%s%% effective at night · %s%% effective in rain");
        add("tooltip.solar_panels.values_hint", "Hold [Ctrl] for values");
        add("tooltip.solar_panels.values", "Per item: generation, transfer, capacity");
        add("tooltip.solar_panels.effect.generation", "+%s generation");
        add("tooltip.solar_panels.effect.transfer", "+%s transfer");
        add("tooltip.solar_panels.effect.capacity", "+%s capacity");
        add("tooltip.solar_panels.color", "Color: %s");
        add("tooltip.solar_panels.color_default", "Default");

        add("message.solar_panels.has_glass", "This panel already has glass");
        add("message.solar_panels.has_glass.group", "Every panel in this group already has glass");
        add("message.solar_panels.at_limit", "This panel is at the upgrade limit");
        add("message.solar_panels.at_limit.group", "Every panel in this group is at the upgrade limit");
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
        add("jei.solar_panels.glass", "100% generation in night/rain");
        add("jei.solar_panels.info.panel", "Generates energy in daylight under an open sky. Generation rate is reduced at night time and during rainfall. "
                + "\nPanels touching side by side form a group that shares its energy and can be extracted from a single point. "
                + "\nRight-click with an upgrade item to apply it, or sneak to apply one to every panel in a group (or to as many as you have items in hand). "
                + "Sneak and right-click empty-handed to take an upgrade back out.");
        add("jei.solar_panels.info.glass", "A panel with a glass pane works at full strength at night, "
                + "in rain and when covered, in any dimension with a sky.");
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
