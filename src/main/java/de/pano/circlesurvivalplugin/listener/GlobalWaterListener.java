package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBucketEmptyEvent;

public class GlobalWaterListener implements Listener {

    @EventHandler
    public void onPlayerBucketEmpty(PlayerBucketEmptyEvent event) {
        if (MiniGameManager.getActiveHandler() != null) {
            MiniGameManager.getActiveHandler().onPlayerBucketEmpty(event);
        }
    }
}