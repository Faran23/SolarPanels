package io.github.faran23.solar_panels_new.panel.client;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.color.GroupColor;
import io.github.faran23.solar_panels_new.config.ClientConfig;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.upgrade.PanelStats;
import io.github.faran23.solar_panels_new.upgrade.PanelUpgrades;
import io.github.faran23.solar_panels_new.util.Tooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

public class PanelTooltip {
    private static final int BAR_LENGTH = 40;

    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() != SolarPanel.SOLAR_PANEL_ITEM.get() || !ServerConfig.SPEC.isLoaded()) {
            return;
        }

        PanelUpgrades upgrades = stack.getOrDefault(SolarPanel.UPGRADES.get(), PanelUpgrades.EMPTY);
        int output = PanelStats.fullSunOutput(upgrades);
        int capacity = PanelStats.capacity(upgrades);
        int energy = Math.min(stack.getOrDefault(SolarPanel.STORED_ENERGY.get(), 0), capacity);
        boolean details = ClientConfig.showDetailedTooltips();
        boolean shift = details && Minecraft.getInstance().hasShiftDown();

        List<Component> lines = new ArrayList<>();
        lines.add(line("output", value(Tooltips.formatFE(output) + "/t")));
        lines.add(line("capacity", value(Tooltips.formatFE(capacity))));

        Component bar = bar(energy, capacity);
        if (shift) {
            String amounts = " " + Tooltips.formatFE(energy) + " / " + Tooltips.formatFE(capacity);
            lines.add(Component.empty().append(bar).append(value(amounts)));
            addDetails(lines, upgrades, output, capacity);

            DyeColor dye = stack.get(SolarPanel.GROUP_COLOR.get());
            Component color = dye == null
                    ? Component.translatable("tooltip.solar_panels.color_default").withStyle(Tooltips.VALUE)
                    : GroupColor.fromDye(dye).getTranslatedName();
            lines.add(line("color", color));
        } else {
            lines.add(bar);
            if (details) {
                lines.add(Tooltips.shiftHint());
            }
        }

        event.getToolTip().addAll(1, lines);
    }

    private static void addDetails(List<Component> lines, PanelUpgrades upgrades, int output, int capacity) {
        lines.add(Component.translatable("tooltip.solar_panels.upgrades_header").withStyle(Tooltips.TITLE));
        lines.add(upgradeLine("efficiency_upgrades", upgrades.efficiency(),
                Tooltips.formatFE(output - ServerConfig.baseGeneration()) + "/t"));
        lines.add(upgradeLine("capacity_upgrades", upgrades.capacity(),
                Tooltips.formatFE(capacity - ServerConfig.baseCapacity())));

        if (upgrades.lens()) {
            lines.add(indented(Component.translatable("tooltip.solar_panels.lens").withStyle(Tooltips.LENS)));
        } else {
            lines.add(line("no_lens", value(Math.round(ServerConfig.rainMultiplier() * 100))));
        }
    }

    private static Component upgradeLine(String key, int count, String bonus) {
        Component line = line(key, value(count));
        if (count > 0) {
            line = Component.empty()
                    .append(line)
                    .append(Component.literal(" (+" + bonus + ")").withStyle(Tooltips.LABEL));
        }
        return indented(line);
    }

    private static Component indented(Component line) {
        return Component.literal("  ").append(line);
    }

    private static Component bar(int energy, int capacity) {
        int filled = capacity > 0 ? (int) ((long) energy * BAR_LENGTH / capacity) : 0;
        return Component.literal("|".repeat(filled)).withStyle(ChatFormatting.GREEN)
                .append(Component.literal("|".repeat(BAR_LENGTH - filled)).withStyle(Tooltips.HINT));
    }

    private static Component line(String key, Object... args) {
        return Component.translatable("tooltip.solar_panels." + key, args).withStyle(Tooltips.LABEL);
    }

    private static Component value(Object value) {
        return Component.literal(String.valueOf(value)).withStyle(Tooltips.VALUE);
    }
}