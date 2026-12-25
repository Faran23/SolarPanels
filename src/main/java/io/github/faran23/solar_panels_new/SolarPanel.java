package io.github.faran23.solar_panels_new;

import com.mojang.serialization.Codec;
import io.github.faran23.solar_panels_new.color.PanelColors;
import io.github.faran23.solar_panels_new.compat.top.SolarTopPlugin;
import io.github.faran23.solar_panels_new.config.ClientConfig;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlock;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import io.github.faran23.solar_panels_new.upgrade.PanelUpgrades;
import io.github.faran23.solar_panels_new.upgrade.UpgradeItem;
import io.github.faran23.solar_panels_new.upgrade.UpgradeType;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;


@Mod(SolarPanel.MODID)
public class SolarPanel {
    public static final String MODID = "solar_panels";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);

    // blocks
    public static final DeferredBlock<SolarPanelBlock> SOLAR_PANEL = BLOCKS.registerBlock(
            "solar_panel",
            SolarPanelBlock::new,
            properties -> properties
                    .strength(2.0F, 3_600_000.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.IMMOVEABLE)
                    .lightLevel(state -> state.getValue(SolarPanelBlock.POWERED) ? 15 : 0));

    public static final DeferredItem<BlockItem> SOLAR_PANEL_ITEM = ITEMS.registerSimpleBlockItem(
            "solar_panel",
            SOLAR_PANEL,
            properties -> properties.fireResistant());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarPanelBlockEntity>> SOLAR_PANEL_BE =
            BLOCK_ENTITIES.register("solar_panel",
                    () -> new BlockEntityType<>(SolarPanelBlockEntity::new, SOLAR_PANEL.get()));

    // items
    // upgrades
    public static final DeferredItem<UpgradeItem> EFFICIENCY_UPGRADE = upgrade("efficiency_upgrade", UpgradeType.EFFICIENCY, false);
    public static final DeferredItem<UpgradeItem> CAPACITY_UPGRADE = upgrade("capacity_upgrade", UpgradeType.CAPACITY, false);
    public static final DeferredItem<UpgradeItem> CELESTIAL_LENS = upgrade("celestial_lens", UpgradeType.LENS, false);
    public static final DeferredItem<UpgradeItem> GROUP_EFFICIENCY_UPGRADE = upgrade("group_efficiency_upgrade", UpgradeType.EFFICIENCY, true);
    public static final DeferredItem<UpgradeItem> GROUP_CAPACITY_UPGRADE = upgrade("group_capacity_upgrade", UpgradeType.CAPACITY, true);
    public static final DeferredItem<UpgradeItem> GROUP_CELESTIAL_LENS = upgrade("group_celestial_lens", UpgradeType.LENS, true);

    private static DeferredItem<UpgradeItem> upgrade(String name, UpgradeType type, boolean group) {
        return ITEMS.registerItem(name, properties -> new UpgradeItem(properties, type, group));
    }
    
    // components
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PanelUpgrades>> UPGRADES =
            COMPONENTS.registerComponentType("installed_upgrades", builder -> builder
                    .persistent(PanelUpgrades.CODEC)
                    .networkSynchronized(PanelUpgrades.STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_ENERGY =
            COMPONENTS.registerComponentType("stored_energy", builder -> builder
                    .persistent(Codec.intRange(0, Integer.MAX_VALUE))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DyeColor>> GROUP_COLOR =
            COMPONENTS.registerComponentType("group_color", builder -> builder
                    .persistent(DyeColor.CODEC)
                    .networkSynchronized(DyeColor.STREAM_CODEC));

    // creative
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = CREATIVE_MODE_TABS.register("solar_panels", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.solar_panels"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> new ItemStack(SOLAR_PANEL_ITEM.get()))
            .displayItems((parameters, output) -> {
                output.accept(SOLAR_PANEL_ITEM.get());
                output.accept(EFFICIENCY_UPGRADE.get());
                output.accept(CAPACITY_UPGRADE.get());
                output.accept(CELESTIAL_LENS.get());
                output.accept(GROUP_EFFICIENCY_UPGRADE.get());
                output.accept(GROUP_CAPACITY_UPGRADE.get());
                output.accept(GROUP_CELESTIAL_LENS.get());
            }).build());

    public SolarPanel(IEventBus modEventBus, ModContainer modContainer) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        COMPONENTS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.SYNCED, ServerConfig.SPEC);

        modEventBus.addListener((RegisterCapabilitiesEvent event) ->
                event.registerBlockEntity(Capabilities.Energy.BLOCK, SOLAR_PANEL_BE.get(),
                        (panel, side) -> panel.getEnergyHandler()));

        NeoForge.EVENT_BUS.addListener(PanelColors::onUseItemOnBlock);

        // TOP
        modEventBus.addListener((InterModEnqueueEvent event) -> {
            if (ModList.get().isLoaded("theoneprobe")) {
                InterModComms.sendTo("theoneprobe", "getTheOneProbe", SolarTopPlugin::new);
            }
        });

    }
}
