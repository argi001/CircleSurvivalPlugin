package de.pano.circlesurvivalplugin.ui;

import de.rapha149.signgui.SignGUI;
import de.rapha149.signgui.SignGUIAction;
import de.rapha149.signgui.exception.SignGUIVersionException;
import dev.lone.itemsadder.api.CustomStack;
import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import dev.lone.itemsadder.api.FontImages.TexturedInventoryWrapper;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.List;

public class MlgMenu {
    public static void open(Player player) {
        TexturedInventoryWrapper inventory = new TexturedInventoryWrapper(null,
                54,
                "",
                new FontImageWrapper("_iainternal:challenge-mlg-1"),
                0,
                -47
        );


        ItemStack water = ItemStack.of(Material.WATER_BUCKET);
        ItemMeta metaWater = water.getItemMeta();
        metaWater.setDisplayName("§cWater Bucket MLG");
        metaWater.setLore(List.of("§7Klick zum auswählen"));
        water.setItemMeta(metaWater);
        inventory.getInternal().setItem(11, water);

        ItemStack wind = ItemStack.of(Material.WIND_CHARGE);
        ItemMeta metaWind = water.getItemMeta();
        metaWind.setDisplayName("§cWind Charge MLG");
        metaWind.setLore(List.of("§7Klick zum auswählen"));
        wind.setItemMeta(metaWind);
        inventory.getInternal().setItem(12, wind);

        ItemStack bed = ItemStack.of(Material.WHITE_BED);
        ItemMeta metaBed = water.getItemMeta();
        metaBed.setDisplayName("§cBett MLG");
        metaBed.setLore(List.of("§7Klick zum auswählen"));
        bed.setItemMeta(metaBed);
        inventory.getInternal().setItem(13, bed);

        ItemStack boat = ItemStack.of(Material.BIRCH_BOAT);
        ItemMeta metaBoat = water.getItemMeta();
        metaBoat.setDisplayName("§cBoot MLG");
        metaBoat.setLore(List.of("§7Klick zum auswählen"));
        boat.setItemMeta(metaBoat);
        inventory.getInternal().setItem(14, boat);

        ItemStack slime = ItemStack.of(Material.SLIME_BLOCK);
        ItemMeta metaSlime = water.getItemMeta();
        metaSlime.setDisplayName("§cSlime MLG");
        metaSlime.setLore(List.of("§7Klick zum auswählen"));
        slime.setItemMeta(metaSlime);
        inventory.getInternal().setItem(15, slime);

        ItemStack cobweb = ItemStack.of(Material.COBWEB);
        ItemMeta metaCobweb = water.getItemMeta();
        metaCobweb.setDisplayName("§cCobweb MLG");
        metaCobweb.setLore(List.of("§7Klick zum auswählen"));
        cobweb.setItemMeta(metaCobweb);
        inventory.getInternal().setItem(21, cobweb);

        ItemStack scaffolding = ItemStack.of(Material.SCAFFOLDING);
        ItemMeta metasSaffolding = water.getItemMeta();
        metasSaffolding.setDisplayName("§cScaffolding MLG");
        metasSaffolding.setLore(List.of("§7Klick zum auswählen"));
        scaffolding.setItemMeta(metasSaffolding);
        inventory.getInternal().setItem(23, scaffolding);

        ItemStack play = CustomStack.getInstance("pgeneric:blank_item").getItemStack();
        ItemMeta metaPlay = play.getItemMeta();
        metaPlay.setDisplayName("§cStart");
        metaPlay.setLore(List.of("§7Klick zum Starten der Challenge"));
        play.setItemMeta(metaPlay);
        inventory.getInternal().setItem(40, play);

        inventory.showInventory(player);
    }

    public static void openMLGHeightSign(Player admin, Plugin plugin, final String item) {
        try {
            SignGUI gui = SignGUI.builder()
                    .setLines(
                            ChatColor.YELLOW + "MLG Höhe eingeben",  // Zeile 0: Prompt
                            "",                                      // Zeile 1: Eingabe-Zeile
                            ChatColor.GRAY + "^^^^^^^^^^^^^^",       // Zeile 2: Dekoration
                            ""                                       // Zeile 3: leer
                    )
                    .setType(Material.OAK_SIGN)
                    .setHandler((player, result) -> {
                        String raw = result.getLineWithoutColor(1).trim();
                        try {
                            int y = Integer.parseInt(raw);
                            startMlg(item, String.valueOf(y), plugin);
                            return Collections.emptyList(); // schließt das GUI
                        } catch (NumberFormatException ex) {
                            try {
                                var y = Integer.parseInt(result.getLineWithoutColor(0).trim());
                                startMlg(item, String.valueOf(y), plugin);
                                return Collections.emptyList(); // schließt das GUI
                            } catch (NumberFormatException ex1) {
                                return List.of(
                                        SignGUIAction.displayNewLines(
                                                ChatColor.YELLOW + "MLG Höhe eingeben",
                                                "",
                                                ChatColor.GRAY + "^^^^^^^^^^^^^^",
                                                ChatColor.RED + "Bitte nur Zahlen!"));
                            }
                        }

                    })
                    .build();

            admin.sendMessage(ChatColor.YELLOW + "Gib die MLG Höhe ein und schliße das Schild!");
            Bukkit.getScheduler().runTaskLater(plugin, () -> gui.open(admin), 2L);
        } catch (SignGUIVersionException e) {
            admin.sendMessage(ChatColor.RED + "Diese MC-Version wird von SignGUI nicht unterstützt!");
        }
    }

    private static void startMlg(String item, String yCoordinate, Plugin plugin) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "challenge mlg start " + item + " " + yCoordinate), 2L);

    }
}
