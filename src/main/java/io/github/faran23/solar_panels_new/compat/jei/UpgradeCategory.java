package io.github.faran23.solar_panels_new.compat.jei;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.upgrade.PanelUpgrades;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class UpgradeCategory implements IRecipeCategory<UpgradeCategory.Upgrade> {

    // A tier of -1 means the glass pane
    public record Upgrade(int tier) {
    }

    public static final IRecipeType<Upgrade> TYPE =
            IRecipeType.create(SolarPanel.MODID, "panel_upgrades", Upgrade.class);

    private static final Identifier ARROW =
            Identifier.fromNamespaceAndPath(SolarPanel.MODID, "textures/gui/jei_arrow.png");
    private static final int WIDTH = 150;
    private static final int HEIGHT = 101;

    private final IDrawable icon;

    public UpgradeCategory(IGuiHelper guiHelper) {
        icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(SolarPanel.SOLAR_PANEL_ITEM.get()));
    }

    @Override
    public IRecipeType<Upgrade> getRecipeType() {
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
    public void setRecipe(IRecipeLayoutBuilder builder, Upgrade upgrade, IFocusGroup focuses) {
        boolean glass = upgrade.tier() < 0;
        Item item = glass ? Items.GLASS_PANE : ServerConfig.TIERS.get(upgrade.tier()).item();
        ItemStack upgraded = new ItemStack(SolarPanel.SOLAR_PANEL_ITEM.get());
        upgraded.set(SolarPanel.UPGRADES.get(),
                glass ? PanelUpgrades.EMPTY.withGlass(true) : PanelUpgrades.EMPTY.with(upgrade.tier()));

        builder.addInputSlot(67, 1).setStandardSlotBackground().add(new ItemStack(item));
//        builder.addInputSlot(87, 1).setStandardSlotBackground().add(new ItemStack(SolarPanel.SOLAR_PANEL_ITEM.get()));
        builder.addOutputSlot(67, 41).setOutputSlotBackground().add(upgraded);
    }

    @Override
    public void draw(Upgrade upgrade, IRecipeSlotsView slots, GuiGraphicsExtractor graphics,
                     double mouseX, double mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, ARROW, 67, 19, 0.0F, 0.0F, 16, 16, 16, 16);
        Font font = Minecraft.getInstance().font;

        if (upgrade.tier() < 0) {
            graphics.fill(0, 65, WIDTH, 79, 0xFF202020);
            Component text = Component.translatable("jei.solar_panels.glass").withStyle(Tooltips.GLASS);
            graphics.centeredText(font, text, WIDTH / 2, 68, 0xFFFFFFFF);
            return;
        }

        ServerConfig.Tier tier = ServerConfig.TIERS.get(upgrade.tier());
        graphics.fill(0, 65, WIDTH, HEIGHT, 0xFF202020);
        graphics.centeredText(font, effect("generation", Tooltips.formatFE(tier.generation()) + "/t"), WIDTH / 2, 68, 0xFFFFFFFF);
        graphics.centeredText(font, effect("transfer", Tooltips.formatFE(tier.transfer()) + "/t"), WIDTH / 2, 79, 0xFFFFFFFF);
        graphics.centeredText(font, effect("capacity", Tooltips.formatFE(tier.capacity())), WIDTH / 2, 90, 0xFFFFFFFF);
    }

    private static Component effect(String key, String amount) {
        return Component.translatable("tooltip.solar_panels.effect." + key,
                Component.literal(amount).withStyle(Tooltips.VALUE)).withStyle(Tooltips.LABEL);
    }
}