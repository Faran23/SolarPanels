package io.github.faran23.solar_panels_new.panel.client;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.color.GroupColor;
import io.github.faran23.solar_panels_new.config.ClientConfig;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.upgrade.PanelStats;
import io.github.faran23.solar_panels_new.upgrade.PanelUpgrades;
import io.github.faran23.solar_panels_new.util.Tooltips;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

import static io.github.faran23.solar_panels_new.util.Tooltips.bar;

public class PanelTooltip {

    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() != SolarPanel.SOLAR_PANEL_ITEM.get() || !ServerConfig.SPEC.isLoaded()) {
            return;
        }

        PanelUpgrades upgrades = stack.getOrDefault(SolarPanel.UPGRADES.get(), PanelUpgrades.EMPTY);
        PanelStats stats = PanelStats.of(upgrades);
        int energy = Math.min(stack.getOrDefault(SolarPanel.STORED_ENERGY.get(), 0), stats.capacity());
        boolean details = ClientConfig.showDetailedTooltips();
        boolean shift = details && Minecraft.getInstance().hasShiftDown();

        List<Component> lines = new ArrayList<>();
        lines.add(line("output", value(Tooltips.formatFE(stats.generation()) + "/t")));
        lines.add(line("transfer", value(Tooltips.formatFE(stats.transfer()) + "/t")));
        lines.add(line("capacity", value(Tooltips.formatFE(stats.capacity()))));

        Component bar = bar(energy, stats.capacity());
        if (shift) {
            String amounts = " " + Tooltips.formatFE(energy) + " / " + Tooltips.formatFE(stats.capacity());
            lines.add(Component.empty().append(bar).append(value(amounts)));
            addUpgrades(lines, upgrades, Minecraft.getInstance().hasControlDown());

            DyeColor dye = stack.get(SolarPanel.GROUP_COLOR.get());
            Component color = dye == null
                    ? Component.translatable("tooltip.solar_panels.color_default").withStyle(Tooltips.VALUE)
                    : GroupColor.fromDye(dye).getTranslatedName();
            lines.add(line("color", color));
        } else {
            lines.add(bar);
            lines.add(Component.empty());
            if (details) {
                lines.add(Tooltips.shiftHint());
            }
        }
        lines.add(Component.empty());

        event.getToolTip().addAll(1, lines);
    }

    private static void addUpgrades(List<Component> lines, PanelUpgrades upgrades, boolean values) {
        lines.add(Component.empty());
        lines.add(Component.translatable("tooltip.solar_panels.upgrades_header").withStyle(Tooltips.TITLE));

        for (int i = 0; i < ServerConfig.TIERS.size(); i++) {
            ServerConfig.Tier tier = ServerConfig.TIERS.get(i);
            if (tier.item() == Items.AIR) {
                continue;
            }
            String text = values
                    ? "+" + Tooltips.formatFE(tier.generation()) + "/t, +"
                    + Tooltips.formatFE(tier.transfer()) + "/t, +"
                    + Tooltips.formatFE(tier.capacity())
                    : "×" + upgrades.count(i);
            lines.add(indented(Tooltips.tierName(tier).append(value(" [" + text + "]"))));
        }

        if (upgrades.glass()) {
            lines.add(indented(Component.translatable("tooltip.solar_panels.glass").withStyle(Tooltips.GLASS)));
        } else if (!ServerConfig.alwaysGenerate()) {
            lines.add(indented(line("no_glass", value(Math.round(ServerConfig.nightMultiplier() * 100)), value(Math.round(ServerConfig.rainMultiplier() * 100)))));
        }

        lines.add(Component.translatable("tooltip.solar_panels." + (values ? "values" : "values_hint"))
                .withStyle(Tooltips.HINT));
    }

    private static MutableComponent indented(Component line) {
        return Component.literal("  ").append(line);
    }

    private static Component line(String key, Object... args) {
        return Component.translatable("tooltip.solar_panels." + key, args).withStyle(Tooltips.LABEL);
    }

    private static Component value(Object value) {
        return Component.literal(String.valueOf(value)).withStyle(Tooltips.VALUE);
    }
}