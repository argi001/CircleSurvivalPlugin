package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.core.GameState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class InviteCommand implements CommandExecutor {
    private final GameState gameState;

    public InviteCommand(GameState gameState) {
        this.gameState = gameState;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length != 1) {
            sender.sendMessage(Component
                    .text("Gib den Spielernamen an der Eingeladen werden soll", NamedTextColor.RED)
                    .append(Component.text(" usage: /invite [playerName]", TextColor.fromHexString("#3498db"))));
            return true;
        }

        gameState.invitePlayer(args[0]);
        sender.sendMessage(Component
                .text("Spieler ", NamedTextColor.GREEN)
                .append(Component.text(args[0], TextColor.fromHexString("#3498db")))
                .append(Component.text(" wurde eingeladen und kann jetzt joinen!", NamedTextColor.GREEN)));
        return true;

    }
}
