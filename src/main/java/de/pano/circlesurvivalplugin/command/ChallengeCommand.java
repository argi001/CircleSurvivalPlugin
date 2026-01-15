package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.service.MiniGameService;
import de.pano.circlesurvivalplugin.ui.ChallengeMenu;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ChallengeCommand implements CommandExecutor {

    private final MiniGameService miniGameService;

    public ChallengeCommand(MiniGameService miniGameService) {
        this.miniGameService = miniGameService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Nur Spieler dürfen das Menü öffnen
        if (!(sender instanceof Player player)) {
            if (args[0].equals("mlg")) {
                miniGameService.handleMlg(args, null);
                return true;
            } else if (args[0].equals("tnt")) {
                miniGameService.handleTnt(args, null);
                return true;
            }
            sender.sendMessage("Nur Spieler können das Menü öffnen.");
            return true;
        }

        // Rechteprüfung
        if (!player.hasPermission("circlesurvival.challenge")) {
            player.sendMessage(ChatColor.RED + "Keine Berechtigung.");
            return true;
        }

        // Direkter Spielstart via Argumente: /challenge [game] [start|stop]
        if (args.length > 1) {
            final String game = args[0];
            final String option = args[1];
            switch (game.toLowerCase()) {
                case "shooter" -> miniGameService.handleShooter(option, player);
                case "tnt" -> miniGameService.handleTnt(args, player);
                case "tower" -> miniGameService.handleTower(option, player);
                case "mlg" -> miniGameService.handleMlg(args, player);
                case "monster" -> miniGameService.handleMonster(option, player);
                case "pvp" -> miniGameService.handlePvp(option, player);
                case "ego" -> miniGameService.handleEgo(option, player);
                default -> player.sendMessage(ChatColor.RED + "Unbekanntes Spiel: " + game);
            }
            return true;
        }
        if (MiniGameManager.isMiniGameOngoing()) {
            ChallengeMenu.openCloseMenu(player);
            return true;
        }
        // Falls kein Argument: Challenge-Menü öffnen
        final var menuItem = ChallengeMenu.getPage(player.getUniqueId());
        ChallengeMenu.open(player, menuItem);
        return true;
    }


}
