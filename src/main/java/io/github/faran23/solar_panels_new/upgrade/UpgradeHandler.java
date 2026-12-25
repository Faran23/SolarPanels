package io.github.faran23.solar_panels_new.upgrade;

import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.group.PanelGroups;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

import java.util.ArrayList;
import java.util.List;

public class UpgradeHandler {

    public static void onUseItemOnBlock(UseItemOnBlockEvent event) {
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_BEFORE_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        ItemStack stack = event.getItemStack();
        if (player == null || !(level.getBlockEntity(pos) instanceof SolarPanelBlockEntity clicked)) {
            return;
        }

        int tier = ServerConfig.tierOf(stack);
        boolean glass = tier < 0 && ServerConfig.enableGlassUpgrade() && stack.is(Items.GLASS_PANE);
        if (tier < 0 && !glass) {
            return;
        }
        if (level.isClientSide()) {
            event.cancelWithResult(InteractionResult.SUCCESS);
            return;
        }
        event.cancelWithResult(apply(level, pos, player, stack, clicked, tier));
    }

    private static InteractionResult apply(Level level, BlockPos pos, Player player, ItemStack stack,
                                           SolarPanelBlockEntity clicked, int tier) {
        boolean glass = tier < 0; // tier of -1 means glass

        // sneaking spreads current stack over group
        boolean spread = player.isSecondaryUseActive();
        List<SolarPanelBlockEntity> targets = spread ? nearestFirst(level, pos) : List.of(clicked);
        int budget = spread ? stack.getCount() : 1;

        int upgraded = 0;
        for (SolarPanelBlockEntity panel : targets) {
            if (upgraded == budget) {
                break;
            }
            PanelUpgrades upgrades = panel.getUpgrades();
            if (glass ? upgrades.glass() : !upgrades.canAdd(tier)) {
                continue;
            }
            panel.setUpgrades(glass ? upgrades.withGlass(true) : upgrades.with(tier));
            upgraded++;
            showParticles(level, panel.getBlockPos());
        }

        if (upgraded == 0) {
            String reason = glass ? "has_glass" : "at_limit";
            String key = targets.size() > 1 ? reason + ".group" : reason;
            player.sendOverlayMessage(Component.translatable("message.solar_panels." + key));
            return InteractionResult.FAIL;
        }

        stack.consume(upgraded, player);
        level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS_SERVER;
    }

    private static List<SolarPanelBlockEntity> nearestFirst(Level level, BlockPos start) {
        List<SolarPanelBlockEntity> panels = new ArrayList<>();
        for (BlockPos pos : PanelGroups.collect(level, start, Integer.MAX_VALUE)) {
            if (level.getBlockEntity(pos) instanceof SolarPanelBlockEntity panel) {
                panels.add(panel);
            }
        }
        return panels;
    }

    private static void showParticles(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SCRAPE,
                    pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5,
                    8, 0.5, 0, 0.5, 0.1);
        }
    }
}