package de.einesel.dailyStreak.manager;

import de.einesel.dailyStreak.DailyStreak;
import de.einesel.dailyStreak.model.PlayerData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataStore {
    private final DailyStreak plugin;
    private final File file;
    private final Map<UUID, PlayerData> cache = new HashMap<>();

    public PlayerDataStore(DailyStreak plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
        load();
    }

    public PlayerData getOrCreate(UUID uuid) {
        return cache.computeIfAbsent(uuid, id -> new PlayerData(id, 1, null));
    }

    public void reset(UUID uuid) {
        PlayerData data = getOrCreate(uuid);
        data.setStreak(1);
        data.setLastClaimDate(null);
    }

    public void load() {
        cache.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("players");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException ex) {
                continue;
            }
            int streak = section.getInt(key + ".streak", 1);
            String dateRaw = section.getString(key + ".last-claim");
            LocalDate date = dateRaw == null ? null : LocalDate.parse(dateRaw);
            cache.put(uuid, new PlayerData(uuid, streak, date));
        }
    }

    public void saveAsync() {
        Map<UUID, PlayerData> snapshot = new HashMap<>(cache);
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            YamlConfiguration yaml = new YamlConfiguration();
            ConfigurationSection section = yaml.createSection("players");
            for (Map.Entry<UUID, PlayerData> entry : snapshot.entrySet()) {
                PlayerData data = entry.getValue();
                String key = entry.getKey().toString();
                section.set(key + ".streak", data.getStreak());
                if (data.getLastClaimDate() != null) {
                    section.set(key + ".last-claim", data.getLastClaimDate().toString());
                }
            }
            try {
                yaml.save(file);
            } catch (IOException ex) {
                plugin.getLogger().warning("Failed to save players.yml: " + ex.getMessage());
            }
        });
    }
}
