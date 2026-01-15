package de.pano.circlesurvivalplugin.minigame.monster;

import de.pano.circlesurvivalplugin.event.MinigameEventHandler;
import org.bukkit.event.player.PlayerInteractEvent;

public class MonsterHandler implements MinigameEventHandler {
    private final MonsterService monsterService;

    public MonsterHandler(MonsterService monsterService) {
        this.monsterService = monsterService;
    }

    @Override
    public void onPlayerInteractEvent(PlayerInteractEvent event) {
        monsterService.onInteract(event);
    }

    @Override
    public void startGame() {
        monsterService.startGame();
    }

    @Override
    public void stopGame() {
        monsterService.stopGame();
    }
}
