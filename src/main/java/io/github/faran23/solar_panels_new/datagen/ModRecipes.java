package io.github.faran23.solar_panels_new.datagen;

import io.github.faran23.solar_panels_new.SolarPanel;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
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
    }
}