package de.pano.circlesurvivalplugin.minigame.hotpotato;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.event.MinigameEventHandler;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.plugin.Plugin;

public class HotPotatoHandler implements MinigameEventHandler {
    private final GameState gameState;
    private final HotPotatoInventoryService inventoryService;
    private final HotPotatoService service;

    public HotPotatoHandler(GameState gameState, Plugin plugin, int tntCount) {
        this.service = new HotPotatoService(plugin, gameState, tntCount);
        this.gameState = gameState;
        this.inventoryService = new HotPotatoInventoryService();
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
    public void onDrop(PlayerDropItemEvent event) {
        inventoryService.handleOnDrop(event);
    }

    @Override
    public void onInventoryClick(InventoryClickEvent event) {
        inventoryService.handleOnInventoryClick(event);
    }

    @Override
    public void onInventoryDrag(InventoryDragEvent event) {
        inventoryService.handleOnInventoryDrag(event);
    }

    @Override
    public void startGame() {
        service.startGame(gameState.getAllAlivePlayer());
    }

    @Override
    public void stopGame() {
        service.endGame();
    }
}