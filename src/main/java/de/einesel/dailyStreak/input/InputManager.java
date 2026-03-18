package de.einesel.dailyStreak.input;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class InputManager {
    private final Map<UUID, PendingInput> pending = new HashMap<>();

    public void setPending(UUID uuid, PendingInput input) {
        pending.put(uuid, input);
    }

    public PendingInput getPending(UUID uuid) {
        return pending.get(uuid);
    }

    public void clear(UUID uuid) {
        pending.remove(uuid);
    }
}
