package de.pano.circlesurvivalplugin.util;

import de.pano.circlesurvivalplugin.core.CircleSurvivalPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class TeleportUtils {

    /**
     * Prüft, ob eine Location sicher ist:
     * - Unter den Füßen ist ein solider Block.
     * - Im Kopf- und Fußbereich befinden sich keine soliden Blöcke.
     */
    public static boolean isSafeLocation(Location loc) {
        World world = loc.getWorld();
        if (world == null) return false;

        Block below = world.getBlockAt(loc.clone().subtract(0, 1, 0));
        Block feet = world.getBlockAt(loc);
        Block head = world.getBlockAt(loc.clone().add(0, 1, 0));

        return below.getType().isSolid()
                && !feet.getType().isSolid()
                && !head.getType().isSolid();
    }

    /**
     * Teleportiert den Spieler sicher zur Ziel-Location.
     * Wenn die Location nicht sicher ist, wird stattdessen
     * auf defaultLocation teleportiert.
     *
     * @param player         der zu teleportierende Spieler
     * @param targetLocation gewünschte Ziel-Location
     */
    public static void safeTeleport(Player player, Location targetLocation) {
        new BukkitRunnable() {
            @Override
            public void run() {
                Location to = targetLocation.clone();

                if (!isSafeLocation(to)) {
                    player.sendMessage("§cUnsichere Ziel-Loc erkannt – teleportiere zum Default.");
                    var world = Bukkit.getWorld(WorldUtils.CIRCLE_WORD_NAME);
                    var defaultLocation = new Location(world, 7.0, 61, 7.0);
                    to = defaultLocation.clone();
                }

                // Teleport durchführen
                player.teleport(to);
            }
        }.runTask(CircleSurvivalPluginInstanz());
    }

    // Hilfsmethode, um die Plugin-Instanz zu holen
    private static CircleSurvivalPlugin CircleSurvivalPluginInstanz() {
        return (CircleSurvivalPlugin) Bukkit.getPluginManager().getPlugin("CircleSurvivalPlugin");
    }
}

