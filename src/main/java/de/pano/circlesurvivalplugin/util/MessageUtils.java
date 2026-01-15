package de.pano.circlesurvivalplugin.util;

import de.pano.circlesurvivalplugin.core.GameDeathEnum;
import de.pano.circlesurvivalplugin.service.ChatUserService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;

public class MessageUtils {
    private final ChatUserService chatUserService;

    public MessageUtils(ChatUserService chatUserService) {
        this.chatUserService = chatUserService;
    }

    public TextComponent createVoteMessage(Player player) {
        var chatUser = chatUserService.createByPlayer(player);
        return Component.text()
                .append(Component.text("[", NamedTextColor.DARK_GRAY))
                .append(Component.text("📢", TextColor.fromHexString("#e67e22")))
                .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                .append(Component.text(chatUser.getRank()))
                .append(Component.text(" " + chatUser.getName(), chatUser.getTextColor()))
                .append(Component.text(chatUser.getTwitchName().isEmpty() ? "" : " [" + chatUser.getTwitchName() + "]", TextColor.fromHexString("#6441a5")))
                .append(Component.text(" hat jetzt abgestimmt", TextColor.fromHexString("#1abc9c"), TextDecoration.BOLD))
                .build();
    }

    public TextComponent createDeathMessageByType(Player player, String cause, GameDeathEnum deathEnum) {
        return switch (deathEnum) {
            case CIRCLE -> createDeathMessage(player);
            case TNT -> createTNTDeathMessage(player);
            case TOWER -> createTowerDeathMessage(player);
            case SHOOTER -> createShooterDeathMessage(player, cause);
            default -> createGeneralDeathMessage(player);
        };
    }

    private TextComponent createDeathMessage(Player player) {
        var chatUser = chatUserService.createByPlayer(player);
        return Component.text()
                .append(Component.text("[", NamedTextColor.DARK_GRAY))
                .append(Component.text("💀", TextColor.fromHexString("#e74c3c")))
                .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                .append(Component.text(chatUser.getRank()))
                .append(Component.text(" " + chatUser.getName(), chatUser.getTextColor()))
                .append(Component.text(" hat den Roten Kreis Berührt :lol:", TextColor.fromHexString("#e74c3c")))
                .build();
    }

    private TextComponent createTNTDeathMessage(Player player) {
        var chatUser = chatUserService.createByPlayer(player);
        return Component.text()
                .append(Component.text("[", NamedTextColor.DARK_GRAY))
                .append(Component.text("💀", TextColor.fromHexString("#e74c3c")))
                .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                .append(Component.text(chatUser.getRank()))
                .append(Component.text(" " + chatUser.getName(), chatUser.getTextColor()))
                .append(Component.text("  wurde durch TNT eliminiert!", TextColor.fromHexString("#e74c3c")))
                .build();
    }

    private TextComponent createTowerDeathMessage(Player player) {
        var chatUser = chatUserService.createByPlayer(player);
        return Component.text()
                .append(Component.text("[", NamedTextColor.DARK_GRAY))
                .append(Component.text("💀", TextColor.fromHexString("#e74c3c")))
                .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                .append(Component.text(chatUser.getRank()))
                .append(Component.text(" " + chatUser.getName(), chatUser.getTextColor()))
                .append(Component.text("  war nicht hoch genug und wurde eliminiert!", TextColor.fromHexString("#e74c3c")))
                .build();
    }

    private TextComponent createShooterDeathMessage(Player player, String cause) {
        var chatUser = chatUserService.createByPlayer(player);
        return Component.text()
                .append(Component.text("[", NamedTextColor.DARK_GRAY))
                .append(Component.text("💀", TextColor.fromHexString("#e74c3c")))
                .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                .append(Component.text(chatUser.getRank()))
                .append(Component.text(" " + chatUser.getName(), chatUser.getTextColor()))
                .append(Component.text("  wurde wurde von ", TextColor.fromHexString("#e74c3c")))
                .append(Component.text(cause, TextColor.fromHexString("#FFAAA7")))
                .append(Component.text(" eliminiert ", TextColor.fromHexString("#e74c3c")))
                .build();
    }

    private TextComponent createGeneralDeathMessage(Player player) {
        var chatUser = chatUserService.createByPlayer(player);
        return Component.text()
                .append(Component.text("[", NamedTextColor.DARK_GRAY))
                .append(Component.text("💀", TextColor.fromHexString("#e74c3c")))
                .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                .append(Component.text(chatUser.getRank()))
                .append(Component.text(" " + chatUser.getName(), chatUser.getTextColor()))
                .append(Component.text(" wurde eliminiert :o7:", TextColor.fromHexString("#e74c3c")))
                .build();
    }
}
