package de.pano.circlesurvivalplugin.config;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;

import java.util.Random;

public class VoidGenerator extends ChunkGenerator {

    @Override
    public ChunkData generateChunkData(World world, Random random, int chunkX, int chunkZ, BiomeGrid biome) {
        ChunkData data = createChunkData(world);

        // Nur zentraler Chunk (0,0)
        if (chunkX == 0 && chunkZ == 0) {
            int radius = 7;
            int y = 60;

            for (int x = 0; x < 15; x++) {
                for (int z = 0; z < 15; z++) {
                    int worldX = x - radius;
                    int worldZ = z - radius;
                    double distance = Math.sqrt(worldX * worldX + worldZ * worldZ);

                    if (distance <= radius + 0.3 && distance >= radius - 0.3) {
                        data.setBlock(x, y, z, Material.GOLD_BLOCK); // Rand
                    } else if (x == radius || z == radius) {
                        data.setBlock(x, y, z, Material.YELLOW_WOOL); // Kreuz
                    } else if (distance < radius - 0.3) {
                        data.setBlock(x, y, z, Material.YELLOW_CONCRETE); // Innenbereich
                    }
                }
            }
        }

        return data;
    }
}