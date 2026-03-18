package de.einesel.dailyStreak.command;

import de.einesel.dailyStreak.DailyStreak;
import de.einesel.dailyStreak.gui.AdminGui;
import de.einesel.dailyStreak.manager.PlayerDataStore;
import de.einesel.dailyStreak.manager.RewardManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class DailyStreakCommand implements CommandExecutor {
    private final DailyStreak plugin;
    private final RewardManager rewardManager;
    private final PlayerDataStore playerDataStore;
    private final AdminGui adminGui;

    public DailyStreakCommand(DailyStreak plugin, RewardManager rewardManager, PlayerDataStore playerDataStore) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
        this.playerDataStore = playerDataStore;
        this.adminGui = new AdminGui(plugin, rewardManager);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("dailystreak.admin")) {
            sender.sendMessage(plugin.getTexts().prefixed("<red>Keine Berechtigung.</red>"));
            if (sender instanceof Player player) {
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            }
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(plugin.getTexts().prefixed("<gray>Nutze: /dailystreak admin|reset <player>|reload</gray>"));
            if (sender instanceof Player player) {
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
            }
            return true;
        }
        if (args[0].equalsIgnoreCase("admin")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can use this command.");
                return true;
            }
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
            adminGui.openList(player);
            return true;
        }
        if (args[0].equalsIgnoreCase("reset")) {
            if (args.length < 2) {
                sender.sendMessage(plugin.getTexts().prefixed("<red>Bitte Spieler angeben.</red>"));
                if (sender instanceof Player player) {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                }
                return true;
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            if (target.getUniqueId() == null) {
                sender.sendMessage(plugin.getTexts().prefixed("<red>Spieler nicht gefunden.</red>"));
                if (sender instanceof Player player) {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                }
                return true;
            }
            playerDataStore.reset(target.getUniqueId());
            playerDataStore.saveAsync();
            sender.sendMessage(plugin.getTexts().prefixed("<gray>Streak zurückgesetzt.</gray>"));
            if (sender instanceof Player player) {
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
            }
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            rewardManager.load();
            playerDataStore.load();
            sender.sendMessage(plugin.getTexts().prefixed("<gray>Konfiguration neu geladen.</gray>"));
            if (sender instanceof Player player) {
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
            }
            return true;
        }
        sender.sendMessage(plugin.getTexts().prefixed("<gray>Nutze: /dailystreak admin|reset <player>|reload</gray>"));
        if (sender instanceof Player player) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
        }
        return true;
    }
}
