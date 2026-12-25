package io.github.faran23.solar_panels_new.color;

import io.github.faran23.solar_panels_new.group.PanelGroups;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PanelColors {

    public static void onUseItemOnBlock(UseItemOnBlockEvent event) {
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_BEFORE_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        DyeColor dye = DyeColor.getColor(event.getItemStack());
        if (player == null || dye == null || !player.isSecondaryUseActive()
                || !(level.getBlockEntity(pos) instanceof SolarPanelBlockEntity clicked)) {
            return;
        }
        if (level.isClientSide()) {
            event.cancelWithResult(InteractionResult.SUCCESS);
            return;
        }

        boolean changed = false;
        for (SolarPanelBlockEntity panel : clicked.getGroup().panels()) {
            changed |= panel.setColor(dye);
        }

        if (changed) {
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        event.cancelWithResult(InteractionResult.SUCCESS_SERVER);
    }


    public static void onPlaced(Level level, BlockPos pos) {
        List<List<SolarPanelBlockEntity>> groups = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();


        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = pos.relative(direction);
            if (seen.contains(neighbor)) {
                continue;
            }

            List<SolarPanelBlockEntity> panels = new ArrayList<>();
            for (BlockPos found : PanelGroups.collect(level, neighbor, Integer.MAX_VALUE, pos)) {
                seen.add(found);
                if (level.getBlockEntity(found) instanceof SolarPanelBlockEntity panel) {
                    panels.add(panel);
                }
            }
            if (!panels.isEmpty()) {
                groups.add(panels);
            }
        }

        if (groups.isEmpty() || !(level.getBlockEntity(pos) instanceof SolarPanelBlockEntity placed)) {
            return;
        }

        List<SolarPanelBlockEntity> largest = groups.getFirst();
        for (List<SolarPanelBlockEntity> group : groups) {
            if (group.size() > largest.size()) {
                largest = group;
            }
        }

        DyeColor color = mostCommon(largest);
        placed.setColor(color);
        if (groups.size() > 1) {
            groups.forEach(group -> group.forEach(panel -> panel.setColor(color)));
        }
    }

    private static DyeColor mostCommon(List<SolarPanelBlockEntity> panels) {
        Map<DyeColor, Integer> counts = new HashMap<>();
        DyeColor best = null;
        int bestCount = 0;
        for (SolarPanelBlockEntity panel : panels) {
            int count = counts.merge(panel.getColor(), 1, Integer::sum);
            if (count > bestCount) {
                best = panel.getColor();
                bestCount = count;
            }
        }
        return best;
    }
}