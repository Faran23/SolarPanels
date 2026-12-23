package io.github.faran23.solar_panels_new.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.IntValue BASE_GENERATION = BUILDER
            .comment("Base generation of a Solar Panel (FE/tick)")
            .defineInRange("baseGeneration", 20, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue EFFICIENCY_PER_UPGRADE = BUILDER
            .comment("Extra FE per tick for each efficiency upgrade")
            .defineInRange("efficiencyPerUpgrade", 20, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue BASE_CAPACITY = BUILDER
            .comment("Base FE capacity of a Solar Panel")
            .defineInRange("baseCapacity", 10000, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue CAPACITY_PER_UPGRADE = BUILDER
            .comment("Extra FE for each capacity upgrade")
            .defineInRange("capacityPerUpgrade", 10000, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue BASE_OUTPUT = BUILDER
            .comment("Base transfer rate output for a Solar Panel (FE/tick)")
            .defineInRange("baseOutput", 1000, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue MAX_EFFICIENCY_UPGRADES = BUILDER
            .comment("Efficiency upgrade limit per panel. 0 means no limit")
            .defineInRange("maxEfficiencyUpgrades", 0, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue MAX_CAPACITY_UPGRADES = BUILDER
            .comment("Capacity upgrade limit per panel. 0 means no limit")
            .defineInRange("maxCapacityUpgrades", 0, 0, Integer.MAX_VALUE);

    private static final ModConfigSpec.DoubleValue RAIN_MULTIPLIER = BUILDER
            .comment("Generation multiplier in rain or thunder")
            .defineInRange("rainMultiplier", 0.5, 0.0, 1.0);

    private static final ModConfigSpec.DoubleValue NIGHT_MULTIPLIER = BUILDER
            .comment("Generation multiplier at night")
            .defineInRange("nightMultiplier", 0.0, 0.0, 1.0);

    private static final ModConfigSpec.BooleanValue ENABLE_CELESTIAL_LENS = BUILDER
            .comment("Whether Celestial Lenses can be applied")
            .define("enableCelestialLens", true);

    private static final ModConfigSpec.BooleanValue ENABLE_GROUP_UPGRADES = BUILDER
            .comment("Whether group upgrade items work")
            .define("enableGroupUpgrades", true);

    private static final ModConfigSpec.IntValue MAX_GROUP_SIZE = BUILDER
            .comment("Largest number of panels in one group")
            .defineInRange("maxGroupSize", 64, 1, 1024);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static int baseGeneration() {
        return BASE_GENERATION.get();
    }

    public static int efficiencyPerUpgrade() {
        return EFFICIENCY_PER_UPGRADE.get();
    }

    public static int baseCapacity() {
        return BASE_CAPACITY.get();
    }

    public static int capacityPerUpgrade() {
        return CAPACITY_PER_UPGRADE.get();
    }

    public static int baseOutput() {
        return BASE_OUTPUT.get();
    }

    public static int maxEfficiencyUpgrades() {
        return MAX_EFFICIENCY_UPGRADES.get();
    }

    public static int maxCapacityUpgrades() {
        return MAX_CAPACITY_UPGRADES.get();
    }

    public static double rainMultiplier() {
        return RAIN_MULTIPLIER.get();
    }

    public static double nightMultiplier() {
        return NIGHT_MULTIPLIER.get();
    }

    public static boolean enableCelestialLens() {
        return ENABLE_CELESTIAL_LENS.get();
    }

    public static boolean enableGroupUpgrades() {
        return ENABLE_GROUP_UPGRADES.get();
    }

    public static int maxGroupSize() {
        return MAX_GROUP_SIZE.get();
    }
}
