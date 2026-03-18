package de.einesel.dailyStreak;

import de.einesel.dailyStreak.command.DailyCommand;
import de.einesel.dailyStreak.command.DailyStreakCommand;
import de.einesel.dailyStreak.gui.GuiListener;
import de.einesel.dailyStreak.input.InputManager;
import de.einesel.dailyStreak.listener.ChatInputListener;
import de.einesel.dailyStreak.manager.PlayerDataStore;
import de.einesel.dailyStreak.manager.RewardManager;
import de.einesel.dailyStreak.manager.StreakManager;
import de.einesel.dailyStreak.text.Texts;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class DailyStreak extends JavaPlugin {

    private Economy economy;
    private RewardManager rewardManager;
    private PlayerDataStore playerDataStore;
    private StreakManager streakManager;
    private Texts texts;
    private InputManager inputManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.texts = new Texts();

        if (getConfig().getBoolean("economy", true) && !setupEconomy()) {
            getLogger().severe("Vault economy not found. Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.rewardManager = new RewardManager(this);
        this.playerDataStore = new PlayerDataStore(this);
        this.streakManager = new StreakManager(this, rewardManager, playerDataStore, economy);
        this.inputManager = new InputManager();

        getServer().getPluginManager().registerEvents(new GuiListener(this, streakManager, rewardManager), this);
        getServer().getPluginManager().registerEvents(new ChatInputListener(this, rewardManager, inputManager), this);

        if (getCommand("daily") != null) {
            getCommand("daily").setExecutor(new DailyCommand(this, streakManager));
        }
        if (getCommand("dailystreak") != null) {
            getCommand("dailystreak").setExecutor(new DailyStreakCommand(this, rewardManager, playerDataStore));
        }

    }

    @Override
    public void onDisable() {
        if (rewardManager != null) {
            rewardManager.saveAsync();
        }
        if (playerDataStore != null) {
            playerDataStore.saveAsync();
        }
    }

    public RewardManager getRewardManager() {
        return rewardManager;
    }

    public PlayerDataStore getPlayerDataStore() {
        return playerDataStore;
    }

    public StreakManager getStreakManager() {
        return streakManager;
    }

    public Economy getEconomy() {
        return economy;
    }

    public Texts getTexts() {
        return texts;
    }

    public InputManager getInputManager() {
        return inputManager;
    }

    private boolean setupEconomy() {
        RegisteredServiceProvider<Economy> provider = getServer().getServicesManager().getRegistration(Economy.class);
        if (provider == null) {
            return false;
        }
        economy = provider.getProvider();
        return economy != null;
    }
}
