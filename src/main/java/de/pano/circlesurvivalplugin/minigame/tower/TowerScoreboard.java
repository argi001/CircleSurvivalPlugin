package de.pano.circlesurvivalplugin.minigame.tower;

import de.pano.circlesurvivalplugin.core.GameState;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

public class TowerScoreboard {
    private final GameState gameState;
    private final Plugin plugin;
    private BukkitRunnable task;

    public TowerScoreboard(GameState gameState, Plugin plugin) {
        this.gameState = gameState;
        this.plugin = plugin;
    }

    public void start() {
        task = new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : gameState.getAllAlivePlayer()) {
                    updateScoreboard(player);
                }
            }
        };
        task.runTaskTimer(plugin, 0L, 20L); // alle 2 Sekunden
    }

    public void stop() {
        if (task != null) task.cancel();
    }

    private void updateScoreboard(Player player) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) return;

        Scoreboard board = manager.getNewScoreboard();
        Objective obj = board.registerNewObjective("tower_height", "dummy", "§6§lHöhe");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        obj.getScore("§7Deine Y-Höhe:").setScore(player.getLocation().getBlockY());

        player.setScoreboard(board);
    }


}
