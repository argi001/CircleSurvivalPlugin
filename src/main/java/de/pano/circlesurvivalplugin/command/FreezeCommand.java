package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.service.FreezeService;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class FreezeCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (FreezeService.toggleFreeze()) {
            sender.sendMessage(ChatColor.AQUA + "Alle Spieler wurden eingefroren!");
        } else {
            sender.sendMessage(ChatColor.AQUA + "Alle Spieler wurden wieder aufgetaut!");
        }
        return true;
    }
}