package de.pano.circlesurvivalplugin.minigame.tower;

import de.pano.circlesurvivalplugin.core.GameDeathEnum;
import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.util.TeleportUtils;
import de.pano.circlesurvivalplugin.util.TimerUtil;
import de.pano.circlesurvivalplugin.util.TitleUtils;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

import static org.bukkit.Bukkit.getLogger;
import static org.bukkit.Material.*;

public class TowerService {
    private final static List<Material> SAVE_BLOCKS = List.of(WHITE_CONCRETE, REDSTONE_BLOCK, STRIPPED_CHERRY_LOG, RED_WOOL, STONE, BONE_BLOCK);
    private final static int PLAUSIBILITY = 15;
    private static final int GAME_DURATION_SECONDS = 300;
    private static final double ELIMINATION_PERCENTAGE = 30.0;
    private static final double WINNER_PERCENTAGE = 70.0;
    private static final int MAX_BUILD_HEIGHT = 319;

    private final GameState gameState;
    private final Plugin plugin;
    private BukkitRunnable gameTimer;
    private final Set<UUID> reachedHeight = new HashSet<>();
    private List<Player> totalPlayer = new ArrayList<>();

    public TowerService(GameState gameState, Plugin plugin) {
        this.gameState = gameState;
        this.plugin = plugin;
    }

    public void startGame() {
        final var players = gameState.getAllAlivePlayer();
        totalPlayer = new ArrayList<>(players);
        players.forEach(player -> {
            WorldUtils.healPlayer(player);
            player.getInventory().setItemInMainHand(getSaveBlock());
        });
        startGameTimer();
    }

    public void stopGame() {
        getLogger().info("Stopping Tower now!...");
        cleanup();
    }

    public void onBlockEvent(Player player) {
        player.getInventory().setItemInMainHand(getRandomItem());
    }

    private ItemStack getRandomItem() {
        Random rand = new Random();
        final var randInt = rand.nextInt(PLAUSIBILITY);
        if (randInt == 1) {
            return getDeadBlock();
        }
        return getSaveBlock();
    }

    private ItemStack getSaveBlock() {
        final var rand = new Random();
        int randomIndex = rand.nextInt(SAVE_BLOCKS.size());
        return ItemStack.of(SAVE_BLOCKS.get(randomIndex), 1);
    }

    private ItemStack getDeadBlock() {
        return ItemStack.of(RED_CONCRETE, 1);
    }

    private void startGameTimer() {
        gameTimer = new BukkitRunnable() {
            int secondsLeft = GAME_DURATION_SECONDS;

            @Override
            public void run() {
                List<Player> alive = gameState.getAllAlivePlayer();
                if (alive.isEmpty()) {
                    MiniGameManager.stopTower();
                    cancel();
                    return;
                }

                // ActionBar mit Zeit anzeigen
                for (Player player : alive) {
                    player.sendActionBar("\u00a7eZeit: " + TimerUtil.formatTime(secondsLeft));
                }
                gameState.getAllOnlineAdmins().forEach(player -> {
                    player.sendActionBar("\u00a7eZeit: " + TimerUtil.formatTime(secondsLeft));
                });

                // Prüfen: 1. Maxhöhe erreicht?
                List<Player> maxHeightPlayers = new ArrayList<>(alive.stream()
                        .filter(p -> p.getLocation().getBlockY() >= MAX_BUILD_HEIGHT)
                        .toList());
                maxHeightPlayers.forEach(player -> {
                    reachedHeight.add(player.getUniqueId());
                    TitleUtils.sendTitle(player, "Du bist sicher!", "Du hast die maximale Bauhöhe erreicht.", "#1abc9c");
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
                    cleanUpPlayer(player);
                    getLogger().info(player.getName() + " hat es geschafft: " + reachedHeight.size());
                });
                if (((double) (reachedHeight.size()) / alive.size()) * 100 >= WINNER_PERCENTAGE) {
                    // 70% oder mehr haben Maxhöhe erreicht => Rest stirbt
                    alive.forEach(player -> {
                        if (!reachedHeight.contains(player.getUniqueId())) {
                            gameState.setPlayerDead(player, GameDeathEnum.TOWER);
                            getLogger().info(player.getName() + " War zu Langsam und wurde eliminiert! Reached: " + reachedHeight.size());
                            player.sendMessage("\u00a7cDu warst zu langsam und hast die Bauhöhe nicht erreicht.");
                        }
                    });
                    MiniGameManager.stopTower();
                    cancel();
                    return;
                }

                // Prüfen: 2. 30% schon tot?
                int total = totalPlayer.size();
                int dead = (int) total - alive.size();
                if (((double) dead / total) * 100 >= ELIMINATION_PERCENTAGE) {
                    // 30% schon tot => Spiel beenden
                    alive.forEach(p -> p.sendMessage("\u00a7aDu hast überlebt, weil genug andere gestorben sind!"));
                    gameState.getAllOnlineAdmins().forEach(admin -> admin.sendMessage(Component.text("Das Spiel ist vorbei mehr als 70% sind bereits tot", NamedTextColor.GREEN)));
                    MiniGameManager.stopTower();
                    cancel();
                    return;
                }

                // Prüfen: 3. Zeit vorbei?
                if (secondsLeft <= 0) {
                    eliminateLowestPlayers(alive);
                    MiniGameManager.stopTower();
                    cancel();
                    return;
                }

                secondsLeft--;
            }
        };
        gameTimer.runTaskTimer(plugin, 20L, 20L);
    }

