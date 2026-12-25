package io.github.faran23.solar_panels_new.util;

import io.github.faran23.solar_panels_new.config.ServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public class Tooltips {
    public static final Style TITLE = Style.EMPTY.withColor(ChatFormatting.GOLD);
    public static final Style LABEL = Style.EMPTY.withColor(ChatFormatting.GRAY);
    public static final Style VALUE =  Style.EMPTY.withColor(ChatFormatting.WHITE);
    public static final Style GLASS = Style.EMPTY.withColor(ChatFormatting.AQUA);
    public static final Style HINT =  Style.EMPTY.withColor(ChatFormatting.DARK_GRAY);

    private static final int BAR_LENGTH = 40;

    public static String formatFE(long fe) {
        if (fe <= 100_000) {
            return String.format(Locale.US, "%,d FE", fe);
        }
        if (fe < 1_000_000) {
            return shorten(fe, 1_000, "k");
        }
        return shorten(fe, 1_000_000, "M");
    }

    public static Component shiftHint() {
        return Component.translatable("tooltip.solar_panels.shift").withStyle(HINT);
    }

    private static String shorten(long fe, long unit, String suffix) {
        long tenths = fe / (unit / 10);
        long whole = tenths / 10;
        long fraction = tenths % 10;
        String decimal = fraction == 0 ? "" : "." + fraction;
        return String.format(Locale.US, "%,d%s%s FE", whole, decimal, suffix);
    }

    public static Component bar(long energy, long capacity) {
        int filled = capacity > 0 ? (int) (energy * BAR_LENGTH / capacity) : 0;
        filled = Math.min(filled, BAR_LENGTH);
        return Component.literal("|".repeat(filled)).withStyle(ChatFormatting.GREEN)
                .append(Component.literal("|".repeat(BAR_LENGTH - filled)).withStyle(HINT));
    }

    public static MutableComponent tierName(ServerConfig.Tier tier) {
        return new ItemStack(tier.item()).getHoverName().copy().withColor(tier.color());
    }
}
