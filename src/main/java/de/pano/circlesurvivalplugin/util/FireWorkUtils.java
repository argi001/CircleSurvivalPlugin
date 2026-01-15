package de.pano.circlesurvivalplugin.util;

import org.bukkit.*;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class FireWorkUtils {


    public static void spawnFancyFirework(Location location) {
        Firework firework = location.getWorld().spawn(location, Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();

        meta.addEffect(FireworkEffect.builder()
                .withColor(Color.RED, Color.ORANGE, Color.YELLOW)
                .withFade(Color.FUCHSIA)
                .with(FireworkEffect.Type.BURST)
                .trail(true)
                .flicker(true)
                .build());

        meta.setPower(1 + new Random().nextInt(2)); // zufällige Höhe 1-2
        firework.setFireworkMeta(meta);
    }

    public static void celebrateWinner(Player player, Plugin plugin) {
        World world = player.getWorld();
        Location loc = player.getLocation();

        // 🎆 3 Feuerwerke in kurzem Abstand
        new BukkitRunnable() {
            int count = 0;

            @Override
            public void run() {
                if (count >= 3) {
                    cancel();
                    return;
                }

                spawnFancyFirework(loc);
                world.playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);
                count++;
            }
        }.runTaskTimer(plugin, 0L, 20L);


        world.spawnParticle(Particle.HAPPY_VILLAGER, loc, 30, 0.5, 1, 0.5);

        player.sendTitle(
                ChatColor.GOLD + "Du hast das Duell gewonnen!",
                ChatColor.GREEN + "Ehre, Ruhm und Stolz gehören dir!",
                10, 60, 20
        );
    }
}