    private void cleanup() {
        returnPlayersToPlatformSafely();
        removeBlocksAboveY(60);
        gameTimer.cancel();
        reachedHeight.clear();
        totalPlayer.clear();
        Bukkit.getOnlinePlayers().forEach(WorldUtils::clearInvAndHeal);
    }

    private void removeBlocksAboveY(int minY) {
        for (Location center : gameState.getAllPlayerCenters().values()) {
            if (center == null) continue;
            int radius = 10;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    for (int y = minY + 1; y < center.getWorld().getMaxHeight(); y++) {
                        var block = center.getWorld().getBlockAt(center.getBlockX() + x, y, center.getBlockZ() + z);
                        if (!block.getType().isAir()) {
                            block.setType(Material.AIR);
                        }
                    }
                }
            }
        }
    }

    private void eliminateLowestPlayers(List<Player> players) {
        List<Player> sorted = new ArrayList<>(players);
        sorted.sort(Comparator.comparingInt(p -> p.getLocation().getBlockY()));

        int eliminateCount = (int) Math.ceil(sorted.size() * (ELIMINATION_PERCENTAGE / 100.0));
        List<Player> toEliminate = sorted.subList(0, eliminateCount);

        for (Player player : players) {
            if (toEliminate.contains(player)) {
                gameState.setPlayerDead(player, GameDeathEnum.TOWER);
                player.sendMessage("\u00a7cDu warst zu niedrig – eliminiert!");
            } else {
                player.sendMessage("\u00a7aDu hast überlebt!");
            }
        }
    }

    private void returnPlayersToPlatformSafely() {
        for (UUID uuid : gameState.getPlayerCenters().keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnline()) continue;
            if (!gameState.isPlayerAlive(uuid)) continue;
            cleanUpPlayer(player);
        }
    }

    private void cleanUpPlayer(Player player) {
        Location center = gameState.getPlayerCenters().get(player.getUniqueId()).clone();
        Location safeLoc = findSafeLocationAroundCenter(center);
        TeleportUtils.safeTeleport(player, safeLoc);
        WorldUtils.removeBlocksAbovePlayer(player, center);
    }

    private Location findSafeLocationAroundCenter(Location center) {
        World world = center.getWorld();
        int baseX = center.getBlockX();
        int y = 61;
        int baseZ = center.getBlockZ();

        for (int radius = 0; radius <= 5; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int x = baseX + dx;
                    int z = baseZ + dz;

                    Location feet = new Location(world, x, y, z);
                    Location head = feet.clone().add(0, 1, 0);

                    if (feet.getBlock().isPassable() && head.getBlock().isPassable()) {
                        return feet.add(0.5, 0, 0.5);
                    }
                }
            }
        }

        return new Location(world, baseX + 0.5, y + 10, baseZ + 0.5);
    }
}
