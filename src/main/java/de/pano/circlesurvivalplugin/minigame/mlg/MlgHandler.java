package de.pano.circlesurvivalplugin.minigame.mlg;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.event.MinigameEventHandler;
import de.pano.circlesurvivalplugin.service.RandomizerService;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.plugin.Plugin;

public class MlgHandler implements MinigameEventHandler {
    private final MlgService service;

    public MlgHandler(GameState gameState, MlgMaterials material, int height, Plugin plugin, RandomizerService randomizerService) {
        this.service = new MlgService(gameState,randomizerService, plugin, material, height);
    }

    @Override
    public void onPlayerBucketEmpty(PlayerBucketEmptyEvent event) {
        service.onPlayerBucketEmpty(event);
    }

    @Override
    public void startGame() {
        service.startGame();
    }

    @Override
    public void stopGame() {
        service.stopGame();
    }
}
