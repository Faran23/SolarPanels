package io.github.faran23.solar_panels_new.color.client;

import com.mojang.serialization.MapCodec;
import io.github.faran23.solar_panels_new.SolarPanel;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class PanelItemTint implements ItemTintSource {
    public static final MapCodec<PanelItemTint> MAP_CODEC = MapCodec.unit(new PanelItemTint());

    @Override
    public int calculate(ItemStack stack, ClientLevel level, LivingEntity owner) {
        return PanelTintSource.argb(stack.get(SolarPanel.GROUP_COLOR.get()));
    }

    @Override
    public MapCodec<PanelItemTint> type() {
        return MAP_CODEC;
    }
}