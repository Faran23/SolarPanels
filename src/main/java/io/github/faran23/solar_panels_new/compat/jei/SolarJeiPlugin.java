package io.github.faran23.solar_panels_new.compat.jei;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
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
        List<UpgradeCategory.Upgrade> upgrades = new ArrayList<>();
        for (int i = 0; i < ServerConfig.TIERS.size(); i++) {
            if (ServerConfig.TIERS.get(i).item() != Items.AIR) {
                upgrades.add(new UpgradeCategory.Upgrade(i));
            }
        }
        if (ServerConfig.enableGlassUpgrade()) {
            upgrades.add(new UpgradeCategory.Upgrade(-1));
            registration.addIngredientInfo(Items.GLASS_PANE,
                    Component.translatable("jei.solar_panels.info.glass"));
        }
        registration.addRecipes(UpgradeCategory.TYPE, upgrades);

        registration.addIngredientInfo(SolarPanel.SOLAR_PANEL_ITEM.get(),
                Component.translatable("jei.solar_panels.info.panel"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(UpgradeCategory.TYPE, SolarPanel.SOLAR_PANEL_ITEM.get());
    }
}