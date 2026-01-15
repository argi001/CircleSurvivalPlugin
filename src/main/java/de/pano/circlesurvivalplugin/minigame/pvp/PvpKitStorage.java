package de.pano.circlesurvivalplugin.minigame.pvp;

import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PvpKitStorage {
    private static List<ItemStack> kitItems = new ArrayList<>();

    public static void saveKit(List<ItemStack> items) {
        kitItems = items;
    }

    public static List<ItemStack> getKit() {
        return kitItems;
    }
}