package de.pano.circlesurvivalplugin.minigame.pvp;

import de.pano.circlesurvivalplugin.event.MinigameEventHandler;
import org.bukkit.event.player.PlayerInteractEvent;

public class PvpHandler implements MinigameEventHandler {
    private final PvpService pvpService;

    public PvpHandler(PvpService pvpService) {
        this.pvpService = pvpService;
    }

    @Override
    public void startGame() {
        pvpService.startGame();
    }

    @Override
    public void stopGame() {
        pvpService.stopGame();
    }

    @Override
    public void onPlayerInteractEvent(PlayerInteractEvent event) {
        pvpService.onInteract(event);
    }

}
