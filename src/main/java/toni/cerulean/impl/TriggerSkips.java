package toni.cerulean.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The "skip ticks" option: per player and item, only every fifth inventory trigger is let through.
 */
public class TriggerSkips {
    private static final Map<UUID, Map<String, Integer>> SKIPPED = new HashMap<>();

    public static Map<String, Integer> of(UUID player) {
        return SKIPPED.computeIfAbsent(player, k -> new HashMap<>());
    }

    public static void reset() {
        SKIPPED.clear();
    }
}
