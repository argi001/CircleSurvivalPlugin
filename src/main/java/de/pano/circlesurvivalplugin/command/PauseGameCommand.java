package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.core.GameStateEnum;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class PauseGameCommand implements CommandExecutor {

    private final GameState gameState;

    public PauseGameCommand(GameState gameState) {
        this.gameState = gameState;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (gameState.getState().equals(GameStateEnum.PAUSED)) {
            sender.sendMessage(ChatColor.RED + "Das Game ist bereits Pausiert");
            return false;
        }
        gameState.setState(GameStateEnum.PAUSED);
        gameState.pauseGameTimer();
        sender.sendMessage(ChatColor.GREEN + "Das Game wurde pausiert");
        return true;
    }
}
