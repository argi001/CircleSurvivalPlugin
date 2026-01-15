package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.service.FreezeService;
import de.pano.circlesurvivalplugin.ui.ChallengeMenu;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class GlobalInventoryListener implements Listener {

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (MiniGameManager.getActiveHandler() != null) {
            MiniGameManager.getActiveHandler().onDrop(event);
        }
    }

    @EventHandler
    public void onPlayerInteractEvent(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (LuckPermsUtils.isAdmin(event.getPlayer().getUniqueId()) && item != null && item.hasItemMeta()) {
            String display = item.getItemMeta().getDisplayName();
            if (display.contains("Challenge Menu öffnen")) {
                if (MiniGameManager.isMiniGameOngoing()) {
                    ChallengeMenu.openCloseMenu(event.getPlayer());
                } else {
                    ChallengeMenu.open(event.getPlayer(), 1);
                }
                event.setCancelled(true);
                return;
            } else if (display.contains("Toggle Freeze")) {
                if (FreezeService.toggleFreeze()) {
                    event.getPlayer().sendMessage(ChatColor.AQUA + "Alle Spieler wurden eingefroren!");
                } else {
                    event.getPlayer().sendMessage(ChatColor.AQUA + "Alle Spieler wurden wieder aufgetaut!");
                }
                return;
            }
        }
        if (MiniGameManager.getActiveHandler() != null) {
            MiniGameManager.getActiveHandler().onPlayerInteractEvent(event);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (MiniGameManager.getActiveHandler() != null) {
            MiniGameManager.getActiveHandler().onInventoryClick(event);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (MiniGameManager.getActiveHandler() != null) {
            MiniGameManager.getActiveHandler().onInventoryDrag(event);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (MiniGameManager.getActiveHandler() != null) {
            MiniGameManager.getActiveHandler().onBlockPlace(event);
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (MiniGameManager.getActiveHandler() != null) {
            MiniGameManager.getActiveHandler().onBlockBreak(event);
        }
    }


}
