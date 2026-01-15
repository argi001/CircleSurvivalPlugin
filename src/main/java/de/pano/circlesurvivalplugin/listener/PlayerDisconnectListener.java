package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.core.GameStateEnum;
import de.pano.circlesurvivalplugin.service.ChatUserService;
import de.pano.circlesurvivalplugin.service.PlattformService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerDisconnectListener implements Listener {
    private final PlattformService plattformService;
    private final GameState gameState;
    private final ChatUserService chatUserService;

    public PlayerDisconnectListener(PlattformService plattformService, GameState gameState, ChatUserService chatUserService) {
        this.plattformService = plattformService;
        this.gameState = gameState;
        this.chatUserService = chatUserService;
    }

    @EventHandler
    public void onPlayerKick(PlayerKickEvent event) {
        if (event.getCause().equals(PlayerKickEvent.Cause.KICK_COMMAND)) {
            plattformService.freePlatform(event.getPlayer());
        }
        event.leaveMessage(Component.text(""));
    }

    @EventHandler
    public void onDisconnect(PlayerQuitEvent event) {
        if (!gameState.getState().equals(GameStateEnum.RUNNING)) {
            if (!gameState.isInvited(event.getPlayer())) {
                plattformService.freePlatform(event.getPlayer());
            }
        }
        var chatUser = chatUserService.createByPlayer(event.getPlayer());

        Component leaveMsg = Component.text()
                .append(Component.text("[", NamedTextColor.DARK_GRAY))
                .append(Component.text("-", TextColor.fromHexString("#c0392b")))
                .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                .append(Component.text(chatUser.getRank()))
                .append(Component.text(" " + chatUser.getName(), chatUser.getTextColor()))
                .build();
        if (!event.getReason().equals(PlayerQuitEvent.QuitReason.KICKED)) {
            event.quitMessage(leaveMsg);
        }
    }

}
