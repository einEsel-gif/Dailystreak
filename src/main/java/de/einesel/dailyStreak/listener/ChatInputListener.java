package de.einesel.dailyStreak.listener;

import de.einesel.dailyStreak.DailyStreak;
import de.einesel.dailyStreak.gui.AdminGui;
import de.einesel.dailyStreak.input.InputManager;
import de.einesel.dailyStreak.input.InputType;
import de.einesel.dailyStreak.input.PendingInput;
import de.einesel.dailyStreak.manager.RewardManager;
import de.einesel.dailyStreak.model.RewardDay;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import io.papermc.paper.event.player.AsyncChatEvent;

import java.util.ArrayList;
import java.util.List;

public class ChatInputListener implements Listener {
    private final DailyStreak plugin;
    private final RewardManager rewardManager;
    private final InputManager inputManager;
    private final AdminGui adminGui;

    public ChatInputListener(DailyStreak plugin, RewardManager rewardManager, InputManager inputManager) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
        this.inputManager = inputManager;
        this.adminGui = new AdminGui(plugin, rewardManager);
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        PendingInput pending = inputManager.getPending(player.getUniqueId());
        if (pending == null) {
            return;
        }
        event.setCancelled(true);
        String message = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();
        inputManager.clear(player.getUniqueId());
        player.playSound(player.getLocation(), org.bukkit.Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (pending.getType() == InputType.MONEY) {
                handleMoney(player, pending.getDay(), message);
            } else if (pending.getType() == InputType.COMMAND) {
                handleCommand(player, pending.getDay(), message);
            }
        });
    }

    private void handleMoney(Player player, int day, String message) {
        double value;
        try {
            value = Double.parseDouble(message.replace(",", "."));
        } catch (NumberFormatException ex) {
            player.sendMessage(plugin.getTexts().prefixed("<red>Ungültiger Betrag.</red>"));
            player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }
        RewardDay rewardDay = rewardManager.getRewardDay(day);
        rewardDay.setMoney(Math.max(0.0, value));
        rewardManager.saveAsync();
        player.sendMessage(plugin.getTexts().prefixed("<gray>Geldbetrag gesetzt.</gray>"));
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
        adminGui.openEditor(player, day);
    }

    private void handleCommand(Player player, int day, String message) {
        if (message.isBlank()) {
            player.sendMessage(plugin.getTexts().prefixed("<red>Command darf nicht leer sein.</red>"));
            player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }
        RewardDay rewardDay = rewardManager.getRewardDay(day);
        List<String> commands = new ArrayList<>(rewardDay.getCommands());
        commands.add(message);
        rewardDay.setCommands(commands);
        rewardManager.saveAsync();
        player.sendMessage(plugin.getTexts().prefixed("<gray>Command hinzugefügt.</gray>"));
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
        adminGui.openEditor(player, day);
    }
}
