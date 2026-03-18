package de.einesel.dailyStreak.model;

import java.time.LocalDate;
import java.util.UUID;

public class PlayerData {
    private final UUID uuid;
    private int streak;
    private LocalDate lastClaimDate;

    public PlayerData(UUID uuid, int streak, LocalDate lastClaimDate) {
        this.uuid = uuid;
        this.streak = streak;
        this.lastClaimDate = lastClaimDate;
    }

    public UUID getUuid() {
        return uuid;
    }

    public int getStreak() {
        return streak;
    }

    public void setStreak(int streak) {
        this.streak = streak;
    }

    public LocalDate getLastClaimDate() {
        return lastClaimDate;
    }

    public void setLastClaimDate(LocalDate lastClaimDate) {
        this.lastClaimDate = lastClaimDate;
    }
}
