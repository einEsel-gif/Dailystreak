package de.einesel.dailyStreak.command;

import de.einesel.dailyStreak.DailyStreak;
import de.einesel.dailyStreak.gui.DailyGui;
import de.einesel.dailyStreak.manager.StreakManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class DailyCommand implements CommandExecutor {
    private final DailyStreak plugin;
    private final DailyGui dailyGui;

    public DailyCommand(DailyStreak plugin, StreakManager streakManager) {
        this.plugin = plugin;
        this.dailyGui = new DailyGui(plugin, streakManager, plugin.getRewardManager());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission("dailystreak.use")) {
            player.sendMessage(plugin.getTexts().prefixed("<red>Keine Berechtigung.</red>"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return true;
        }
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
        dailyGui.open(player);
        return true;
    }
}
