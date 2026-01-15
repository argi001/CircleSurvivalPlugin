package de.pano.circlesurvivalplugin.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class PlatformBuilder {

    private static final int CLEAR_RADIUS = 300;
    public static final int PLATFORM_Y = 60;


    public static void buildPlayerPlatform(World world, Location center, int size) {
        int radius = size / 2;
        int y = PLATFORM_Y;

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);
                int blockX = center.getBlockX() + x;
                int blockZ = center.getBlockZ() + z;

                Material material;

                if (distance >= radius - 0.3 && distance <= radius + 0.3) {
                    // Rand (runder Kreis)
                    material = Material.RED_CONCRETE;
                } else if (x == 0 || z == 0) {
                    // Kreuz in der Mitte
                    material = Material.WHITE_WOOL;
                } else if (distance < radius - 0.3) {
                    // Innenbereich
                    material = Material.WHITE_CONCRETE;
                } else {
                    continue; // außerhalb der Plattform
                }

                world.getBlockAt(blockX, y, blockZ).setType(material);
            }
        }

        int cx = center.getBlockX();
        int cz = center.getBlockZ();

        int[][] extraRed = {
                {-4, -2}, {-4, 2}, {4, -2}, {4, 2},
                {-2, -4}, {2, -4}, {-2, 4}, {2, 4},
                {3, 2}, {3, -2}, {-3, 2}, {-3, -2},
                {2, 3}, {2, -3}, {-2, 3}, {-2, -3},
        };

        for (int[] offset : extraRed) {
            int dx = offset[0];
            int dz = offset[1];
            world.getBlockAt(cx + dx, y, cz + dz).setType(Material.RED_CONCRETE);
        }

    }

    public static void clearAllPlatforms(World world) {
        Bukkit.getLogger().info("Plattformen werden gelöscht...");

        Material[] platformMaterials = new Material[]{
                Material.RED_CONCRETE,
                Material.WHITE_CONCRETE,
                Material.WHITE_WOOL,
        };

        Set<Material> platformMaterialSet = new HashSet<>(Arrays.asList(platformMaterials));

        for (int x = -CLEAR_RADIUS; x <= CLEAR_RADIUS; x++) {
            for (int z = -CLEAR_RADIUS; z <= CLEAR_RADIUS; z++) {
                Location loc = new Location(world, x, PLATFORM_Y, z);
                Material mat = loc.getBlock().getType();
                if (platformMaterialSet.contains(mat)) {
                    loc.getBlock().setType(Material.AIR, false);
                }
            }
        }

        Bukkit.getLogger().info("Plattformen gelöscht.");
    }
}