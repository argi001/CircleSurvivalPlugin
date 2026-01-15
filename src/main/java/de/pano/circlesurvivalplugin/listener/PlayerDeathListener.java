package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.core.GameDeathEnum;
import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerDeathListener implements Listener {
    private final GameState gameState;

    public PlayerDeathListener(GameState gameState) {
        this.gameState = gameState;

    }

    @EventHandler
    public void inPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getPlayer();
        gameState.setPlayerDead(player, GameDeathEnum.DEATH);
        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        var player = event.getPlayer();
        if (LuckPermsUtils.isAdmin(player.getUniqueId())) {
            var world = Bukkit.getWorld(WorldUtils.CIRCLE_WORD_NAME);
            event.setRespawnLocation(new Location(world, 7.0, 61, 7.0));
            WorldUtils.clearInv(player);
            return;
        }
        if (gameState.isPlayerRevive(event.getPlayer())) {
            var respawnLoc = gameState.getCenterByRevivedPlayer(event.getPlayer());
            if (respawnLoc != null) {
                event.setRespawnLocation(respawnLoc);
                return;
            }
        }
        event.getPlayer().kick(Component.text("Respawn Location nicht gültig. Join erneut!", NamedTextColor.RED));
    }
}