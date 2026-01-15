package de.pano.circlesurvivalplugin.config;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;

import java.util.Random;

public class CleanFlatChunkGenerator extends ChunkGenerator {

    @Override
    public ChunkData generateChunkData(World world, Random random, int chunkX, int chunkZ, BiomeGrid biome) {
        ChunkData data = createChunkData(world);

        // z.B. Layer 0-59 Luft (nichts), 60 Stein, 61 weißer Beton
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                data.setBlock(x, 60, z, Material.STONE);
                data.setBlock(x, 61, z, Material.WHITE_CONCRETE);
            }
        }

        return data;
    }
}