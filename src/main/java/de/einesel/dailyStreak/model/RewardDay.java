package de.einesel.dailyStreak.model;

import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RewardDay {
    private double money;
    private final List<ItemStack> items;
    private final List<String> commands;

    public RewardDay(double money, List<ItemStack> items, List<String> commands) {
        this.money = money;
        this.items = new ArrayList<>(items);
        this.commands = new ArrayList<>(commands);
    }

    public double getMoney() {
        return money;
    }

    public void setMoney(double money) {
        this.money = money;
    }

    public List<ItemStack> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void setItems(List<ItemStack> newItems) {
        items.clear();
        items.addAll(newItems);
    }

    public List<String> getCommands() {
        return Collections.unmodifiableList(commands);
    }

    public void setCommands(List<String> newCommands) {
        commands.clear();
        commands.addAll(newCommands);
    }
}
