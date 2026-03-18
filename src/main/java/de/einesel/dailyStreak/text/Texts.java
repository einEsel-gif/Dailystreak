package de.einesel.dailyStreak.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class Texts {
    private static final String PREFIX = "<gradient:#00A8FF:#00E5FF><bold>DailyStreak</bold></gradient> <gray>»</gray> ";
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public Component parse(String message) {
        return miniMessage.deserialize(message);
    }

    public Component prefixed(String message) {
        return miniMessage.deserialize(PREFIX + message);
    }
}
