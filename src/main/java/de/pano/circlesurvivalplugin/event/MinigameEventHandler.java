package de.pano.circlesurvivalplugin.event;

import dev.lone.itemsadder.api.Events.FurnitureInteractEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public interface MinigameEventHandler {
    default void onProjectileLaunch(ProjectileLaunchEvent event) {
    }

    default void onProjectileHit(ProjectileHitEvent event) {
    }

    default void onDrop(PlayerDropItemEvent event) {
    }

    default void onPlayerInteractEvent(PlayerInteractEvent event) {
    }

    default void onInventoryClick(InventoryClickEvent event) {
    }

    default void onInventoryDrag(InventoryDragEvent event) {
    }

    default void onBlockPlace(BlockPlaceEvent event) {
    }

    default void onBlockBreak(BlockBreakEvent event) {
    }

    default void startGame() {
    }

    default void onPlayerBucketEmpty(PlayerBucketEmptyEvent event) {

    }

    default void stopGame() {
    }

    default void onFurnitureInteract(FurnitureInteractEvent event) {

    }

    default void onPlayerMoveEvent(PlayerMoveEvent event) {

    }
}