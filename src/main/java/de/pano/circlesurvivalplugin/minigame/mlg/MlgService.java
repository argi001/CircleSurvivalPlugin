package de.pano.circlesurvivalplugin.minigame.mlg;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.service.RandomizerService;
import de.pano.circlesurvivalplugin.util.FireWorkUtils;
import de.pano.circlesurvivalplugin.util.TeleportUtils;
import de.pano.circlesurvivalplugin.util.TitleUtils;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class MlgService {
    private static final Double HOME_Y_COORDINATE = 61d;
    private final GameState gameState;
    private final RandomizerService randomizerService;
    private final Plugin plugin;
    private final MlgMaterials materials;
    private final int height;
    private List<Player> mlgPlayer = new ArrayList<>();
    private BukkitTask mlgMonitor;


    public MlgService(GameState gameState, RandomizerService randomizerService, Plugin plugin, MlgMaterials materials, int height) {
        this.gameState = gameState;
        this.randomizerService = randomizerService;
        this.plugin = plugin;
        this.materials = materials;
        this.height = height;
    }

    public void startGame() {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "screeneffect fullscreen BLACK 5 40 30 freeze all");
        mlgPlayer = new ArrayList<>(gameState.getAllAlivePlayer());
        mlgPlayer.forEach(player -> {
            player.setAllowFlight(true);
            player.setFlying(true);
            buildPlatform(gameState.getLocationByPlayer(player), height, Material.DIAMOND_BLOCK);
        });
        Bukkit.getScheduler().runTaskLater(plugin, this::teleportPlayerAndGiveItem, 20);
        Bukkit.getScheduler().runTaskLater(plugin, this::startMlgMonitor, 30);
    }

    protected void teleportPlayerAndGiveItem() {
        gameState.getAllAlivePlayer().forEach(player -> {
            TeleportUtils.safeTeleport(player, gameState.getLocationByPlayer(player).clone().add(0, height + 1, 0));
            WorldUtils.healPlayer(player);
            player.getInventory().addItem(ItemStack.of(materials.getItem(), 1));
            player.setFlying(false);
            player.setAllowFlight(false);
        });
    }

    public void buildPlatform(Location center, int height, Material material) {
        World world = center.getWorld();
        int centerX = center.getBlockX();
        int centerZ = center.getBlockZ();

        for (int x = -1; x <= 2; x++) {
            for (int z = -1; z <= 2; z++) {
                int blockX = centerX + x;
                int blockZ = centerZ + z;
                Location blockLoc = new Location(world, blockX, height + HOME_Y_COORDINATE - 1, blockZ);
                world.getBlockAt(blockLoc).setType(material);
            }
        }
    }

    public void stopGame() {
        randomizerService.removeBlocksAboveY(60);
        mlgPlayer.clear();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            gameState.getAllAlivePlayer().forEach(WorldUtils::clearInvAndHeal);
            Bukkit.getOnlinePlayers().forEach(player -> {
                TitleUtils.sendTitle(player, "Challenge Ende", "Du hast es Geschafft!", "#2ecc71");
            });
        }, 200);
        mlgMonitor.cancel();
    }

    private void startMlgMonitor() {
        mlgMonitor = new BukkitRunnable() {
            @Override
            public void run() {
                Iterator<Player> it = mlgPlayer.iterator();
                while (it.hasNext()) {
                    Player player = it.next();
                    double y = player.getLocation().getY();

                    if (gameState.isPlayerDead(player)) {
                        it.remove();
                        continue;
                    }

                    if (y <= HOME_Y_COORDINATE && y > HOME_Y_COORDINATE - 1) {
                        endMlgForPlayer(player);
                        it.remove();
                    }
                }

                if (mlgPlayer.isEmpty()) {
                    MiniGameManager.stopMlg();
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 20L, 20L); // startet nach 1s, dann jede Sekunde
    }

    private void endMlgForPlayer(Player player) {
        FireWorkUtils.spawnFancyFirework(player.getLocation());
        WorldUtils.clearInv(player);
        TitleUtils.sendTitle(player, "MLG geschafft!", "Du hast überlebt!", "#2ecc71");
        mlgPlayer.remove(player);
    }

    public void onPlayerBucketEmpty(PlayerBucketEmptyEvent event) {
        var loc = event.getBlockClicked().getLocation();
        if (loc.getY() > HOME_Y_COORDINATE + 2) {
            Material mat = event.getBucket();
            if (mat == Material.WATER_BUCKET || mat == Material.LAVA_BUCKET) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(Component.text("Wasser platzieren ist hier verboten", NamedTextColor.RED));
            }
        }
    }
}
