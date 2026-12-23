package io.github.faran23.solar_panels_new;

import com.mojang.logging.LogUtils;
import io.github.faran23.solar_panels_new.config.ClientConfig;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.upgrade.PanelStats;
import io.github.faran23.solar_panels_new.upgrade.PanelUpgrades;
import io.github.faran23.solar_panels_new.util.Tooltips;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;


@Mod(SolarPanel.MODID)
public class SolarPanel {
    public static final String MODID = "solar_panels";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);

    // components
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PanelUpgrades>> UPGRADES =
            COMPONENTS.registerComponentType("installed_upgrades", builder -> builder
                    .persistent(PanelUpgrades.CODEC)
                    .networkSynchronized(PanelUpgrades.STREAM_CODEC)
            );

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = CREATIVE_MODE_TABS.register("solar_panels", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.solar_panels"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> new ItemStack(Items.DAYLIGHT_DETECTOR))
            .displayItems((parameters, output) -> {
            }).build());

    public SolarPanel(IEventBus modEventBus, ModContainer modContainer) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        COMPONENTS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.SYNCED, ServerConfig.SPEC);
    }
}
