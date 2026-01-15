package de.pano.circlesurvivalplugin.ui;

import de.rapha149.signgui.SignGUI;
import de.rapha149.signgui.SignGUIAction;
import de.rapha149.signgui.exception.SignGUIVersionException;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.List;

public class HotPotatoMenu {


    public static void openTNTShield(Player admin, Plugin plugin) {
        try {
            SignGUI gui = SignGUI.builder()
                    .setLines(
                            ChatColor.YELLOW + "Wie viele TNT Bomben",  // Zeile 0: Prompt
                            "",                                      // Zeile 1: Eingabe-Zeile
                            ChatColor.GRAY + "^^^^^^^^^^^^^^",       // Zeile 2: Dekoration
                            ""                                       // Zeile 3: leer
                    )
                    .setType(Material.OAK_SIGN)
                    .setHandler((player, result) -> {
                        String raw = result.getLineWithoutColor(1).trim();
                        try {
                            int tntCount = Integer.parseInt(raw);
                            startHotPotato(tntCount, plugin);
                            return Collections.emptyList(); // schließt das GUI
                        } catch (NumberFormatException ex) {
                            try {
                                var tntCount = Integer.parseInt(result.getLineWithoutColor(0).trim());
                                startHotPotato(tntCount, plugin);
                                return Collections.emptyList();
                            } catch (NumberFormatException ex1) {
                                return List.of(
                                        SignGUIAction.displayNewLines(
                                                ChatColor.YELLOW + "Wie viele TNT Bomben",
                                                "",
                                                ChatColor.GRAY + "^^^^^^^^^^^^^^",
                                                ChatColor.RED + "Bitte nur Zahlen!"));
                            }
                        }

                    })
                    .build();

            admin.sendMessage(ChatColor.YELLOW + "Gib die Anzahl der TNT Bomben auf dem Schild ein und schliße das Schild!");
            gui.open(admin);
        } catch (SignGUIVersionException e) {
            admin.sendMessage(ChatColor.RED + "Diese MC-Version wird von SignGUI nicht unterstützt!");
        }
    }

    private static void startHotPotato(int countBomb, Plugin plugin) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "challenge tnt start " + countBomb), 2L);
    }
}
