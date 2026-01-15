package de.pano.circlesurvivalplugin.minigame.shooter;

import de.pano.circlesurvivalplugin.core.GameDeathEnum;
import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShooterService {

    private final GameState gameState;
    private final Map<UUID, Location> targetBlockLocations = new HashMap<>();

    public ShooterService(GameState gameState) {
        this.gameState = gameState;
    }

    public void startGame() {
        for (UUID uuid : gameState.getPlayerCenters().keySet()) {
            var player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                WorldUtils.healPlayer(player);
                player.getInventory().addItem(ItemStack.of(Material.ARROW, 1));
                player.getInventory().addItem(ItemStack.of(Material.BOW, 1));

                Location center = gameState.getPlayerCenters().get(uuid).clone();
                center.setY(center.getWorld().getHighestBlockYAt(center) + 1); // 1 Block über dem Boden

                Block block = center.getBlock();
                block.setType(Material.TARGET);
                targetBlockLocations.put(uuid, block.getLocation());

                block.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, block.getLocation().add(0.5, 0.5, 0.5), 50);
                block.getWorld().playSound(block.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1.5f);
            }
        }
    }

    public void endGame() {
        for (Location loc : targetBlockLocations.values()) {
            Block block = loc.getBlock();
            if (block.getType() == Material.TARGET) {
                block.setType(Material.AIR);
            }
        }
        targetBlockLocations.clear();
        for (UUID uuid : gameState.getPlayerCenters().keySet()) {
            var player = Bukkit.getPlayer(uuid);
            WorldUtils.clearInvAndHeal(player);
        }
    }

    public void handleProjectileLaunch(ProjectileLaunchEvent event) {
        // z.B. Trail-Logik, falls gewünscht
    }

    public void handleProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Arrow arrow)) return;
        if (event.getHitBlock() == null) return;
        Block hitBlock = event.getHitBlock();
        ProjectileSource shooter = arrow.getShooter();
        Player shooterPlayer = (shooter instanceof Player) ? (Player) shooter : null;

        if (hitBlock.getType() == Material.TARGET) {
            // Treffer auf Ziel erkannt
            Location hit = hitBlock.getLocation();

            // Optional: Spieler ermitteln, dem dieses Target gehört
            for (Map.Entry<UUID, Location> entry : targetBlockLocations.entrySet()) {
                if (entry.getValue().equals(hit)) {
                    Player owner = Bukkit.getPlayer(entry.getKey());
                    if (owner != null) {
                        assert shooterPlayer != null;
                        gameState.setPlayerDead(owner, GameDeathEnum.SHOOTER, shooterPlayer.getName());
                        shooterPlayer.playSound(shooterPlayer.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, 1f, 0.6f);
                        hit.getWorld().spawnParticle(Particle.CRIT, hit.add(0.5, 1.5, 0.5), 20);
                    }
                }
            }


        }
    }
}
