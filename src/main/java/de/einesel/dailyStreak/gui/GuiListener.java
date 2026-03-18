package de.einesel.dailyStreak.gui;

import de.einesel.dailyStreak.DailyStreak;
import de.einesel.dailyStreak.input.InputManager;
import de.einesel.dailyStreak.input.InputType;
import de.einesel.dailyStreak.input.PendingInput;
import de.einesel.dailyStreak.manager.RewardManager;
import de.einesel.dailyStreak.manager.StreakManager;
import de.einesel.dailyStreak.model.RewardDay;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class GuiListener implements Listener {
    private final DailyStreak plugin;
    private final StreakManager streakManager;
    private final RewardManager rewardManager;
    private final AdminGui adminGui;
    private final DailyGui dailyGui;
    private final PreviewGui previewGui;
    private final InputManager inputManager;

    public GuiListener(DailyStreak plugin, StreakManager streakManager, RewardManager rewardManager) {
        this.plugin = plugin;
        this.streakManager = streakManager;
        this.rewardManager = rewardManager;
        this.adminGui = new AdminGui(plugin, rewardManager);
        this.dailyGui = new DailyGui(plugin, streakManager, rewardManager);
        this.previewGui = new PreviewGui(plugin, rewardManager);
        this.inputManager = plugin.getInputManager();
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!(event.getInventory().getHolder() instanceof GuiHolder holder)) {
            return;
        }

        if (holder.getType() == GuiType.PLAYER) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            if (slot >= 0 && slot < plugin.getConfig().getInt("max-streak", 30)) {
                int day = slot + 1;
                if (event.isRightClick()) {
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.2f);
                    previewGui.open(player, day);
                    return;
                }
                if (day != streakManager.getData(player).getStreak()) {
                    player.sendMessage(plugin.getTexts().prefixed("<red>Du kannst nur den aktuellen Tag claimen.</red>"));
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                    return;
                }
                if (streakManager.claim(player) == StreakManager.ClaimResult.ALREADY_CLAIMED) {
                    player.sendMessage(plugin.getTexts().prefixed("<red>Du hast heute bereits geclaimt.</red>"));
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                } else {
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
                }
                dailyGui.open(player);
                return;
            }
            if (slot == 49) {
                if (streakManager.claim(player) == StreakManager.ClaimResult.ALREADY_CLAIMED) {
                    player.sendMessage(plugin.getTexts().prefixed("<red>Du hast heute bereits geclaimt.</red>"));
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                } else {
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
                }
                dailyGui.open(player);
            }
            return;
        }

        if (holder.getType() == GuiType.ADMIN_LIST) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            if (slot >= 0 && slot < plugin.getConfig().getInt("max-streak", 30)) {
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
                adminGui.openEditor(player, slot + 1);
            }
            return;
        }

        if (holder.getType() == GuiType.ADMIN_EDITOR) {
            int slot = event.getRawSlot();
            int day = holder.getDay();

            if (event.getClickedInventory() == null) {
                return;
            }
            if (event.getClickedInventory().equals(player.getInventory())) {
                return;
            }
            if (slot >= 0 && slot < 36) {
                return;
            }

            event.setCancelled(true);
            if (slot == 45) {
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
                adminGui.openList(player);
                return;
            }
            if (slot == 49) {
                if (event.isRightClick()) {
                    RewardDay rewardDay = rewardManager.getRewardDay(day);
                    rewardDay.setMoney(0.0);
                    rewardManager.saveAsync();
                    player.playSound(player.getLocation(), Sound.ENTITY_ITEM_FRAME_REMOVE_ITEM, 0.7f, 1.2f);
                    adminGui.openEditor(player, day);
                } else {
                    inputManager.setPending(player.getUniqueId(), new PendingInput(InputType.MONEY, day));
                    player.closeInventory();
                    player.sendMessage(plugin.getTexts().prefixed("<gray>Gib den Geldbetrag in den Chat ein.</gray>"));
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
                }
                return;
            }
            if (slot == 51) {
                if (event.isRightClick()) {
                    RewardDay rewardDay = rewardManager.getRewardDay(day);
                    rewardDay.setCommands(List.of());
                    rewardManager.saveAsync();
                    player.playSound(player.getLocation(), Sound.ENTITY_ITEM_FRAME_REMOVE_ITEM, 0.7f, 1.2f);
                    adminGui.openEditor(player, day);
                } else {
                    inputManager.setPending(player.getUniqueId(), new PendingInput(InputType.COMMAND, day));
                    player.closeInventory();
                    player.sendMessage(plugin.getTexts().prefixed("<gray>Gib den Command in den Chat ein.</gray>"));
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
                }
                return;
            }
            if (slot == 53) {
                RewardDay rewardDay = rewardManager.getRewardDay(day);
                rewardDay.setItems(List.of());
                rewardManager.saveAsync();
                player.playSound(player.getLocation(), Sound.ENTITY_ITEM_FRAME_REMOVE_ITEM, 0.7f, 1.2f);
                adminGui.openEditor(player, day);
            }
        }
        if (holder.getType() == GuiType.PREVIEW) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        if (!(event.getInventory().getHolder() instanceof GuiHolder holder)) {
            return;
        }
        if (holder.getType() != GuiType.ADMIN_EDITOR) {
            return;
        }
        int day = holder.getDay();
        Inventory inv = event.getInventory();
        List<ItemStack> items = new ArrayList<>();
        for (int slot = 0; slot < 36; slot++) {
            ItemStack item = inv.getItem(slot);
            if (item != null && !item.getType().isAir()) {
                items.add(item.clone());
            }
        }
        RewardDay rewardDay = rewardManager.getRewardDay(day);
        rewardDay.setItems(items);
        rewardManager.saveAsync();
    }
}
