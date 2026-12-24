package io.github.faran23.solar_panels_new.datagen;

import io.github.faran23.solar_panels_new.SolarPanel;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

public class ModRecipes extends RecipeProvider {
    public ModRecipes(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements, SolarPanel.MODID);
    }

    @Override
    protected void buildRecipes() {
        shaped(RecipeCategory.MISC, SolarPanel.SOLAR_PANEL_ITEM.get())
                .pattern("GGG")
                .pattern("LRL")
                .pattern("III")
                .define('G', Items.GLASS_PANE)
                .define('L', Items.LAPIS_LAZULI)
                .define('R', Items.REDSTONE)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_redstone", has(Items.REDSTONE))
                .save(output);

        shaped(RecipeCategory.MISC, SolarPanel.EFFICIENCY_UPGRADE.get())
                .pattern("RGR")
                .pattern("GOG")
                .pattern("RGR")
                .define('R', Items.REDSTONE)
                .define('G', Items.GLOWSTONE_DUST)
                .define('O', Items.GOLD_INGOT)
                .unlockedBy("has_panel", has(SolarPanel.SOLAR_PANEL_ITEM.get()))
                .save(output);

        shaped(RecipeCategory.MISC, SolarPanel.CAPACITY_UPGRADE.get())
                .pattern("ICI")
                .pattern("CBC")
                .pattern("ICI")
                .define('I', Items.IRON_INGOT)
                .define('C', Items.COPPER_INGOT)
                .define('B', Items.REDSTONE_BLOCK)
                .unlockedBy("has_panel", has(SolarPanel.SOLAR_PANEL_ITEM.get()))
                .save(output);

        shaped(RecipeCategory.MISC, SolarPanel.CELESTIAL_LENS.get())
                .pattern("AGA")
                .pattern("GDG")
                .pattern("AGA")
                .define('A', Items.AMETHYST_SHARD)
                .define('G', Items.GLASS)
                .define('D', Items.DIAMOND)
                .unlockedBy("has_panel", has(SolarPanel.SOLAR_PANEL_ITEM.get()))
                .save(output);

        groupUpgrade(SolarPanel.GROUP_EFFICIENCY_UPGRADE.get(), SolarPanel.EFFICIENCY_UPGRADE.get(), Items.DIAMOND_BLOCK);
        groupUpgrade(SolarPanel.GROUP_CAPACITY_UPGRADE.get(), SolarPanel.CAPACITY_UPGRADE.get(), Items.DIAMOND_BLOCK);
        groupUpgrade(SolarPanel.GROUP_CELESTIAL_LENS.get(), SolarPanel.CELESTIAL_LENS.get(), Items.NETHER_STAR);
    }

    private void groupUpgrade(Item result, Item single, Item center) {
        shaped(RecipeCategory.MISC, result)
                .pattern("SSS")
                .pattern("SCS")
                .pattern("SSS")
                .define('S', single)
                .define('C', center)
                .unlockedBy("has_upgrade", has(single))
                .save(output);
    }
}