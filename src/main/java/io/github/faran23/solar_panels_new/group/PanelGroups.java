package io.github.faran23.solar_panels_new.group;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PanelGroups {

    public static List<BlockPos> collect(Level level, BlockPos start, int limit) {
        return collect(level, start, limit, null);
    }

    public static List<BlockPos> collect(Level level, BlockPos start, int limit, BlockPos skip) {
        List<BlockPos> found = new ArrayList<>();
        if (!isPanel(level, start)) {
            return found;
        }

        Set<BlockPos> seen = new HashSet<>();
        seen.add(skip);
        found.add(start.immutable());
        seen.add(start.immutable());

        for (int i = 0; i < found.size(); i++) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = found.get(i).relative(direction);
                if (found.size() < limit && !seen.contains(next) && isPanel(level, next)) {
                    found.add(next);
                    seen.add(next);
                }
            }
        }

        found.sort(Comparator.comparingDouble(pos -> pos.distSqr(start)));
        return found;
    }

    public static PanelGroup groupAt(Level level, BlockPos start) {
        List<SolarPanelBlockEntity> panels = new ArrayList<>();
        for (BlockPos pos : collect(level, start, Integer.MAX_VALUE)) {
            if (level.getBlockEntity(pos) instanceof SolarPanelBlockEntity panel) {
                panels.add(panel);
            }
        }

        PanelGroup group = new PanelGroup(panels);
        panels.forEach(panel -> panel.setGroup(group));
        return group;
    }

    private static boolean isPanel(Level level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockState(pos).is(SolarPanel.SOLAR_PANEL.get());
    }
}