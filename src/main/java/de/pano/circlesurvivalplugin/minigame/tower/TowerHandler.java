package de.pano.circlesurvivalplugin.minigame.tower;

import de.pano.circlesurvivalplugin.event.MinigameEventHandler;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerDropItemEvent;

public class TowerHandler implements MinigameEventHandler {
    private final TowerService towerService;

    public TowerHandler(TowerService towerService) {
        this.towerService = towerService;
    }

    @Override
    public void startGame() {
        towerService.startGame();
    }

    @Override
    public void stopGame() {
        towerService.stopGame();
    }

    @Override
    public void onBlockPlace(BlockPlaceEvent event) {
        towerService.onBlockEvent(event.getPlayer());
    }

    @Override
    public void onDrop(PlayerDropItemEvent event) {
        towerService.onBlockEvent(event.getPlayer());
    }
}
