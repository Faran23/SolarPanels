package io.github.faran23.solar_panels_new.compat.jei;

import io.github.faran23.solar_panels_new.SolarPanel;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

@JeiPlugin
public class SolarJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(SolarPanel.MODID, "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new UpgradeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(UpgradeCategory.TYPE, List.of(
                SolarPanel.EFFICIENCY_UPGRADE.get(),
                SolarPanel.CAPACITY_UPGRADE.get(),
                SolarPanel.CELESTIAL_LENS.get(),
                SolarPanel.GROUP_EFFICIENCY_UPGRADE.get(),
                SolarPanel.GROUP_CAPACITY_UPGRADE.get(),
                SolarPanel.GROUP_CELESTIAL_LENS.get()));

        registration.addIngredientInfo(SolarPanel.SOLAR_PANEL_ITEM.get(),
                Component.translatable("jei.solar_panels.info.panel"));
        registration.addIngredientInfo(SolarPanel.CELESTIAL_LENS.get(),
                Component.translatable("jei.solar_panels.info.lens"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(UpgradeCategory.TYPE, SolarPanel.SOLAR_PANEL_ITEM.get());
    }
}