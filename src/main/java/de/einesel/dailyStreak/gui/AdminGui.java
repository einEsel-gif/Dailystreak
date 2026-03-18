package de.einesel.dailyStreak.gui;

import de.einesel.dailyStreak.DailyStreak;
import de.einesel.dailyStreak.manager.RewardManager;
import de.einesel.dailyStreak.text.Texts;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AdminGui {
    public static final int[] ITEM_SLOTS;
    static {
        ITEM_SLOTS = new int[36];
        for (int i = 0; i < 36; i++) {
            ITEM_SLOTS[i] = i;
        }
    }

    private final DailyStreak plugin;
    private final RewardManager rewardManager;
    private final Texts texts;

    public AdminGui(DailyStreak plugin, RewardManager rewardManager) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
        this.texts = plugin.getTexts();
    }

    public void openList(Player player) {
        int max = plugin.getConfig().getInt("max-streak", 30);
        Inventory inv = Bukkit.createInventory(new GuiHolder(GuiType.ADMIN_LIST, 0), 54,
            texts.parse("<gradient:#00A8FF:#00E5FF><bold>Admin: DailyStreak</bold></gradient>"));

        for (int day = 1; day <= max; day++) {
            List<Component> lore = new ArrayList<>();
            lore.add(texts.parse("<gray>Klicke um zu bearbeiten</gray>"));
            ItemStack icon = ItemFactory.make(Material.BOOK,
                texts.parse("<gradient:#00A8FF:#00E5FF><bold>Tag " + day + "</bold></gradient>"),
                lore);
            inv.setItem(day - 1, icon);
        }

        player.openInventory(inv);
    }

    public void openEditor(Player player, int day) {
        Inventory inv = Bukkit.createInventory(new GuiHolder(GuiType.ADMIN_EDITOR, day), 54,
            texts.parse("<gradient:#00A8FF:#00E5FF><bold>Editor: Tag " + day + "</bold></gradient>"));

        for (int slot : ITEM_SLOTS) {
            inv.setItem(slot, null);
        }

        var rewardDay = rewardManager.getRewardDay(day);
        for (int i = 0; i < rewardDay.getItems().size() && i < ITEM_SLOTS.length; i++) {
            inv.setItem(ITEM_SLOTS[i], rewardDay.getItems().get(i));
        }

        inv.setItem(45, ItemFactory.make(Material.ARROW,
            texts.parse("<gradient:#00A8FF:#00E5FF><bold>Zurück</bold></gradient>"),
            List.of(texts.parse("<gray>Zur Übersicht</gray>"))));

        List<Component> moneyLore = new ArrayList<>();
        moneyLore.add(texts.parse("<gray>Aktuell: <white>" + rewardDay.getMoney() + "</white></gray>"));
        moneyLore.add(texts.parse("<gray>Linksklick: Setzen</gray>"));
        moneyLore.add(texts.parse("<gray>Rechtsklick: Leeren</gray>"));
        inv.setItem(49, ItemFactory.make(Material.EMERALD,
            texts.parse("<gradient:#00A8FF:#00E5FF><bold>Geld</bold></gradient>"), moneyLore));

        List<Component> commandLore = new ArrayList<>();
        commandLore.add(texts.parse("<gray>Commands: <white>" + rewardDay.getCommands().size() + "</white></gray>"));
        commandLore.add(texts.parse("<gray>Linksklick: Hinzufügen</gray>"));
        commandLore.add(texts.parse("<gray>Rechtsklick: Leeren</gray>"));
        inv.setItem(51, ItemFactory.make(Material.COMMAND_BLOCK,
            texts.parse("<gradient:#00A8FF:#00E5FF><bold>Commands</bold></gradient>"), commandLore));

        inv.setItem(53, ItemFactory.make(Material.BARRIER,
            texts.parse("<gradient:#00A8FF:#00E5FF><bold>Items löschen</bold></gradient>"),
            List.of(texts.parse("<gray>Entfernt alle Items</gray>"))));

        player.openInventory(inv);
    }
}
