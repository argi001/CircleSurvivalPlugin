package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.core.GameStateEnum;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class JoinGameCommand implements CommandExecutor {

    private final GameState gameState;

    public JoinGameCommand(GameState gameState) {
        this.gameState = gameState;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (gameState.getState().equals(GameStateEnum.RUNNING)) {
            sender.sendMessage(Component.text("Das Spiel ist bereits Running! Du kannst Spieler Inviten mit /invite [player_name]", NamedTextColor.RED));
            return false;
        }
        if (gameState.getState().equals(GameStateEnum.JOIN) || gameState.getState().equals(GameStateEnum.JOIN_SUB)) {
            gameState.setState(GameStateEnum.LOBBY);
            sender.sendMessage(Component.text("Join Wurde gestoppt, keiner kann neu Joinen (ausgenommen invite)", NamedTextColor.YELLOW));
            return true;
        }

        if (args.length > 0) {
            var isLimitSet = false;
            if (args[0].equalsIgnoreCase("sub") || args[0].equalsIgnoreCase("subs")) {
                if (args.length == 2) {
                    if (!args[1].isEmpty()) {
                        try {
                            var limit = Integer.parseInt(args[1]);
                            gameState.setPlayerLimit(limit);
                            isLimitSet = true;
                        } catch (NumberFormatException ex1) {
                            sender.sendMessage(Component.text("Limit darf nur eine Zahl sein", NamedTextColor.RED));
                            return false;
                        }
                    }
                }
                gameState.setState(GameStateEnum.JOIN_SUB);
                var returnMessage = Component.text("Jetzt können Subs Joinen!", NamedTextColor.GREEN).toBuilder();
                if (isLimitSet) {
                    returnMessage.append(Component.text(" Limit: " + gameState.getPlayerLimit() + " Spieler", NamedTextColor.RED));
                }
                sender.sendMessage(returnMessage.build());
                return true;
            } else {
                try {
                    var limitSize = Integer.parseInt(args[0]);
                    gameState.setPlayerLimit(limitSize);
                    gameState.setState(GameStateEnum.JOIN);
                    sender.sendMessage(Component.text("Jetzt können ", NamedTextColor.GREEN)
                            .append(Component.text(limitSize, NamedTextColor.RED))
                            .append(Component.text(" Spieler Joinen!", NamedTextColor.GREEN)));
                    return true;
                } catch (NumberFormatException ignored) {
                    sender.sendMessage(Component
                            .text("Befehl Nutzung falsch: ", NamedTextColor.RED)
                            .append(Component.text("/join ([sub] [limit])", NamedTextColor.BLUE)));
                    return false;
                }
            }
        } else {
            gameState.setState(GameStateEnum.JOIN);
            sender.sendMessage(Component.text("Jetzt kann jeder Joinen!", NamedTextColor.GREEN));
        }
        gameState.setPlayerLimit(100);
        return true;
    }


}
