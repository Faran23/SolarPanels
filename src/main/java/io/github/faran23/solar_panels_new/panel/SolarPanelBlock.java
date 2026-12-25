package io.github.faran23.solar_panels_new.panel;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.color.PanelColors;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.group.PanelGroup;
import io.github.faran23.solar_panels_new.group.PanelGroups;
import io.github.faran23.solar_panels_new.upgrade.PanelUpgrades;
import io.github.faran23.solar_panels_new.upgrade.UpgradeType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashSet;
import java.util.Set;

public class SolarPanelBlock extends Block implements EntityBlock {
    public static final BooleanProperty LENS = BooleanProperty.create("lens");
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

    public SolarPanelBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(LENS, false)
                .setValue(POWERED, false)
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LENS, POWERED, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SolarPanelBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof SolarPanelBlockEntity panel) {
                panel.tickServer();
            }
        };
    }

    private static BooleanProperty side(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> throw new IllegalArgumentException("Not horizontal: " + direction);
        };
    }

    public static BlockState connect(Level level, BlockPos pos, BlockState state) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = pos.relative(direction);
            if (level.isLoaded(neighbor)) {
                state = state.setValue(side(direction), level.getBlockState(neighbor).is(state.getBlock()));
            }
        }
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        // check against max group size
        if (exceedsGroupLimit(level, pos)) {
            return null;
        }
        return connect(level, pos, defaultBlockState());
    }

    private static boolean exceedsGroupLimit(Level level, BlockPos pos) {
        int limit = ServerConfig.maxGroupSize();
        Set<BlockPos> others = new HashSet<>();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = pos.relative(direction);
            // two sides can lead to the same group, so don't count twice
            if (!others.contains(neighbor)) {
                others.addAll(PanelGroups.collect(level, neighbor, limit));
            }
        }
        return others.size() + 1 > limit;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState,
                                     RandomSource random) {
        if (direction.getAxis().isHorizontal()) {
            return state.setValue(side(direction), neighborState.is(this));
        }
        return state;
    }

    // Sneak + right-click empty-handed takes one upgrade back
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty()
                || !(level.getBlockEntity(pos) instanceof SolarPanelBlockEntity panel)) {
            return InteractionResult.PASS;
        }
        // Only the server knows what the panel holds
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        PanelUpgrades upgrades = panel.getUpgrades();
        UpgradeType type = upgrades.nextRemovable();
        if (type == null) {
            if (!upgrades.equals(PanelUpgrades.EMPTY)) {
                player.sendOverlayMessage(Component.translatable("message.solar_panels.group_permanent"));
            }
            return InteractionResult.PASS;
        }

        PanelGroup group = panel.getGroup();
        long stored = group.stored();
        panel.setUpgrades(upgrades.without(type));
        group.redistribute(stored);

        Item item = switch (type) {
            case EFFICIENCY -> SolarPanel.EFFICIENCY_UPGRADE.get();
            case CAPACITY -> SolarPanel.CAPACITY_UPGRADE.get();
            case LENS -> SolarPanel.CELESTIAL_LENS.get();
        };
        // Drops it if the inventory is full
        player.getInventory().placeItemBackInInventory(new ItemStack(item), Prediction.SERVER_ONLY);
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            PanelColors.onPlaced(level, pos);
        }
    }
}