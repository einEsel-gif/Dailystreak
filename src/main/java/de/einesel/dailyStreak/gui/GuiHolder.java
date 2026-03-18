package de.einesel.dailyStreak.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class GuiHolder implements InventoryHolder {
    private final GuiType type;
    private final int day;

    public GuiHolder(GuiType type, int day) {
        this.type = type;
        this.day = day;
    }

    public GuiType getType() {
        return type;
    }

    public int getDay() {
        return day;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}
