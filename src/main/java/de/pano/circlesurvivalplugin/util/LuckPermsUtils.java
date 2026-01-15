package de.pano.circlesurvivalplugin.util;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

public class LuckPermsUtils {

    public static boolean isAdmin(UUID who) {
        OfflinePlayer player = Bukkit.getOfflinePlayer(who);
        return player.isOp();
    }

    public static boolean isAdmin(Player player) {
        return isAdmin(player.getUniqueId());
    }
}
