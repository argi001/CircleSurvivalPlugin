package de.pano.circlesurvivalplugin.ui;

import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.minigame.pvp.PvpKitStorage;
import dev.lone.itemsadder.api.CustomStack;
import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import dev.lone.itemsadder.api.FontImages.TexturedInventoryWrapper;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class PvpMenu {
    public static final int[] KIT_SLOTS = {9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35};
    private static final int[] EMPTY_SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 51, 52, 53};

    public static void open(Player player) {
        TexturedInventoryWrapper inventory = new TexturedInventoryWrapper(null,
                54,
                "",
                new FontImageWrapper("_iainternal:challenge-pvp-1"),
                0,
                -47
        );

        // Start Button
        ItemStack play = CustomStack.getInstance("pgeneric:blank_item").getItemStack();
        ItemMeta metaPlay = play.getItemMeta();
        metaPlay.setDisplayName("§cStart PVP");
        metaPlay.setLore(List.of("§7Klick zum Starten des PVPs"));
        play.setItemMeta(metaPlay);
        inventory.getInternal().setItem(48, play);
        inventory.getInternal().setItem(49, play);
        inventory.getInternal().setItem(50, play);

        // Leere Slots mit Platzhaltern füllen
        ItemStack empty = CustomStack.getInstance("pgeneric:blank_item").getItemStack();
        ItemMeta emptyMeta = empty.getItemMeta();
        emptyMeta.setDisplayName("");
        emptyMeta.setLore(List.of(""));
        empty.setItemMeta(emptyMeta);
        for (int slot : EMPTY_SLOTS) {
            inventory.getInternal().setItem(slot, empty);
        }

        // 📦 Vorher gespeichertes Kit anzeigen
        List<ItemStack> savedKit = PvpKitStorage.getKit();
        if (savedKit != null) {
            for (int i = 0; i < Math.min(savedKit.size(), KIT_SLOTS.length); i++) {
                inventory.getInternal().setItem(KIT_SLOTS[i], savedKit.get(i).clone());
            }
        }

        inventory.showInventory(player);
    }

    public static void handleOnStartPVP(InventoryClickEvent event, Player player) {
        final var inv = event.getInventory();
        List<ItemStack> kitItems = new ArrayList<>();

        for (int slot : KIT_SLOTS) {
            ItemStack item = inv.getItem(slot);
            if (item != null) kitItems.add(item.clone());
        }

        PvpKitStorage.saveKit(kitItems);

        player.sendMessage("§aPVP Kit gespeichert mit " + kitItems.size() + " Items. Das Erste Duel startet");
        MiniGameManager.startPvp();
    }

}
