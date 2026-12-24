package io.github.faran23.solar_panels_new.panel;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.group.PanelGroup;
import io.github.faran23.solar_panels_new.group.PanelGroups;
import io.github.faran23.solar_panels_new.upgrade.PanelStats;
import io.github.faran23.solar_panels_new.upgrade.PanelUpgrades;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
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
import java.util.Map;

public class SolarPanelBlockEntity extends BlockEntity {
    private String oldColor = "";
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
                .setValue(SolarPanelBlock.LENS, upgrades.lens());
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

    private boolean hasSky() {
        return level.dimensionType().hasSkyLight()
                && !level.dimensionType().hasFixedTime()
                && level.canSeeSky(worldPosition.above());
    }

    private boolean isNight() {
        float degrees = level.environmentAttributes().getValue(EnvironmentAttributes.SUN_ANGLE, worldPosition);
        return Mth.cos(degrees * Mth.DEG_TO_RAD) <= 0;
    }

    private double factor() {
        if (!hasSky()) {
            return 0;
        }
        if (upgrades.lens()) {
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
        if (!hasSky()) {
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

    public int fullSunOutput() {
        return PanelStats.fullSunOutput(upgrades);
    }

    public int currentOutput() {
        return (int) Math.floor(fullSunOutput() * factor());
    }

    public int getCapacity() {
        return PanelStats.capacity(upgrades);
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
        if (level != null && getBlockState().getValue(SolarPanelBlock.LENS) != value.lens()) {
            level.setBlockAndUpdate(worldPosition, getBlockState().setValue(SolarPanelBlock.LENS, value.lens()));
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("energy", energy);
        output.store("upgrades", PanelUpgrades.CODEC, upgrades);
        if (!oldColor.isEmpty()) {
            output.putString("old_color", oldColor);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        if (input.getInt("Gen").isPresent()) {
            loadOldPanel(input);
            return;
        }
        energy = input.getIntOr("energy", 0);
        upgrades = input.read("upgrades", PanelUpgrades.CODEC).orElse(PanelUpgrades.EMPTY);
        oldColor = input.getStringOr("old_color", "");
    }

    // Old mod compat
    private void loadOldPanel(ValueInput input) {
        int efficiency = Math.max(0, (input.getIntOr("Gen", 20) - 20) / 20);
        int capacity = Math.max(0, (input.getIntOr("Capacity", 10000) - 10000) / 10000);
        upgrades = new PanelUpgrades(efficiency, capacity, false);
        energy = Math.clamp(input.getIntOr("Energy", 0), 0, getCapacity());
        oldColor = input.getStringOr("Color", "");
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        upgrades = components.getOrDefault(SolarPanel.UPGRADES.get(), PanelUpgrades.EMPTY);
        energy = Math.min(components.getOrDefault(SolarPanel.STORED_ENERGY.get(), 0), getCapacity());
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
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        output.discard("upgrades");
        output.discard("energy");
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
        int limit = (int) Math.min(Math.max(ServerConfig.baseOutput(), 2L * fullSunOutput()), Integer.MAX_VALUE);

        for (Direction direction : Direction.values()) {
            EnergyHandler target = neighbor(serverLevel, direction).getCapability();
            // Other panels are skipped
            if (target != null && !(target instanceof PanelEnergyHandler)) {
                EnergyHandlerUtil.move(energyHandler, target, limit, null);
            }
        }
    }

    private BlockCapabilityCache<EnergyHandler, Direction> neighbor(ServerLevel serverLevel, Direction direction) {
        return neighbors.computeIfAbsent(direction, side -> BlockCapabilityCache.create(
                Capabilities.Energy.BLOCK, serverLevel, worldPosition.relative(side), side.getOpposite(),
                () -> !isRemoved(), () -> {}));
    }
}