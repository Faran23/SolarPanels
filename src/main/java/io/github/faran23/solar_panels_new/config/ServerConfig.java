package io.github.faran23.solar_panels_new.config;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final int MAX_RGB = 0xFFFFFF;
    private static final String DEFAULT_STRING = " (Default: %s)";

    // initial values
    private static final ModConfigSpec.IntValue INITIAL_GENERATION_RATE = BUILDER
            .comment("The initial FE/t energy generation rate of the solar panel.")
            .defineInRange("initial_generation_rate", 20, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue INITIAL_TRANSFER_RATE = BUILDER
            .comment("The initial FE/t max energy transfer rate of the solar panel.")
            .defineInRange("initial_transfer_rate", 40, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue INITIAL_CAPACITY = BUILDER
            .comment("The initial FE energy capacity of the solar panel.")
            .defineInRange("initial_capacity", 10_000, 0, Integer.MAX_VALUE);

    // max values
    private static final ModConfigSpec.IntValue MAX_GENERATION_RATE = BUILDER
            .comment("The maximum FE/t energy generation rate that the solar panel can be upgraded to.")
            .defineInRange("max_generation_rate", Integer.MAX_VALUE, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue MAX_TRANSFER_RATE = BUILDER
            .comment("The maximum FE/t max energy transfer rate that the solar panel can be upgraded to.")
            .defineInRange("max_transfer_rate", Integer.MAX_VALUE, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue MAX_CAPACITY = BUILDER
            .comment("The maximum FE energy capacity that the solar panel can be upgraded to.")
            .defineInRange("max_capacity", Integer.MAX_VALUE, 0, Integer.MAX_VALUE);

    // misc settings
    public static final ModConfigSpec.BooleanValue ALWAYS_GENERATE = BUILDER
            .comment("Whether the solar panel should always generate energy even when covered or during rain & night time. Ignores other multipliers in config when enabled.",
                    java.lang.String.format(DEFAULT_STRING, false))
            .define("always_generate", false);

    private static final ModConfigSpec.DoubleValue RAIN_MULTIPLIER = BUILDER
            .comment("Generation multiplier in rain or thunder.")
            .defineInRange("rain_multiplier", 0.5, 0.0, 1.0);

    private static final ModConfigSpec.DoubleValue NIGHT_MULTIPLIER = BUILDER
            .comment("Generation multiplier at night.")
            .defineInRange("night_multiplier", 0.0, 0.0, 1.0);

    private static final ModConfigSpec.BooleanValue ENABLE_GLASS_UPGRADE = BUILDER
            .comment("Whether a glass pane can be applied: full output at night, in rain and when covered.",
                    String.format(DEFAULT_STRING, true))
            .define("enable_glass_upgrade", true);

    private static final ModConfigSpec.IntValue MAX_GROUP_SIZE = BUILDER
            .comment("Largest number of panels in one group.")
            .defineInRange("max_group_size", 64, 1, 1024);

    // upgrade tiers
    public static final List<Tier> TIERS = List.of(
            new Tier("tier1", "gold_ingot", 20, 40, 10_000, "tooltip_color", 16766720),
            new Tier("tier2", "diamond", 200, 400, 100_000, "color", 55255),
            new Tier("tier3", "netherite_ingot", 1_000, 2_000, 1_000_000, "color", 0x8A7D9C),
            new Tier("tier4", "nether_star", 10_000, 20_000, 100_000_000, "color", 14142935));


    public static final ModConfigSpec SPEC = BUILDER.build();

    public static class Tier {
        private final ModConfigSpec.ConfigValue<String> item;
        private final ModConfigSpec.IntValue generation;
        private final ModConfigSpec.IntValue transfer;
        private final ModConfigSpec.IntValue capacity;
        private final ModConfigSpec.IntValue color;

        private Tier(String name, String itemName, int generation, int transfer, int capacity,
                     String colorKey, int color) {
            this.item = BUILDER.worldRestart()
                    .comment("The item that represents the upgrade.", String.format(DEFAULT_STRING, itemName))
                    .define(name + ".upgrade_item", "minecraft:" + itemName, ServerConfig::isItem);
            this.generation = BUILDER.worldRestart()
                    .comment("How much FE/t to increase the solar panel's energy generation rate by when the upgrade is applied.")
                    .defineInRange(name + ".gen_increase", generation, 0, Integer.MAX_VALUE);
            this.transfer = BUILDER.worldRestart()
                    .comment("How much FE/t to increase the solar panel's max energy transfer rate by when the upgrade is applied.")
                    .defineInRange(name + ".transfer_increase", transfer, 0, Integer.MAX_VALUE);
            this.capacity = BUILDER.worldRestart()
                    .comment("How much FE to increase the solar panel's capacity by when the upgrade is applied.")
                    .defineInRange(name + ".capacity_increase", capacity, 0, Integer.MAX_VALUE);
            this.color = BUILDER.worldRestart()
                    .comment("RGB Color of the upgrade tooltip.")
                    .defineInRange(name + "." + colorKey, color, 0, MAX_RGB);
        }

        // Air if the id matches no item
        public Item item() {
            return BuiltInRegistries.ITEM.getOptional(Identifier.parse(item.get())).orElse(Items.AIR);
        }

        public int generation() {
            return generation.get();
        }

        public int transfer() {
            return transfer.get();
        }

        public int capacity() {
            return capacity.get();
        }

        public int color() {
            return color.get();
        }

    }

    private static boolean isItem(Object value) {
        if (!(value instanceof String name)) {
            return false;
        }
        Identifier id = Identifier.tryParse(name);
        return id != null && BuiltInRegistries.ITEM.containsKey(id);
    }

    // Index of the tier that uses this item, or -1
    public static int tierOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < TIERS.size(); i++) {
            if (stack.is(TIERS.get(i).item())) {
                return i;
            }
        }
        return -1;
    }

    public static boolean alwaysGenerate() {
        return ALWAYS_GENERATE.get();
    }

    public static int baseGeneration() {
        return INITIAL_GENERATION_RATE.get();
    }

    public static int baseTransfer() {
        return INITIAL_TRANSFER_RATE.get();
    }

    public static int baseCapacity() {
        return INITIAL_CAPACITY.get();
    }

    public static int maxGeneration() {
        return MAX_GENERATION_RATE.get();
    }

    public static int maxTransfer() {
        return MAX_TRANSFER_RATE.get();
    }

    public static int maxCapacity() {
        return MAX_CAPACITY.get();
    }

    public static double rainMultiplier() {
        return RAIN_MULTIPLIER.get();
    }

    public static double nightMultiplier() {
        return NIGHT_MULTIPLIER.get();
    }

    public static boolean enableGlassUpgrade() {
        return ENABLE_GLASS_UPGRADE.get();
    }

    public static int maxGroupSize() {
        return MAX_GROUP_SIZE.get();
    }
}