package de.pano.circlesurvivalplugin.minigame.ego;

import de.pano.circlesurvivalplugin.event.MinigameEventHandler;
import dev.lone.itemsadder.api.Events.FurnitureInteractEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class EgoHandler implements MinigameEventHandler {
    private final EgoService egoService;

    public EgoHandler(EgoService egoService) {
        this.egoService = egoService;
    }

    @Override
    public void startGame() {
        egoService.startGame();
    }

    @Override
    public void stopGame() {
        egoService.stopGame();
    }

    @Override
    public void onFurnitureInteract(FurnitureInteractEvent event) {
        final var furniture = event.getFurniture();
        String id = furniture.getNamespacedID();
        if ("pgeneric:vote_terminal_yes".equals(id)) {
            egoService.voted(event.getPlayer(), true, furniture.getEntity().getLocation());
        } else if ("pgeneric:vote_terminal_no".equals(id)) {
            egoService.voted(event.getPlayer(), false, furniture.getEntity().getLocation());
        }
    }

    @Override
    public void onPlayerMoveEvent(PlayerMoveEvent event) {
        egoService.onPlayerMove(event);
    }

    @Override
    public void onPlayerInteractEvent(PlayerInteractEvent event) {
        egoService.onInteract(event);
    }
}
