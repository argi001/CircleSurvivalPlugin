package de.pano.circlesurvivalplugin.minigame.shooter;

import de.pano.circlesurvivalplugin.event.MinigameEventHandler;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;

public class ShooterHandler implements MinigameEventHandler {
    private final ShooterService service;


    public ShooterHandler(ShooterService service) {
        this.service = service;
    }

    @Override
    public void onProjectileHit(ProjectileHitEvent event) {
        service.handleProjectileHit(event);
    }

    @Override
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        service.handleProjectileLaunch(event);
    }

    @Override
    public void onBlockBreak(BlockBreakEvent event) {
        if (!LuckPermsUtils.isAdmin(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @Override
    public void startGame() {
        service.startGame();
    }

    @Override
    public void stopGame() {
        service.endGame();
    }
}