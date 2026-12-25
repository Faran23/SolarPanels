package io.github.faran23.solar_panels_new.panel;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.group.PanelGroup;
import io.github.faran23.solar_panels_new.group.PanelGroups;
import io.github.faran23.solar_panels_new.upgrade.PanelStats;
import io.github.faran23.solar_panels_new.upgrade.PanelUpgrades;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class SolarPanelBlockEntity extends BlockEntity {

    private DyeColor color;
    private PanelGroup group;
    private long generatedTime = -1;
    private int energy;
    private PanelUpgrades upgrades = PanelUpgrades.EMPTY;

    private final Map<Direction, BlockCapabilityCache<EnergyHandler, Direction>> neighbors = new EnumMap<>(Direction.class);

    // Remembers the energy so that a cancelled transfer can restore it
    private final SnapshotJournal<Integer> journal = new SnapshotJournal<>() {
        @Override
        protected Integer createSnapshot() {
            return energy;
        }

        @Override
        protected void revertToSnapshot(Integer snapshot) {
            setEnergy(snapshot);
        }
    };

    public enum Status { GENERATING, NIGHT, RAIN, NO_SKY, FULL }

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(SolarPanel.SOLAR_PANEL_BE.get(), pos, state);
    }

    public void tickServer() {
        BlockState state = SolarPanelBlock.connect(level, worldPosition, getBlockState())
                .setValue(SolarPanelBlock.POWERED, factor() > 0)
                .setValue(SolarPanelBlock.GLASS, upgrades.glass());
        if (state != getBlockState()) {
            level.setBlockAndUpdate(worldPosition, state);
        }

        long time = level.getGameTime();
        if (generatedTime != time) {
            getGroup().generate(time);
        }

        if (level instanceof ServerLevel serverLevel) {
            pushEnergy(serverLevel);
        }
    }

    private boolean isNight() {
        float degrees = level.environmentAttributes().getValue(EnvironmentAttributes.SUN_ANGLE, worldPosition);
        return Mth.cos(degrees * Mth.DEG_TO_RAD) <= 0;
    }

    private boolean blocked() {
        if (ServerConfig.alwaysGenerate()) {
            return false;
        }
        if (!level.dimensionType().hasSkyLight() || level.dimensionType().hasFixedTime()) {
            return true;
        }
        return !upgrades.glass() && !level.canSeeSky(worldPosition.above());
    }

    private double factor() {
        if (blocked()) {
            return 0;
        }
        if (ServerConfig.alwaysGenerate() || upgrades.glass()) {
            return 1;
        }
        double factor = 1;
        if (isNight()) {
            factor = ServerConfig.nightMultiplier();
        }
        if (level.isRaining()) {
            factor = Math.min(factor, ServerConfig.rainMultiplier());
        }
        return factor;
    }

    public Status status() {
        if (blocked()) {
            return Status.NO_SKY;
        }
        if (energy >= getCapacity()) {
            return Status.FULL;
        }
        double factor = factor();
        if (factor >= 1) {
            return Status.GENERATING;
        }
        if (isNight() && (factor == 0 || !level.isRaining())) {
            return Status.NIGHT;
        }
        return Status.RAIN;
    }

    public PanelStats stats() {
        return PanelStats.of(upgrades);
    }

    public int currentOutput() {
        return (int) Math.floor(stats().generation() * factor());
    }

    public int getCapacity() {
        return stats().capacity();
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int value) {
        energy = Math.clamp(value, 0, getCapacity());
        setChanged();
    }

    public PanelUpgrades getUpgrades() {
        return upgrades;
    }

    public void setUpgrades(PanelUpgrades value) {
        upgrades = value;
        energy = Math.min(energy, getCapacity());
        setChanged();
        if (level != null && getBlockState().getValue(SolarPanelBlock.GLASS) != value.glass()) {
            level.setBlockAndUpdate(worldPosition, getBlockState().setValue(SolarPanelBlock.GLASS, value.glass()));
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("energy", energy);
        output.store("upgrades", PanelUpgrades.CODEC, upgrades);
        if (color != null) {
            output.store("group_color", DyeColor.CODEC, color);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        DyeColor before = color;
        if (input.getInt("Gen").isPresent()) {
            loadOldPanel(input);
        } else {
            energy = input.getIntOr("energy", 0);
            upgrades = input.read("upgrades", PanelUpgrades.CODEC).orElse(PanelUpgrades.EMPTY);

            color = input.read("group_color", DyeColor.CODEC)
                    .orElse(fromOldColor(input.getStringOr("old_color", "")));
        }

        if (color != before && level != null && level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // Old mod compat
    private void loadOldPanel(ValueInput input) {
        upgrades = new PanelUpgrades(List.of(), false,
                Math.max(0, input.getIntOr("Gen", 20) - 20),
                Math.max(0, input.getIntOr("Transfer", 40) - 40),
                Math.max(0, input.getIntOr("Capacity", 10000) - 10000));
        energy = Math.clamp(input.getIntOr("Energy", 0), 0, getCapacity());
        color = fromOldColor(input.getStringOr("Color", ""));
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        upgrades = components.getOrDefault(SolarPanel.UPGRADES.get(), upgrades);
        energy = Math.min(components.getOrDefault(SolarPanel.STORED_ENERGY.get(), energy), getCapacity());
        color = components.getOrDefault(SolarPanel.GROUP_COLOR.get(), color);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        // Skip empty values so that unused panels still stack
        if (!upgrades.equals(PanelUpgrades.EMPTY)) {
            builder.set(SolarPanel.UPGRADES.get(), upgrades);
        }
        if (energy > 0) {
            builder.set(SolarPanel.STORED_ENERGY.get(), energy);
        }
        if (color != null) {
            builder.set(SolarPanel.GROUP_COLOR.get(), color);
        }
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        output.discard("upgrades");
        output.discard("energy");
        output.discard("group_color");
    }

    private final EnergyHandler energyHandler = new PanelEnergyHandler(this);

    public EnergyHandler getEnergyHandler() {
        return energyHandler;
    }

    public int takeOutput(long time) {
        if (generatedTime == time) {
            return 0;
        }
        generatedTime = time;
        return currentOutput();
    }

    public void setEnergy(int value, TransactionContext transaction) {
        if (value == energy) {
            return;
        }
        if (transaction != null) {
            journal.updateSnapshots(transaction);
        }
        setEnergy(value);
    }

    public PanelGroup getGroup() {
        return group != null ? group : PanelGroups.groupAt(level, worldPosition);
    }

    public void setGroup(PanelGroup value) {
        group = value;
    }

    private void invalidateGroup() {
        if (group != null) {
            group.invalidate();
        }
    }

    // Also runs when a chunk loads
    @Override
    public void onLoad() {
        super.onLoad();
        invalidateGroup();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = worldPosition.relative(direction);
            if (level.isLoaded(neighbor) && level.getBlockEntity(neighbor) instanceof SolarPanelBlockEntity panel) {
                panel.invalidateGroup();
            }
        }
    }

    // Runs on breaking and on chunk unload
    @Override
    public void setRemoved() {
        super.setRemoved();
        invalidateGroup();
    }

    private void pushEnergy(ServerLevel serverLevel) {
        for (Direction direction : Direction.values()) {
            EnergyHandler target = neighbor(serverLevel, direction).getCapability();
            // skip neighbor panels
            if (target != null && !(target instanceof PanelEnergyHandler)) {
                EnergyHandlerUtil.move(energyHandler, target, Integer.MAX_VALUE, null);
            }
        }
    }

    private BlockCapabilityCache<EnergyHandler, Direction> neighbor(ServerLevel serverLevel, Direction direction) {
        return neighbors.computeIfAbsent(direction, side -> BlockCapabilityCache.create(
                Capabilities.Energy.BLOCK, serverLevel, worldPosition.relative(side), side.getOpposite(),
                () -> !isRemoved(), () -> {}));
    }

    public DyeColor getColor() {
        return color;
    }

    private static DyeColor fromOldColor(String name) {
        return name.equals("blue") ? null : DyeColor.byName(name, null);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public boolean setColor(DyeColor value) {
        if (color == value) {
            return false;
        }
        color = value;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        return true;
    }
}