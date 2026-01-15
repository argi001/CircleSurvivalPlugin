package de.pano.circlesurvivalplugin.service;

import de.pano.circlesurvivalplugin.core.GameDeathEnum;
import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class DistanceCheckService {

    private final GameState gameState;
    private final PlattformService plattformService;
    private final Plugin plugin;
    private final ChatUserService chatUserService;

    public DistanceCheckService(GameState gameState, PlattformService plattformService, Plugin plugin, ChatUserService chatUserService) {
        this.gameState = gameState;
        this.plattformService = plattformService;
        this.plugin = plugin;
        this.chatUserService = chatUserService;
    }

    public void startCircleCheck() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (LuckPermsUtils.isAdmin(p.getUniqueId())) continue;
                    if (!p.getWorld().getName().equals(WorldGenerationService.WORLD_NAME)) teleportPlayer(p);
                    Location current = p.getLocation();
                    Block block = current.clone().subtract(0, 1, 0).getBlock();

                    if (block.getType() == Material.RED_CONCRETE) {
                        gameState.setPlayerDead(p, GameDeathEnum.CIRCLE);
                    }
                }
            }
        }.runTaskTimer(plugin, 20, 5); // 1 Sekunde Delay, dann alle 0.5s
    }

    private void teleportPlayer(Player player) {
        if (gameState.isPlayerAlive(player.getUniqueId())) {
            plattformService.assignNextFreePlatform(player);
        } else {
            player.kick(Component.text("Du wurdest eleminiert!", TextColor.fromHexString("#e74c3c")));
        }
    }


}
