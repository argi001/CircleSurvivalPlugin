package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.service.RandomizerService;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.List;

public class RandomizerCommand implements CommandExecutor, TabCompleter {
    private final RandomizerService randomizerService;
    private boolean isRandomizer = false;

    public RandomizerCommand(RandomizerService randomizerService) {
        this.randomizerService = randomizerService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Nur Spieler dürfen das Menü öffnen
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur Spieler können das Menü öffnen.");
            return true;
        }

        // Rechteprüfung
        if (!player.hasPermission("circlesurvival.random")) {
            player.sendMessage(ChatColor.RED + "Keine Berechtigung.");
            return true;
        }

        if (args.length == 1) {
            final String option = args[0];
            switch (option.toLowerCase()) {
                case "on" -> handleOn(player);
                case "off" -> handleOff(player);
                case "clear" -> handleClear(player);
                default -> player.sendMessage(ChatColor.RED + "Unbekannter Befehl nutze /random on | off: ");
            }
            return true;
        }
        player.sendMessage(ChatColor.RED + "Unbekannter Befehl nutze /random on | off: ");
        return true;
    }

    private void handleClear(Player player) {
        randomizerService.removeBlocksAboveY(60);
        player.sendMessage(ChatColor.GREEN + "Plattformen wurden bereinigt!");
    }

    private void handleOff(Player player) {
        if (isRandomizer) {
            isRandomizer = false;
            randomizerService.stopRandomizer();
            player.sendMessage(ChatColor.YELLOW + "Randomizer gestoppt!");
        }
    }

    private void handleOn(Player player) {
        if (!isRandomizer) {
            isRandomizer = true;
            randomizerService.startRandomizer();
            player.sendMessage(ChatColor.GREEN + "Randomizer gestartet!");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> options = List.of("on", "off", "clear");
            return StringUtil.copyPartialMatches(args[0], options, new ArrayList<>());
        }
        return List.of();
    }

}
