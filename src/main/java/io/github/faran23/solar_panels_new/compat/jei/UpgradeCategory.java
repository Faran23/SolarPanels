package io.github.faran23.solar_panels_new.compat.jei;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.upgrade.PanelUpgrades;
import io.github.faran23.solar_panels_new.upgrade.UpgradeItem;
import io.github.faran23.solar_panels_new.util.Tooltips;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class UpgradeCategory implements IRecipeCategory<UpgradeItem> {
    public static final IRecipeType<UpgradeItem> TYPE =
            IRecipeType.create(SolarPanel.MODID, "panel_upgrades", UpgradeItem.class);

    private static final Identifier ARROW =
            Identifier.fromNamespaceAndPath(SolarPanel.MODID, "textures/gui/jei_arrow.png");
    private static final int WIDTH = 150;
    private static final int HEIGHT = 90;

    private final IDrawable icon;

    public UpgradeCategory(IGuiHelper guiHelper) {
        icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(SolarPanel.SOLAR_PANEL_ITEM.get()));
    }

    @Override
    public IRecipeType<UpgradeItem> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.solar_panels.panel_upgrades");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, UpgradeItem upgrade, IFocusGroup focuses) {
        ItemStack upgraded = new ItemStack(SolarPanel.SOLAR_PANEL_ITEM.get());
        upgraded.set(SolarPanel.UPGRADES.get(),
                PanelUpgrades.EMPTY.with(upgrade.upgradeType(), upgrade.upgradesGroup()));

        builder.addInputSlot(47, 1).setStandardSlotBackground().add(new ItemStack(upgrade));
        builder.addInputSlot(87, 1).setStandardSlotBackground().add(new ItemStack(SolarPanel.SOLAR_PANEL_ITEM.get()));
        builder.addOutputSlot(67, 41).setOutputSlotBackground().add(upgraded);
    }

    @Override
    public void draw(UpgradeItem upgrade, IRecipeSlotsView slots, GuiGraphicsExtractor graphics,
                     double mouseX, double mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, ARROW, 67, 19, 0.0F, 0.0F, 16, 16, 16, 16);

        Font font = Minecraft.getInstance().font;
        graphics.fill(0, 65, WIDTH, upgrade.upgradesGroup() ? HEIGHT : 79, 0xFF202020);
        graphics.centeredText(font, upgrade.upgradeType().effectText(), WIDTH / 2, 68, 0xFFFFFFFF);
        if (upgrade.upgradesGroup()) {
            Component group = Component.translatable("tooltip.solar_panels.effect.group").withStyle(Tooltips.TITLE);
            graphics.centeredText(font, group, WIDTH / 2, 79, 0xFFFFFFFF);
        }
    }
}