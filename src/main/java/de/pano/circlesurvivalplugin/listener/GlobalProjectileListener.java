package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;

public class GlobalProjectileListener implements Listener {

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (MiniGameManager.getActiveHandler() != null) {
            MiniGameManager.getActiveHandler().onProjectileLaunch(event);
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (MiniGameManager.getActiveHandler() != null) {
            MiniGameManager.getActiveHandler().onProjectileHit(event);
        }
    }
}