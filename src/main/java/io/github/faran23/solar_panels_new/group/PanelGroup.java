package io.github.faran23.solar_panels_new.group;

import io.github.faran23.solar_panels_new.panel.SolarPanelBlockEntity;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.List;

public class PanelGroup {
    private final List<SolarPanelBlockEntity> panels;

    public PanelGroup(List<SolarPanelBlockEntity> panels) {
        this.panels = panels;
    }

    public List<SolarPanelBlockEntity> panels() {
        return panels;
    }

    public int size() {
        return panels.size();
    }

    public long stored() {
        long total = 0;
        for (SolarPanelBlockEntity panel : panels) {
            total += panel.getEnergy();
        }
        return total;
    }

    public long capacity() {
        long total = 0;
        for (SolarPanelBlockEntity panel : panels) {
            total += panel.getCapacity();
        }
        return total;
    }

    public void generate(long time) {
        long added = 0;
        for (SolarPanelBlockEntity panel : panels) {
            added += panel.takeOutput(time);
        }
        // Runs even with nothing added, to even out newly placed or merged panels
        spread(Math.min(stored() + added, capacity()), null);
    }

    public int extract(int amount, TransactionContext transaction) {
        long stored = stored();
        int extracted = (int) Math.min(amount, Math.min(stored, transfer()));
        if (extracted > 0) {
            spread(stored - extracted, transaction);
        }
        return extracted;
    }

    public long transfer() {
        long total = 0;
        for (SolarPanelBlockEntity panel : panels) {
            total += panel.stats().transfer();
        }
        return total;
    }

    public void invalidate() {
        panels.forEach(panel -> panel.setGroup(null));
    }

    private void spread(long total, TransactionContext transaction) {
        long capacity = capacity();
        int[] shares = new int[panels.size()];
        long left = total;

        for (int i = 0; i < shares.length; i++) {
            int max = panels.get(i).getCapacity();
            long fair = Math.round((double) total * max / capacity);
            shares[i] = (int) Math.min(fair, Math.min(max, left));
            left -= shares[i];
        }

        // excess
        for (int i = 0; i < shares.length && left > 0; i++) {
            int extra = (int) Math.min(left, panels.get(i).getCapacity() - shares[i]);
            shares[i] += extra;
            left -= extra;
        }

        for (int i = 0; i < shares.length; i++) {
            panels.get(i).setEnergy(shares[i], transaction);
        }
    }

    public void redistribute(long total) {
        spread(Math.min(total, capacity()), null);
    }
}