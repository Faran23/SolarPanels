package io.github.faran23.solar_panels_new.config;

import io.github.faran23.solar_panels_new.color.GroupColor;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.BooleanValue SHOW_PLACEMENT_PREVIEW = BUILDER
            .comment("Show a group outline when placing a panel which will be part of it")
            .define("showPlacementPreview", true);

    private static final ModConfigSpec.ConfigValue<String> PREVIEW_COLOR = BUILDER
            .comment("The group preview outline color")
            .define("previewColor", "#55FFFF",
                    o -> o instanceof String s && s.matches("#[0-9a-fA-F]{6}"));

    private static final ModConfigSpec.BooleanValue SHOW_DETAILED_TOOLTIPS = BUILDER
            .comment("Show detailed tooltips")
            .define("showDetailedTooltips", true);

    private static final ModConfigSpec.EnumValue<GroupColor> DEFAULT_PANEL_COLOR = BUILDER
            .comment("Color of undyed panels")
            .defineEnum("defaultPanelColor", GroupColor.BLUE);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean showPlacementPreview() {
        return SHOW_PLACEMENT_PREVIEW.get();
    }
    public static String previewColor() {
        return PREVIEW_COLOR.get();
    }
    public static boolean showDetailedTooltips() {
        return SHOW_DETAILED_TOOLTIPS.get();
    }
    public static GroupColor defaultPanelColor() {
        return DEFAULT_PANEL_COLOR.get();
    }
}
