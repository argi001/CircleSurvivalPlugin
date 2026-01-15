package de.pano.circlesurvivalplugin.service;

import de.pano.circlesurvivalplugin.model.ChatUser;
import de.pano.circlesurvivalplugin.model.TwitchUser;
import de.pano.circlesurvivalplugin.store.TwitchUserCache;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;

import java.util.Optional;

public class ChatUserService {
    public static final String RANK_ADMIN = ":admin:";
    public static final String RANK_PLAYER = ":player:";
    public static final String RANK_TWITCH = ":twitch:";
    public static final String RANK_SUB = ":sub:";
    public static final TextColor COLOR_ADMIN = TextColor.fromHexString("#e74c3c");
    public static final TextColor COLOR_PLAYER = TextColor.fromHexString("#14826c");
    public static final TextColor COLOR_SUB = TextColor.fromHexString("#3498db");

    private final TwitchUserCache twitchUserCache;

    public ChatUserService(TwitchUserCache twitchUserCache) {
        this.twitchUserCache = twitchUserCache;
    }

    public ChatUser createByPlayer(Player player) {
        final var twitchUser = getTwitchUser(player);
        return createByTwitchUser(twitchUser, player);

    }

    public ChatUser createByTwitchUser(Optional<TwitchUser> twitchUser, Player player) {
        ChatUser chatUser = new ChatUser(player.getName(), COLOR_PLAYER, player.getUniqueId(), RANK_PLAYER, false, false, false, "");
        if (twitchUser != null && twitchUser.isPresent()) {
            chatUser.setTwitch(true);
            chatUser.setTwitchName(twitchUser.get().getGetTwitchName());
            chatUser.setSub(twitchUser.get().getHasSubscription() == 1);

            if (chatUser.isSub()) {
                chatUser.setRank(RANK_SUB);
                chatUser.setTextColor(COLOR_SUB);
            } else {
                chatUser.setRank(RANK_PLAYER);
            }
        }

        if (LuckPermsUtils.isAdmin(player.getUniqueId())) {
            chatUser.setRank(RANK_ADMIN);
            chatUser.setTextColor(COLOR_ADMIN);
            chatUser.setAdmin(true);
        }

        return chatUser;
    }

    public Optional<TwitchUser> getTwitchUser(Player player) {
        try {
            return Optional.of(twitchUserCache.get(player.getUniqueId()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
