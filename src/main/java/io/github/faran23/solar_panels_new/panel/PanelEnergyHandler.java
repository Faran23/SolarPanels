package io.github.faran23.solar_panels_new.panel;

import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PanelEnergyHandler implements EnergyHandler {
    private final SolarPanelBlockEntity panel;

    public PanelEnergyHandler(SolarPanelBlockEntity panel) {
        this.panel = panel;
    }

    @Override
    public long getAmountAsLong() {
        return panel.getGroup().stored();
    }

    @Override
    public long getCapacityAsLong() {
        return panel.getGroup().capacity();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        return 0;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        return panel.getGroup().extract(amount, transaction);
    }
}