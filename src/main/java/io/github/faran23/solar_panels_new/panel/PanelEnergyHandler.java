package io.github.faran23.solar_panels_new.panel;

import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PanelEnergyHandler extends SnapshotJournal<Integer> implements EnergyHandler {
    private final SolarPanelBlockEntity panel;

    public PanelEnergyHandler(SolarPanelBlockEntity panel) {
        this.panel = panel;
    }

    @Override
    public long getAmountAsLong() {
        return panel.getEnergy();
    }

    @Override
    public long getCapacityAsLong() {
        return panel.getCapacity();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        return 0;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        int extracted = Math.min(amount, panel.getEnergy());
        if (extracted > 0) {
            updateSnapshots(transaction);
            panel.setEnergy(panel.getEnergy() - extracted);
        }
        return extracted;
    }

    @Override
    protected Integer createSnapshot() {
        return panel.getEnergy();
    }

    @Override
    protected void revertToSnapshot(Integer snapshot) {
        panel.setEnergy(snapshot);
    }
}