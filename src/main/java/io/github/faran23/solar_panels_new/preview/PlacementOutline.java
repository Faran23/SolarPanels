package io.github.faran23.solar_panels_new.preview;

import io.github.faran23.solar_panels_new.group.PanelGroups;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record PlacementOutline(List<Edge> edges, int joined) {

    public record Edge(BlockPos pos, Direction side) {}

    public static PlacementOutline at(Level level, BlockPos spot) {
        Set<BlockPos> panels = new HashSet<>();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = spot.relative(direction);
            if (!panels.contains(neighbor)) {
                panels.addAll(PanelGroups.collect(level, neighbor, Integer.MAX_VALUE));
            }
        }
        if (panels.isEmpty()) {
            return null;
        }

        int joined = panels.size();
        panels.add(spot.immutable());
        return new PlacementOutline(edges(panels), joined);
    }

    public static List<Edge> edges(Set<BlockPos> panels) {
        List<Edge> edges = new ArrayList<>();
        for (BlockPos pos : panels) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (!panels.contains(pos.relative(direction))) {
                    edges.add(new Edge(pos, direction));
                }
            }
        }
        return edges;
    }
}