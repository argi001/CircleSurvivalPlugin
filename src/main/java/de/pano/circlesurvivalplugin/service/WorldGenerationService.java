package de.pano.circlesurvivalplugin.service;

import de.pano.circlesurvivalplugin.config.VoidGenerator;
import org.bukkit.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

public class WorldGenerationService {
    public final static String WORLD_NAME = "circle_world";

    public WorldGenerationService() {
    }

    public void createCircleWorld() {
        WorldCreator creator = new WorldCreator(WORLD_NAME);
        creator.generator(new VoidGenerator());
        creator.type(WorldType.FLAT); // Flat oder NORMAL ist egal bei CustomGenerator
        creator.generateStructures(false);
        World world = creator.createWorld();

        if (world != null) {

            world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
            world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
            world.setTime(6000);
            world.setDifficulty(Difficulty.NORMAL);

            // Spawn genau in der Mitte der Plattform
            world.setSpawnLocation(new Location(world, 8, 61, 8));

            // Gutes Wetter erzwingen
            world.setStorm(false);
            world.setThundering(false);
            world.setClearWeatherDuration(11200);
        }
    }

    public void deleteWorldFolder() {
        File worldFolder = new File(Bukkit.getWorldContainer(), WORLD_NAME);
        if (!worldFolder.exists()) return;

        World existingWorld = Bukkit.getWorld(WORLD_NAME);
        if (existingWorld != null) {
            Bukkit.unloadWorld(existingWorld, false);
        }

        try {
            Files.walk(worldFolder.toPath())
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
