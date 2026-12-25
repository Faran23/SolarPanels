package io.github.faran23.solar_panels_new.preview.client;

import io.github.faran23.solar_panels_new.SolarPanel;
import io.github.faran23.solar_panels_new.config.ClientConfig;
import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.preview.PlacementOutline;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;

public class PlacementPreview {

    private static final double THICKNESS = 1 / 16.0;

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || !ClientConfig.showPlacementPreview()
                || !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        InteractionHand hand = isPanel(player.getMainHandItem()) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack stack = player.getItemInHand(hand);
        if (!isPanel(stack)) {
            return;
        }

        BlockPlaceContext context = new BlockPlaceContext(player, hand, stack, hit);
        if (!context.canPlace()) {
            return;
        }
        PlacementOutline outline = PlacementOutline.at(minecraft.level, context.getClickedPos());
        if (outline == null) {
            return;
        }

        int joined = outline.joined();
        boolean tooBig = joined + 1 > ServerConfig.maxGroupSize();
        int color = tooBig ? 0xFFFF5555
                : 0xFF000000 | Integer.parseInt(ClientConfig.previewColor().substring(1), 16);
        outline.edges().forEach(edge -> draw(edge, color));

        player.sendOverlayMessage(Component.translatable("message.solar_panels.joins_group", joined, joined + 1)
                .withStyle(tooBig ? ChatFormatting.RED : ChatFormatting.WHITE));
    }

    private static boolean isPanel(ItemStack stack) {
        return stack.getItem() == SolarPanel.SOLAR_PANEL_ITEM.get();
    }

    private static void draw(PlacementOutline.Edge edge, int color) {
        Direction side = edge.side();
        double half = THICKNESS / 2;
        double x = edge.pos().getX() + (side == Direction.EAST ? 1 : 0);
        double y = edge.pos().getY() + 0.002; // just clear of the ground
        double z = edge.pos().getZ() + (side == Direction.SOUTH ? 1 : 0);

        // North and south sides run along x, east and west along z
        boolean alongX = side.getAxis() == Direction.Axis.Z;

        AABB bar = new AABB(
                x - half, y, z - half,
                x + (alongX ? 1 : 0) + half, y + THICKNESS, z + (alongX ? 0 : 1) + half);
        Gizmos.cuboid(bar, GizmoStyle.fill(color));
    }
}