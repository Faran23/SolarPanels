package io.github.faran23.solar_panels_new.config;

import com.electronwill.nightconfig.core.EnumGetMethod;
import io.github.faran23.solar_panels_new.color.GroupColor;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final String DEFAULT_STRING = " (Default: %s)";

    private static final ModConfigSpec.EnumValue<GroupColor> DEFAULT_COLOR = BUILDER
            .comment("The default color of the solar panel.", java.lang.String.format(DEFAULT_STRING, "Blue"))
            .defineEnum("default_color", GroupColor.BLUE, EnumGetMethod.NAME_IGNORECASE);

    private static final ModConfigSpec.BooleanValue SHOW_PLACEMENT_PREVIEW = BUILDER
            .comment("Show a group outline when placing a panel which will be part of it.", java.lang.String.format(DEFAULT_STRING, true))
            .define("show_placement_preview", true);

    private static final ModConfigSpec.ConfigValue<String> PREVIEW_COLOR = BUILDER
            .comment("The group preview outline color.", java.lang.String.format(DEFAULT_STRING, "#55FFFF"))
            .define("preview_color", "#55FFFF",
                    o -> o instanceof String s && s.matches("#[0-9a-fA-F]{6}"));

    private static final ModConfigSpec.BooleanValue SHOW_DETAILED_TOOLTIPS = BUILDER
            .comment("Show detailed tooltips.", java.lang.String.format(DEFAULT_STRING, true))
            .define("show_detailed_tooltips", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static GroupColor defaultPanelColor() {
        return DEFAULT_COLOR.get();
    }

    public static boolean showPlacementPreview() {
        return SHOW_PLACEMENT_PREVIEW.get();
    }

    public static String previewColor() {
        return PREVIEW_COLOR.get();
    }

    public static boolean showDetailedTooltips() {
        return SHOW_DETAILED_TOOLTIPS.get();
    }
}
