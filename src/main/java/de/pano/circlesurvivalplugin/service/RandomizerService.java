package de.pano.circlesurvivalplugin.service;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RandomizerService {
    private static final long RANDOMIZER_INTERVAL_TICKS = 30L * 20L; // 30 Sekunden
    private final Plugin plugin;
    private final GameState gameState;
    private BukkitRunnable randomizerTask;
    private final List<Material> validMaterials;
    private final Random random = new Random();

    public RandomizerService(Plugin plugin, GameState gameState) {
        this.plugin = plugin;
        this.gameState = gameState;

        // 1) Materialien filtern: nur solche, die als ItemStack funktionieren
        validMaterials = Stream.of(Material.values())
                .filter(Material::isItem)          // nur Items
                .filter(m -> m != Material.AIR)    // kein Luft-Item
                .collect(Collectors.toList());
    }

    public void startRandomizer() {
        if (randomizerTask != null && !randomizerTask.isCancelled()) return;

        randomizerTask = new BukkitRunnable() {
            @Override
            public void run() {
                gameState.getAllAlivePlayer().forEach(player -> {
                    Material mat = validMaterials.get(random.nextInt(validMaterials.size()));
                    player.getInventory().addItem(new ItemStack(mat, 1));
                });
            }
        };
        randomizerTask.runTaskTimer(plugin, 20L, RANDOMIZER_INTERVAL_TICKS);
    }

    public void stopRandomizer() {
        if (randomizerTask != null) {
            randomizerTask.cancel();
            randomizerTask = null;
        }
    }

    /**
     * Entfernt Blöcke oberhalb Y = minY in allen Spieler-Centers.
     */
    public void removeBlocksAboveY(int minY) {
        gameState.getAllPlayerCenters().values().forEach(loc -> {
            if (loc != null) {
                WorldUtils.removeAboveY(loc, minY);
            }
        });
        World world = Bukkit.getWorld(WorldUtils.CIRCLE_WORD_NAME);
        if (world != null) {
            world.getEntities().stream()
                    .filter(entity -> !entity.getType()
                            .equals(EntityType.PLAYER)).forEach(Entity::remove);
        }

    }
}
