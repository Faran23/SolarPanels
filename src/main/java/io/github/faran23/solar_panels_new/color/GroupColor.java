package io.github.faran23.solar_panels_new.color;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.common.TranslatableEnum;

public enum GroupColor implements TranslatableEnum {
    WHITE(0xFFFFFF),
    ORANGE(0xD8840A),
    MAGENTA(0xFF32FF),
    LIGHT_BLUE(0x57B7FE),
    YELLOW(0xF4DB48),
    LIME(0x49CE4E),
    PINK(0xF58BE3),
    GRAY(0x434343),
    LIGHT_GRAY(0x8C8C8C),
    CYAN(0x27B5B5),
    PURPLE(0x7F2FBA),
    BLUE(0x044B8F),
    BROWN(0x582D02),
    GREEN(0x044D14),
    RED(0xC72525),
    BLACK(0x202020);

    private final int rgb;

    GroupColor(int rgb) {
        this.rgb = rgb;
    }

    public int rgb() {
        return rgb;
    }

    public DyeColor dye() {
        return DyeColor.valueOf(name());
    }

    public static GroupColor fromDye(DyeColor dye) {
        return valueOf(dye.name());
    }

    @Override
    public Component getTranslatedName() {
        int textColor = switch (this) {
            case BLACK, GRAY -> 0xFFFFFF;
            default -> rgb;
        };
        return Component.translatable("color.minecraft." + dye().getName())
                .withStyle(Style.EMPTY.withColor(textColor).withBold(true));
    }
}