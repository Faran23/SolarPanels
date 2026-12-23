package io.github.faran23.solar_panels_new.datagen;


import io.github.faran23.solar_panels_new.SolarPanel;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = SolarPanel.MODID, value = Dist.CLIENT)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        event.createProvider(ModLangProvider::new);
        event.createProvider(ModModels::new);
        event.createProvider(ModBlockTags::new);
    }

    @SubscribeEvent
    public static void gatherEntries(GatherDataRegistryEntriesEvent event) {
        event.recipe(ModRecipes::new);
        event.lootTable(new LootTableProvider.SubProviderEntry(ModBlockLoot::new, LootContextParamSets.BLOCK));
    }
}
