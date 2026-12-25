package io.github.faran23.solar_panels_new.upgrade.client;

import io.github.faran23.solar_panels_new.config.ClientConfig;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.upgrade.UpgradeItem;
import io.github.faran23.solar_panels_new.util.Tooltips;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

public class UpgradeTooltip {
    public static void onTooltip(ItemTooltipEvent event) {
        // Server settings only exist once a world is loading
        if (!(event.getItemStack().getItem() instanceof UpgradeItem upgrade) || !ServerConfig.SPEC.isLoaded()) {
            return;
        }

        List<Component> lines = new ArrayList<>();
        lines.add(upgrade.upgradeType().effectText());
        if (upgrade.upgradesGroup()) {
            lines.add(Component.translatable("tooltip.solar_panels.effect.group").withStyle(Tooltips.TITLE));
        }

        if (ClientConfig.showDetailedTooltips()) {
            if (Minecraft.getInstance().hasShiftDown()) {
                lines.add(hint("use"));
                if (upgrade.upgradesGroup()) {
                    lines.add(hint("use.permanent"));
                } else {
                    lines.add(hint("use.spread"));
                    lines.add(hint("use.remove"));
                }
            } else {
                lines.add(Tooltips.shiftHint());
            }
        }

        event.getToolTip().addAll(1, lines);
    }

    private static Component hint(String key) {
        return Component.translatable("tooltip.solar_panels." + key).withStyle(Tooltips.HINT);
    }
}