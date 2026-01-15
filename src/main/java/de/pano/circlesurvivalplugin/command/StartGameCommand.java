package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.core.GameStateEnum;
import de.pano.circlesurvivalplugin.service.DistanceCheckService;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class StartGameCommand implements CommandExecutor {

    private final GameState gameState;
    private final DistanceCheckService distanceCheckService;

    public StartGameCommand(GameState gameState, DistanceCheckService distanceCheckService) {
        this.gameState = gameState;
        this.distanceCheckService = distanceCheckService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (gameState.getState().equals(GameStateEnum.RUNNING)) {
            sender.sendMessage(ChatColor.RED + "Das Game läuft bereits!");
            return false;
        }
        gameState.setState(GameStateEnum.RUNNING);
        gameState.startGameTimer();
        sender.sendMessage(ChatColor.GREEN + "Das Game wurde gestartet :hecrazy:");
        distanceCheckService.startCircleCheck();
        return true;
    }


}
