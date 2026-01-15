package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.core.GameState;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.List;

public class BlockBreakListener implements Listener {
    private final static List<Material> PLATTFORM_MATERIAL = List.of(Material.WHITE_CONCRETE, Material.WHITE_WOOL, Material.RED_CONCRETE, Material.YELLOW_WOOL, Material.GOLD_BLOCK, Material.YELLOW_CONCRETE);
    private final GameState gameState;

    public BlockBreakListener(GameState gameState) {
        this.gameState = gameState;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        final var targetPlayer = gameState.getAllAlivePlayer().stream().filter(player -> player.getUniqueId().equals(event.getPlayer().getUniqueId())).findFirst();
        if (targetPlayer.isEmpty()) return;
        if (event.getBlock().getLocation().getY() > 60) return;
        if (!PLATTFORM_MATERIAL.contains(event.getBlock().getBlockData().getMaterial())) return;
        event.setCancelled(true);
    }


}
