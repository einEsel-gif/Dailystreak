package de.einesel.dailyStreak.manager;

import de.einesel.dailyStreak.DailyStreak;
import de.einesel.dailyStreak.model.RewardDay;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RewardManager {
    private final DailyStreak plugin;
    private final File file;
    private final Map<Integer, RewardDay> rewards = new HashMap<>();

    public RewardManager(DailyStreak plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "rewards.yml");
        load();
    }

    public RewardDay getRewardDay(int day) {
        return rewards.computeIfAbsent(day, key -> new RewardDay(0.0, new ArrayList<>(), new ArrayList<>()));
    }

    public void setRewardDay(int day, RewardDay rewardDay) {
        rewards.put(day, rewardDay);
    }

    public void load() {
        rewards.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("rewards");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            int day;
            try {
                day = Integer.parseInt(key);
            } catch (NumberFormatException ex) {
                continue;
            }
            double money = section.getDouble(key + ".money", 0.0);
            List<String> commands = section.getStringList(key + ".commands");
            List<ItemStack> items = new ArrayList<>();
            List<?> rawItems = section.getList(key + ".items");
            if (rawItems != null) {
                for (Object obj : rawItems) {
                    if (obj instanceof ItemStack) {
                        items.add(((ItemStack) obj).clone());
                    }
                }
            }
            rewards.put(day, new RewardDay(money, items, commands));
        }
    }

    public void saveAsync() {
        Map<Integer, RewardDay> snapshot = new HashMap<>();
        for (Map.Entry<Integer, RewardDay> entry : rewards.entrySet()) {
            RewardDay day = entry.getValue();
            List<ItemStack> items = new ArrayList<>();
            for (ItemStack item : day.getItems()) {
                items.add(item.clone());
            }
            snapshot.put(entry.getKey(), new RewardDay(day.getMoney(), items, new ArrayList<>(day.getCommands())));
        }
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            YamlConfiguration yaml = new YamlConfiguration();
            ConfigurationSection section = yaml.createSection("rewards");
            for (Map.Entry<Integer, RewardDay> entry : snapshot.entrySet()) {
                String key = String.valueOf(entry.getKey());
                RewardDay rewardDay = entry.getValue();
                section.set(key + ".money", rewardDay.getMoney());
                section.set(key + ".commands", rewardDay.getCommands());
                section.set(key + ".items", rewardDay.getItems());
            }
            try {
                yaml.save(file);
            } catch (IOException ex) {
                plugin.getLogger().warning("Failed to save rewards.yml: " + ex.getMessage());
            }
        });
    }
}
