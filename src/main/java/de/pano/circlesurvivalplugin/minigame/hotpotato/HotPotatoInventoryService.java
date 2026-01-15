package de.pano.circlesurvivalplugin.minigame.hotpotato;

import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

public class HotPotatoInventoryService {
    private final static String TNT_ID = "pgeneric:tnt_bomb";


    public void handleOnDrop(PlayerDropItemEvent event) {
        if (isTntItem(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cDu darfst das TNT nicht fallen lassen!");
        }
    }

    public void handleOnInventoryClick(InventoryClickEvent event) {
        if (isTntItem(event.getCurrentItem())) {
            event.setCancelled(true);
            event.getWhoClicked().sendMessage("§cDu darfst das TNT nicht bewegen!");
        }
    }

    public void handleOnInventoryDrag(InventoryDragEvent event) {
        for (ItemStack item : event.getNewItems().values()) {
            if (isTntItem(item)) {
                event.setCancelled(true);
                event.getWhoClicked().sendMessage("§cDu darfst das TNT nicht bewegen!");
                break;
            }
        }
    }


    private boolean isTntItem(ItemStack item) {
        if (item == null) return false;
        CustomStack cs = CustomStack.byItemStack(item);
        return cs != null && cs.getNamespacedID().equals(TNT_ID);
    }
}
