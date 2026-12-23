package io.github.faran23.solar_panels_new.datagen;

import io.github.faran23.solar_panels_new.SolarPanel;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.Set;

public class ModBlockLoot extends BlockLootSubProvider {
    public ModBlockLoot(LootTableSubProvider.Context context) {
        super(Set.of(), FeatureFlags.DEFAULT_FLAGS, context);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return SolarPanel.BLOCKS.getEntries().stream().map(entry -> (Block) entry.value()).toList();
    }

    @Override
    protected void generate() {
    }
}