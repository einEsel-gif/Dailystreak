package de.einesel.dailyStreak.manager;

import de.einesel.dailyStreak.DailyStreak;
import de.einesel.dailyStreak.model.PlayerData;
import de.einesel.dailyStreak.model.RewardDay;
import de.einesel.dailyStreak.text.Texts;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

public class StreakManager {
    private final DailyStreak plugin;
    private final RewardManager rewardManager;
    private final PlayerDataStore playerDataStore;
    private final Economy economy;
    private final Texts texts;

    public StreakManager(DailyStreak plugin, RewardManager rewardManager, PlayerDataStore playerDataStore, Economy economy) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
        this.playerDataStore = playerDataStore;
        this.economy = economy;
        this.texts = plugin.getTexts();
    }

    public PlayerData getData(Player player) {
        return playerDataStore.getOrCreate(player.getUniqueId());
    }

    public boolean canClaim(PlayerData data) {
        LocalDate effectiveDate = getEffectiveDate();
        return data.getLastClaimDate() == null || !data.getLastClaimDate().isEqual(effectiveDate);
    }

    public int getMaxStreak() {
        return plugin.getConfig().getInt("max-streak", 30);
    }

    public ClaimResult claim(Player player) {
        PlayerData data = getData(player);
        LocalDate effectiveDate = getEffectiveDate();
        if (data.getLastClaimDate() != null && data.getLastClaimDate().isEqual(effectiveDate)) {
            return ClaimResult.ALREADY_CLAIMED;
        }

        LocalDate expected = effectiveDate.minusDays(1);
        int nextStreak;
        if (data.getLastClaimDate() == null || !data.getLastClaimDate().isEqual(expected)) {
            nextStreak = 1;
        } else {
            nextStreak = Math.min(data.getStreak() + 1, getMaxStreak());
        }

        data.setStreak(nextStreak);
        data.setLastClaimDate(effectiveDate);
        playerDataStore.saveAsync();

        RewardDay rewardDay = rewardManager.getRewardDay(nextStreak);
        applyRewards(player, rewardDay);
        return ClaimResult.SUCCESS;
    }

    public String getCountdown() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextReset = getNextResetTime(now);
        Duration duration = Duration.between(now, nextReset);
        long hours = duration.toHours();
        long minutes = duration.minusHours(hours).toMinutes();
        long seconds = duration.minusHours(hours).minusMinutes(minutes).toSeconds();
        return String.format("%02dh %02dm %02ds", hours, minutes, seconds);
    }

    public LocalDate getEffectiveDate() {
        LocalDateTime now = LocalDateTime.now();
        if (!plugin.getConfig().getBoolean("use-grace-period", false)) {
            return now.toLocalDate();
        }
        int graceHours = plugin.getConfig().getInt("grace-hours", 6);
        LocalTime cutoff = LocalTime.of(graceHours, 0);
        if (now.toLocalTime().isBefore(cutoff)) {
            return now.toLocalDate().minusDays(1);
        }
        return now.toLocalDate();
    }

    public LocalDateTime getNextResetTime(LocalDateTime now) {
        int graceHours = plugin.getConfig().getInt("grace-hours", 6);
        LocalTime cutoff = plugin.getConfig().getBoolean("use-grace-period", false)
            ? LocalTime.of(graceHours, 0)
            : LocalTime.MIDNIGHT;
        LocalDateTime todayCutoff = LocalDateTime.of(now.toLocalDate(), cutoff);
        if (now.isBefore(todayCutoff)) {
            return todayCutoff;
        }
        return todayCutoff.plusDays(1);
    }

    private void applyRewards(Player player, RewardDay rewardDay) {
        if (economy != null && rewardDay.getMoney() > 0.0) {
            economy.depositPlayer(player, rewardDay.getMoney());
        }
        for (ItemStack item : rewardDay.getItems()) {
            Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item.clone());
            if (!leftovers.isEmpty()) {
                for (ItemStack leftover : leftovers.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), leftover);
                }
            }
        }
        for (String command : rewardDay.getCommands()) {
            String parsed = command.replace("%player%", player.getName())
                .replace("%uuid%", player.getUniqueId().toString());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
        }
        if (rewardDay.getMoney() > 0 || !rewardDay.getItems().isEmpty() || !rewardDay.getCommands().isEmpty()) {
            player.sendMessage(texts.prefixed("<gray>Reward abgeholt.</gray>"));
        } else {
            player.sendMessage(texts.prefixed("<gray>Reward abgeholt (leer).</gray>"));
        }
    }

    public Map<String, Object> getRewardSummary(int day) {
        RewardDay rewardDay = rewardManager.getRewardDay(day);
        Map<String, Object> summary = new HashMap<>();
        summary.put("money", rewardDay.getMoney());
        summary.put("items", rewardDay.getItems().size());
        summary.put("commands", rewardDay.getCommands().size());
        return summary;
    }

    public enum ClaimResult {
        SUCCESS,
        ALREADY_CLAIMED
    }
}
