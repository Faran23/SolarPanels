package io.github.faran23.solar_panels_new.upgrade;

import io.github.faran23.solar_panels_new.config.ServerConfig;
import io.github.faran23.solar_panels_new.group.PanelGroups;
import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class UpgradeItem extends Item {
    private final UpgradeType upgradeType;
    private final boolean upgradesGroup;

    public UpgradeItem(Properties properties, UpgradeType upgradeType, boolean group) {
        super(properties);
        this.upgradeType = upgradeType;
        this.upgradesGroup = group;
    }

    public UpgradeType upgradeType() {
        return upgradeType;
    }

    public boolean upgradesGroup() {
        return upgradesGroup;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null || !(level.getBlockEntity(pos) instanceof SolarPanelBlockEntity clicked)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (upgradeType == UpgradeType.LENS && !ServerConfig.enableCelestialLens()) {
            return refuse(player, "lens_disabled");
        }
        if (upgradesGroup && !ServerConfig.enableGroupUpgrades()) {
            return refuse(player, "group_disabled");
        }

        // Sneaking with a single upgrade hands the stack out over the group
        boolean spread = !upgradesGroup && context.isSecondaryUseActive();
        ItemStack stack = context.getItemInHand();
        List<SolarPanelBlockEntity> targets = upgradesGroup || spread ? nearestFirst(level, pos) : List.of(clicked);
        int budget = upgradesGroup ? targets.size() : spread ? stack.getCount() : 1;

        int upgraded = 0;
        for (SolarPanelBlockEntity panel : targets) {
            if (upgraded == budget) {
                break;
            }
            PanelUpgrades upgrades = panel.getUpgrades();
            if (upgrades.canAdd(upgradeType)) {
                panel.setUpgrades(upgrades.with(upgradeType, upgradesGroup));
                upgraded++;
            }
        }

        if (upgraded == 0) {
            String reason = upgradeType == UpgradeType.LENS ? "has_lens" : "at_limit";
            return refuse(player, targets.size() > 1 ? reason + ".group" : reason);
        }

        // A group item costs one, however many panels it upgraded
        stack.consume(upgradesGroup ? 1 : upgraded, player);
        level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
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

    private static InteractionResult refuse(Player player, String reason) {
        player.sendOverlayMessage(Component.translatable("message.solar_panels." + reason));
        return InteractionResult.FAIL;
    }
}