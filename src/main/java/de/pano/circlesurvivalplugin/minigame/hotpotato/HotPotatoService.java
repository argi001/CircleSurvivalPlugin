package de.pano.circlesurvivalplugin.minigame.hotpotato;

import de.pano.circlesurvivalplugin.core.GameDeathEnum;
import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import de.pano.circlesurvivalplugin.util.TimerUtil;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class HotPotatoService {
    private final Set<UUID> playersWithBomb = new HashSet<>();
    private static final int GAME_DURATION_SECONDS = 300; // 5 Minuten
    private final Plugin plugin;
    private final GameState gameState;
    private BukkitRunnable gameTimer;
    private final int tntCount;

    public HotPotatoService(Plugin plugin, GameState gameState, int tntCount) {
        this.plugin = plugin;
        this.gameState = gameState;
        this.tntCount = tntCount;
    }

    public void startGame(List<Player> participants) {
        participants.forEach(player -> player.getInventory().clear());

        List<Player> bombPlayers = getRandomPlayers(tntCount, participants);
        for (Player player : bombPlayers) {
            giveTntBomb(player);
            player.sendMessage("§aDu hast das TNT erhalten! Treffe einen anderen Spieler, um es loszuwerden!");
            player.playSound(player, Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 1, 0.6f);
            player.setGlowing(true);
        }
        startGameTimer();
    }

    public void endGame() {
        Bukkit.getOnlinePlayers().stream()
                .filter(Objects::nonNull)
                .forEach(player -> {
                    player.sendActionBar("");
                    WorldUtils.clearInvAndHeal(player);
                    player.setGlowing(false);

                });
        playersWithBomb.clear();
        gameTimer.cancel();
    }

    public void handleProjectileLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Snowball snowball)) return;
        if (!(snowball.getShooter() instanceof Player player)) return;

        // Nur wenn Spieler aktuell das TNT hat
        if (!playersWithBomb.contains(player.getUniqueId())) return;

        // Trail starten
        startParticleTrail(snowball, player);
    }

    public void handleProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball snowball)) return;
        if (!(snowball.getShooter() instanceof Player shooter)) return;
        if (!(event.getHitEntity() instanceof Player hitPlayer)) return;
        if (LuckPermsUtils.isAdmin(hitPlayer.getUniqueId())) {
            shooter.playSound(shooter, Sound.ENTITY_VILLAGER_NO, 1, 0.6f);
            return;
        }
        if (shooter.getUniqueId().equals(hitPlayer.getUniqueId())) {
            shooter.playSound(shooter, Sound.ENTITY_VILLAGER_NO, 1, 0.6f);
            return;
        }

        //Wenn Hitter bereits ein TNT hat kann er nicht noch eins bekommen
        if (playersWithBomb.contains(hitPlayer.getUniqueId())) {
            shooter.playSound(shooter, Sound.ENTITY_VILLAGER_NO, 1, 0.6f);
            return;
        }

        // TNT weitergeben
        giveTntBomb(hitPlayer);
        playersWithBomb.remove(shooter.getUniqueId());

        hitPlayer.sendMessage("§aDu hast das TNT erhalten! Treffe einen anderen Spieler, um es loszuwerden!");
        hitPlayer.playSound(hitPlayer, Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 1, 0.6f);
        hitPlayer.setGlowing(true);

        shooter.sendMessage("§aDu hast das TNT weitergegeben!");
        shooter.playSound(shooter, Sound.BLOCK_NOTE_BLOCK_PLING, 1, 0.1f);
        shooter.sendActionBar("");
        shooter.setGlowing(false);
    }

    private void startGameTimer() {
        // Optional: ActionBar für alle TNT-Spieler
        gameTimer = new BukkitRunnable() {
            int secondsLeft = GAME_DURATION_SECONDS;

            @Override
            public void run() {
                if (secondsLeft <= 0) {
                    eliminateRemainingBombPlayers();
                    cancel();
                    return;
                }

                // Optional: ActionBar für alle TNT-Spieler
                for (UUID uuid : playersWithBomb) {
                    Player p = Bukkit.getPlayer(uuid);
                    if (p != null) {
                        p.sendActionBar("§cDu hast das TNT! §7Du musst es Los werden");
                    }
                }
                gameState.getAllOnlineAdmins().forEach(player -> {
                    player.sendActionBar("§cDas TNT explodiert in: §e" + TimerUtil.formatTime(secondsLeft));
                });

                secondsLeft--;
            }
        };
        gameTimer.runTaskTimer(plugin, 20L, 20L); // jede Sekunde
    }


    private void eliminateRemainingBombPlayers() {
        for (UUID uuid : playersWithBomb) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                gameState.setPlayerDead(player, GameDeathEnum.TNT);
                player.getWorld().createExplosion(player.getLocation(), 2.5F, false, false, player);

            }
        }
        playersWithBomb.clear();
    }

    private void startParticleTrail(Projectile projectile, Player shooter) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (projectile.isDead() || !projectile.isValid()) {
                    // TNT zurückgeben nur wenn Werfer es noch hatte
                    if (playersWithBomb.contains(shooter.getUniqueId())) {
                        giveTntBomb(shooter);
                        shooter.playSound(shooter, Sound.ENTITY_VILLAGER_NO, 1, 0.6f);
                    }
                    cancel();
                    return;
                }
                Location loc = projectile.getLocation();
                if (loc.getY() < 40) {
                    if (playersWithBomb.contains(shooter.getUniqueId())) {
                        giveTntBomb(shooter);
                        shooter.playSound(shooter, Sound.ENTITY_VILLAGER_NO, 1, 0.6f);
                    }
                    cancel();
                    return;
                }
                projectile.getWorld().spawnParticle(
                        Particle.DUST, loc, 3,
                        new Particle.DustOptions(Color.RED, 1.5F)
                );
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void giveTntBomb(Player player) {
        CustomStack tnt = CustomStack.getInstance("pgeneric:tnt_bomb");
        if (tnt != null) {
            player.getInventory().addItem(tnt.getItemStack());
            playersWithBomb.add(player.getUniqueId());
        } else {
            player.sendMessage("§cFehler beim Laden des TNT-Items!");
        }
    }

    private List<Player> getRandomPlayers(int amount, List<Player> pool) {
        List<Player> copy = new ArrayList<>(pool);
        Collections.shuffle(copy);
        return copy.subList(0, Math.min(amount, copy.size()));
    }
}