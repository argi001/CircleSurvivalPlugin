package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.minigame.ego.EgoHandler;
import de.pano.circlesurvivalplugin.service.VoteService;
import dev.lone.itemsadder.api.CustomFurniture;
import dev.lone.itemsadder.api.Events.FurnitureBreakEvent;
import dev.lone.itemsadder.api.Events.FurnitureInteractEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class VoteListener implements Listener {
    private final VoteService voteService;

    public VoteListener(VoteService voteService) {
        this.voteService = voteService;
    }

    @EventHandler
    public void onFurnitureClick(FurnitureInteractEvent event) {
        if (MiniGameManager.isMiniGameOngoing()) {
            if (MiniGameManager.getActiveHandler() instanceof EgoHandler) {
                MiniGameManager.getActiveHandler().onFurnitureInteract(event);
                return;
            }
        }
        CustomFurniture furniture = event.getFurniture();
        handleFurnitureEvent(furniture, event.getPlayer());
    }

    @EventHandler
    public void onFurnitureBreak(FurnitureBreakEvent event) {
        CustomFurniture furniture = event.getFurniture();
        handleFurnitureEvent(furniture, event.getPlayer());
        event.setCancelled(true);
    }

    private void handleFurnitureEvent(CustomFurniture furniture, Player player) {
        if (furniture != null) {
            String id = furniture.getNamespacedID();
            if ("pgeneric:vote_terminal_yes".equals(id)) {
                voteService.addPlayerVote(player, true, furniture.getEntity().getLocation());
            } else if ("pgeneric:vote_terminal_no".equals(id)) {
                voteService.addPlayerVote(player, false, furniture.getEntity().getLocation());
            }
        }
    }

}
