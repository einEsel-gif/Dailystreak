package de.einesel.dailyStreak.gui;

import de.einesel.dailyStreak.DailyStreak;
import de.einesel.dailyStreak.manager.RewardManager;
import de.einesel.dailyStreak.model.RewardDay;
import de.einesel.dailyStreak.text.Texts;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class PreviewGui {
    private final DailyStreak plugin;
    private final RewardManager rewardManager;
    private final Texts texts;

    public PreviewGui(DailyStreak plugin, RewardManager rewardManager) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
        this.texts = plugin.getTexts();
    }

    public void open(Player player, int day) {
        Inventory inv = Bukkit.createInventory(new GuiHolder(GuiType.PREVIEW, day), 27,
            texts.parse("<gradient:#00A8FF:#00E5FF><bold>Vorschau: Tag " + day + "</bold></gradient>"));

        ItemStack filler = ItemFactory.make(org.bukkit.Material.LIGHT_BLUE_STAINED_GLASS_PANE,
            texts.parse("<gray> </gray>"), null);
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, filler);
        }

        RewardDay rewardDay = rewardManager.getRewardDay(day);
        int[] slots = new int[] {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25};
        if (rewardDay.getItems().size() == 1) {
            slots = new int[] {13};
        }
        int index = 0;
        for (ItemStack item : rewardDay.getItems()) {
            if (index >= slots.length) {
                break;
            }
            inv.setItem(slots[index], item);
            index++;
        }
        player.openInventory(inv);
    }
}
