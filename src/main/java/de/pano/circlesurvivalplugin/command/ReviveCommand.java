package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.core.GameState;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReviveCommand implements CommandExecutor, TabCompleter {
    private final GameState gameState;

    public ReviveCommand(GameState gameState) {
        this.gameState = gameState;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            sender.sendMessage("Gib bitte an welcher spieler wiederbelebt werden soll");
            return true;
        }
        OfflinePlayer revivePlayer = Bukkit.getOfflinePlayer(args[0]);
        if (!gameState.getDeadPlayer().contains(revivePlayer.getUniqueId())) {
            sender.sendMessage("Spieler " + args[0] + " nicht gefunden!");
            return true;
        }
        gameState.revivePlayer(revivePlayer);
        sender.sendMessage("Spieler " + args[0] + " wurde revived und kann wieder joinen!");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> suggestions = new ArrayList<>();
            for (UUID uuid : gameState.getDeadPlayer()) {
                OfflinePlayer player = Bukkit.getOfflinePlayer(uuid);
                if (player.getName() != null) {
                    suggestions.add(player.getName());
                }
            }
            return StringUtil.copyPartialMatches(args[0], suggestions, new ArrayList<>());
        }
        return List.of();
    }

}
