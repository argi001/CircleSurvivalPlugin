package de.pano.circlesurvivalplugin.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import static de.pano.circlesurvivalplugin.util.PlatformBuilder.PLATFORM_Y;

public class WorldUtils {
    private final static int DAY_TIME = 1000;
    private static final int NIGHT_TIME = 13000;
    public static final String CIRCLE_WORD_NAME = "circle_world";

    /**
     * Spieler Heilen und Sättigen
     *
     * @param player
     */
    public static void healPlayer(Player player) {
        var maxPlayerHealthAttribute = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxPlayerHealthAttribute != null) {
            player.setHealth(maxPlayerHealthAttribute.getValue());
        } else {
            player.setHealth(20);
        }
        player.setFoodLevel(20);
        player.setSaturation(20f);
    }

    public static void clearInv(Player player) {
        player.getInventory().clear();
        if (LuckPermsUtils.isAdmin(player)) {
            player.getInventory().setItem(8, GuiUtils.getControlItem("_iainternal:icon_challenge_menu", "Challenge Menu öffnen"));
            player.getInventory().setItem(7, GuiUtils.getControlItem("_iainternal:icon_frozen", "Toggle Freeze"));

        }
    }

    public static void clearInvAndHeal(Player player) {
        clearInv(player);
        healPlayer(player);
    }

    public static void deleteAllEntity() {
        World world = Bukkit.getWorld(CIRCLE_WORD_NAME);
        if (world != null) {
            // Entferne alle Nicht-Spieler-Entities
            world.getEntities().stream()
                    .filter(entity -> !(entity instanceof Player))
                    .forEach(Entity::remove);
        }
    }

    public static void setTimeDay() {
        World world = Bukkit.getWorld(CIRCLE_WORD_NAME);
        if (world != null) {
            world.setTime(DAY_TIME);
        }
    }

    public static void setNightTime() {
        World world = Bukkit.getWorld(CIRCLE_WORD_NAME);
        if (world != null) {
            world.setTime(NIGHT_TIME);
        }
    }

    public static void removeAboveY(Location center, int minY) {
        World world = Bukkit.getWorld(CIRCLE_WORD_NAME);
        int radius = 15; // Sicherheitsradius – optimierbar
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = minY + 1; y < world.getMaxHeight(); y++) {
                    var block = world.getBlockAt(center.getBlockX() + x, y, center.getBlockZ() + z);
                    if (!block.getType().isAir()) {
                        block.setType(Material.AIR);
                    }
                }
            }
        }
    }

    public static void removeBlocksAbovePlayer(Player player, Location center) {
        var world = player.getWorld();

        if (center == null) return;

        int radius = 5;
        int maxY = world.getMaxHeight();

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = PLATFORM_Y + 1; y < maxY; y++) {
                    var block = world.getBlockAt(center.getBlockX() + x, y, center.getBlockZ() + z);
                    if (!block.getType().isAir()) {
                        block.setType(Material.AIR);
                    }
                }
            }
        }
    }


}
