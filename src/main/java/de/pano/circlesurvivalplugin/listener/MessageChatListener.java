package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.service.ChatUserService;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class MessageChatListener implements Listener {
    private final ChatUserService chatUserService;

    public MessageChatListener(ChatUserService chatUserService) {
        this.chatUserService = chatUserService;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onChat(AsyncChatEvent event) {
        event.renderer((source, sourceDisplayName, message, viewer) -> {
            boolean viewerIsAdmin = false;
            if (viewer instanceof Player vp) {
                viewerIsAdmin = LuckPermsUtils.isAdmin(vp);
            }

            // Chat-User des Senders
            var chatUser = chatUserService.createByPlayer(source);
            String plain = PlainTextComponentSerializer.plainText().serialize(message);
            var line = Component.text();

            if (viewerIsAdmin) {
                line.append(createTPButton(source, (Player) viewer));
            }

            line.append(Component.text(chatUser.getRank()))
                    .append(Component.text(" " + chatUser.getName(), chatUser.getTextColor()))
                    .append(Component.text(chatUser.getTwitchName().isEmpty() ? "" : " [" + chatUser.getTwitchName() + "]", TextColor.fromHexString("#6441a5")))
                    .append(Component.text(" >> ", TextColor.fromHexString("#34495e")))
                    .append(Component.text(plain, TextColor.fromHexString("#bdc3c7")));

            return line.build();
        });
    }

    private Component createTPButton(Player source, Player viewer) {
        return Component
                .text("[", NamedTextColor.DARK_GRAY)
                .append(Component.text("TP", TextColor.fromHexString("#34495e")))
                .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                .clickEvent(ClickEvent.runCommand("/tp " + viewer.getName() + " " + source.getName()))
                .hoverEvent(HoverEvent.showText(Component.text("Teleportiere zu " + source.getName())));
    }
}

