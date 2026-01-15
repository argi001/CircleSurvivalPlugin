package de.pano.circlesurvivalplugin.service;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class FreezeService {

    private static boolean isFrozen = false;

    public static boolean isIsFrozen() {
        return isFrozen;
    }

    public static boolean toggleFreeze() {
        if (isFrozen) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "unfreeze-all");
            isFrozen = false;
        } else {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "freeze-all");
            isFrozen = true;
        }
        return isFrozen;
    }

    public static void freezePlayer(Player player) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "freeze " + player.getName());
    }

    public static void unfreezePlayer(Player player) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "unfreeze " + player.getName());
    }
}
