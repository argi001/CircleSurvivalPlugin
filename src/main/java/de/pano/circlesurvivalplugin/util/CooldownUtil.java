package de.pano.circlesurvivalplugin.util;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownUtil {
    private static final Map<UUID, Long> cooldowns = new HashMap<>();

    public static boolean isOnCooldown(Player player, long seconds) {
        long now = System.currentTimeMillis();
        return cooldowns.getOrDefault(player.getUniqueId(), 0L) > now;
    }

    public static void setCooldown(Player player, long seconds) {
        cooldowns.put(player.getUniqueId(), System.currentTimeMillis() + seconds * 1000);
    }
}