package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.service.PlattformService;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import de.pano.circlesurvivalplugin.util.PlatformBuilder;
import de.pano.circlesurvivalplugin.util.TeleportUtils;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;

import static org.bukkit.Bukkit.getLogger;

public class RegroupCommand implements CommandExecutor {
    private final GameState gameState;
    private final JavaPlugin plugin;
    private final PlattformService plattformService;

    public RegroupCommand(JavaPlugin plugin, GameState gameState, PlattformService plattformService) {
        this.plugin = plugin;
        this.gameState = gameState;
        this.plattformService = plattformService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "screeneffect fullscreen BLACK 10 50 30 freeze all");

        sender.sendMessage("§aPlattformen werden neu verteilt...");
        Bukkit.getScheduler().runTask(plugin, this::setPlayerFly);
        Bukkit.getScheduler().runTaskLater(plugin, this::deletePlattform, 20);
        Bukkit.getScheduler().runTaskLater(plugin, this::createPlatforms, 30);
        Bukkit.getScheduler().runTaskLater(plugin, this::movePlayerTooEmptyPlatform, 50);
        return true;
    }

    private void deletePlattform() {
        World world = Bukkit.getWorld(WorldUtils.CIRCLE_WORD_NAME);
        if (world == null) return;
        PlatformBuilder.clearAllPlatforms(world);
    }

    private void createPlatforms() {
        int size = gameState.getAllAlivePlayer().size();
        getLogger().info("Creating now " + size + " Plattforms");
        plattformService.generatePlatforms(gameState.getAllAlivePlayer().size(), true);
    }

    private void setPlayerFly() {
        gameState.getAllAlivePlayer().stream()
                .filter(player -> !LuckPermsUtils.isAdmin(player.getUniqueId()))
                .forEach(player -> {
                    player.setAllowFlight(true);
                    player.setFlying(true);
                    player.teleport(player.getLocation().clone().add(0, 10, 0));
                });
    }

    private void movePlayerTooEmptyPlatform() {
        final var players = new ArrayList<>(gameState.getAllAlivePlayer());
        gameState.getAllPlayerCenters().clear();
        players.forEach(plattformService::assignNextFreePlatform);
    }

}
