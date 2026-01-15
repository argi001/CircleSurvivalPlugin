package de.pano.circlesurvivalplugin.ui;

import dev.lone.itemsadder.api.CustomStack;
import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import dev.lone.itemsadder.api.FontImages.TexturedInventoryWrapper;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ChallengeMenu {
    private static final Map<UUID, Integer> playerPage = new HashMap<>();

    public static void open(Player player, int challengeNumber) {
        playerPage.put(player.getUniqueId(), challengeNumber);

        TexturedInventoryWrapper inventory = new TexturedInventoryWrapper(null,
                54,
                "",
                new FontImageWrapper("_iainternal:challenge-" + challengeNumber),
                0,
                -47
        );

        ItemStack rightArrow = CustomStack.getInstance("pgeneric:blank_item").getItemStack();
        ItemMeta meta = rightArrow.getItemMeta();
        meta.setDisplayName("§cNächstes");
        meta.setLore(List.of("§7Klick für nächste Challenge"));
        rightArrow.setItemMeta(meta);
        inventory.getInternal().setItem(42, rightArrow);

        ItemStack leftArrow = CustomStack.getInstance("pgeneric:blank_item").getItemStack();
        ItemMeta metaLeft = leftArrow.getItemMeta();
        metaLeft.setDisplayName("§cVorheriges");
        metaLeft.setLore(List.of("§7Klick für vorherige Challenge"));
        leftArrow.setItemMeta(metaLeft);
        inventory.getInternal().setItem(38, leftArrow);


        ItemStack play = CustomStack.getInstance("pgeneric:blank_item").getItemStack();
        ItemMeta metaPlay = play.getItemMeta();
        metaPlay.setDisplayName("§cStart");
        metaPlay.setLore(List.of("§7Klick zum Starten der Challenge"));
        play.setItemMeta(metaPlay);
        inventory.getInternal().setItem(40, play);

        inventory.showInventory(player);
    }

    public static int getPage(UUID playerId) {
        return playerPage.getOrDefault(playerId, 1);
    }

    public static void openCloseMenu(Player player) {
        TexturedInventoryWrapper inventory = new TexturedInventoryWrapper(null,
                54,
                "",
                new FontImageWrapper("_iainternal:challenge-stop"),
                0,
                -47
        );


        ItemStack stop = CustomStack.getInstance("pgeneric:blank_item").getItemStack();
        ItemMeta metaStop = stop.getItemMeta();
        metaStop.setDisplayName("§cLaufende Challenge beenden");
        metaStop.setLore(List.of("§7Klick zum Stoppen der Challenge"));
        stop.setItemMeta(metaStop);
        inventory.getInternal().setItem(39, stop);
        inventory.getInternal().setItem(40, stop);
        inventory.getInternal().setItem(41, stop);

        inventory.showInventory(player);
    }
}
