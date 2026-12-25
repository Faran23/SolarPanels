package io.github.faran23.solar_panels_new.datagen;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.color.client.PanelItemTint;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlock;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class ModModels extends ModelProvider {
    public ModModels(PackOutput output) {
        super(output, SolarPanel.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        Block panel = SolarPanel.SOLAR_PANEL.get();

        blockModels.blockStateOutput.accept(MultiPartGenerator.multiPart(panel)
                .with(BlockModelGenerators.condition(SolarPanelBlock.POWERED, true),
                        BlockModelGenerators.plainVariant(model("solar_panel_on")))
                .with(BlockModelGenerators.condition(SolarPanelBlock.POWERED, false),
                        BlockModelGenerators.plainVariant(model("solar_panel_off")))
                .with(BlockModelGenerators.condition(SolarPanelBlock.LENS, true),
                        BlockModelGenerators.plainVariant(model("solar_panel_lens")))
                .with(BlockModelGenerators.condition(SolarPanelBlock.NORTH, false),
                        BlockModelGenerators.plainVariant(model("solar_panel_border")))
                .with(BlockModelGenerators.condition(SolarPanelBlock.SOUTH, false),
                        BlockModelGenerators.plainVariant(model("solar_panel_border")).with(BlockModelGenerators.Y_ROT_180))
                .with(BlockModelGenerators.condition(SolarPanelBlock.WEST, false),
                        BlockModelGenerators.plainVariant(model("solar_panel_border_side")))
                .with(BlockModelGenerators.condition(SolarPanelBlock.EAST, false),
                        BlockModelGenerators.plainVariant(model("solar_panel_border_side")).with(BlockModelGenerators.Y_ROT_180))
        );

        blockModels.registerSimpleTintedItemModel(panel, model("solar_panel_on"), new PanelItemTint());

        for (Item item : List.of(
                SolarPanel.EFFICIENCY_UPGRADE.get(), SolarPanel.CAPACITY_UPGRADE.get(), SolarPanel.CELESTIAL_LENS.get(),
                SolarPanel.GROUP_EFFICIENCY_UPGRADE.get(), SolarPanel.GROUP_CAPACITY_UPGRADE.get(),
                SolarPanel.GROUP_CELESTIAL_LENS.get())) {
            itemModels.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        }
    }

    private static Identifier model(String name) {
        return Identifier.fromNamespaceAndPath(SolarPanel.MODID, "block/" + name);
    }
}