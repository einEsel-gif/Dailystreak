package de.einesel.dailyStreak.gui;

import de.einesel.dailyStreak.DailyStreak;
import de.einesel.dailyStreak.manager.RewardManager;
import de.einesel.dailyStreak.manager.StreakManager;
import de.einesel.dailyStreak.model.PlayerData;
import de.einesel.dailyStreak.model.RewardDay;
import de.einesel.dailyStreak.text.Texts;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DailyGui {
    private final DailyStreak plugin;
    private final StreakManager streakManager;
    private final RewardManager rewardManager;
    private final Texts texts;

    public DailyGui(DailyStreak plugin, StreakManager streakManager, RewardManager rewardManager) {
        this.plugin = plugin;
        this.streakManager = streakManager;
        this.rewardManager = rewardManager;
        this.texts = plugin.getTexts();
    }

    public void open(Player player) {
        PlayerData data = streakManager.getData(player);
        int max = streakManager.getMaxStreak();
        int streak = data.getStreak();

        Inventory inv = Bukkit.createInventory(new GuiHolder(GuiType.PLAYER, 0), 54,
            texts.parse("<gradient:#00A8FF:#00E5FF><bold>Daily Streak</bold></gradient>"));

        for (int day = 1; day <= max; day++) {
            RewardDay rewardDay = rewardManager.getRewardDay(day);
            List<Component> lore = new ArrayList<>();
            if (rewardDay.getMoney() > 0) {
                lore.add(texts.parse("<gray>Geld: <white>" + rewardDay.getMoney() + "</white></gray>"));
            }
            if (!rewardDay.getItems().isEmpty()) {
                lore.add(texts.parse("<gray>Items: <white>" + rewardDay.getItems().size() + "</white></gray>"));
            }
            if (!rewardDay.getCommands().isEmpty()) {
                lore.add(texts.parse("<gray>Commands: <white>" + rewardDay.getCommands().size() + "</white></gray>"));
            }
            if (rewardDay.getMoney() == 0 && rewardDay.getItems().isEmpty() && rewardDay.getCommands().isEmpty()) {
                lore.add(texts.parse("<gray>Keine Rewards gesetzt</gray>"));
            }
            lore.add(texts.parse("<gray>Linksklick: Claim</gray>"));
            lore.add(texts.parse("<gray>Rechtsklick: Vorschau</gray>"));

            Material material = day == streak ? Material.LIME_STAINED_GLASS_PANE : Material.LIGHT_BLUE_STAINED_GLASS_PANE;
            ItemStack icon = ItemFactory.make(material,
                texts.parse("<gradient:#00A8FF:#00E5FF><bold>Tag " + day + "</bold></gradient>"),
                lore);
            inv.setItem(day - 1, icon);
        }

        Map<String, Object> summary = streakManager.getRewardSummary(streak);
        List<Component> infoLore = new ArrayList<>();
        infoLore.add(texts.parse("<gray>Aktueller Tag: <white>" + streak + "</white></gray>"));
        infoLore.add(texts.parse("<gray>Nächster Claim in: <white>" + streakManager.getCountdown() + "</white></gray>"));
        infoLore.add(texts.parse("<gray>Rewards heute:</gray>"));
        infoLore.add(texts.parse("<gray>- Geld: <white>" + summary.get("money") + "</white></gray>"));
        infoLore.add(texts.parse("<gray>- Items: <white>" + summary.get("items") + "</white></gray>"));
        infoLore.add(texts.parse("<gray>- Commands: <white>" + summary.get("commands") + "</white></gray>"));

        inv.setItem(45, ItemFactory.make(Material.CLOCK,
            texts.parse("<gradient:#00A8FF:#00E5FF><bold>Status</bold></gradient>"), infoLore));

        Material claimMaterial = streakManager.canClaim(data) ? Material.EMERALD_BLOCK : Material.GRAY_STAINED_GLASS_PANE;
        String claimText = streakManager.canClaim(data) ? "Reward abholen" : "Bereits abgeholt";
        inv.setItem(49, ItemFactory.make(claimMaterial,
            texts.parse("<gradient:#00A8FF:#00E5FF><bold>" + claimText + "</bold></gradient>"),
            List.of(texts.parse("<gray>Klicke um zu claimen</gray>"))));

        player.openInventory(inv);
    }
}
