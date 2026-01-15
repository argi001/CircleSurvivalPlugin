package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.core.GameStateEnum;
import de.pano.circlesurvivalplugin.model.TwitchUser;
import de.pano.circlesurvivalplugin.service.ChatUserService;
import de.pano.circlesurvivalplugin.service.PlattformService;
import de.pano.circlesurvivalplugin.service.TwitchServerApiClient;
import de.pano.circlesurvivalplugin.store.TwitchUserCache;
import de.pano.circlesurvivalplugin.store.TwitchUserRepository;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import de.pano.circlesurvivalplugin.util.TeleportUtils;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.plugin.Plugin;

import java.util.Optional;

import static org.bukkit.Bukkit.getLogger;

public class PlayerJoinListener implements Listener {
    private final PlattformService plattformService;
    private final GameState gameState;
    private final ChatUserService chatUserService;
    private final TwitchServerApiClient twitchServerApiClient;
    private final TwitchUserRepository twitchUserRepository;
    private final TwitchUserCache userCache;
    private final Plugin plugin;

    public PlayerJoinListener(PlattformService plattformService, GameState gameState, ChatUserService chatUserService, TwitchServerApiClient twitchServerApiClient, TwitchUserRepository twitchUserRepository, TwitchUserCache userCache, Plugin plugin) {
        this.plattformService = plattformService;
        this.gameState = gameState;
        this.chatUserService = chatUserService;

        this.twitchServerApiClient = twitchServerApiClient;
        this.twitchUserRepository = twitchUserRepository;
        this.userCache = userCache;
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        var twitchUser = userCache.updateUser(player.getUniqueId());
        event.joinMessage(getJoinMsg(twitchUser, player));

        if (LuckPermsUtils.isAdmin(player.getUniqueId())) {
            onAdminJoin(player);
            player.addAttachment(plugin, "tab.group.admin", true);
            return;
        }
        setPermissions(player);
        if (gameState.isPlayerRevive(player)) {
            plattformService.revivePlayerJoin(player);
            return;
        }
        if (gameState.isInvited(player)) {
            plattformService.assignNextFreePlatform(player);
            return;
        }
        if (gameState.getState().equals(GameStateEnum.JOIN) || gameState.getState().equals(GameStateEnum.JOIN_SUB)) {
            if (gameState.getPlayerLimit() < 100) {
                if (gameState.getAllAlivePlayer().size() >= gameState.getPlayerLimit()) {
                    player.kick(Component.text("Spieler Limit erreicht... warte auf mehr Slots", TextColor.color(0xe74c3c)));
                    return;
                }
            }
            plattformService.assignNextFreePlatform(player);
            return;
        }
        player.kick(Component.text("Die Join Phase hat noch nicht begonnen!", TextColor.color(0xe74c3c)));
    }


    private void setPermissions(Player player) {

        player.addAttachment(plugin, "ia.user.image.hints", true);
        player.addAttachment(plugin, "ia.user.image.gui", true);
        player.addAttachment(plugin, "ia.user.image.chat", true);
        player.addAttachment(plugin, "ia.user.image.command", true);
        player.addAttachment(plugin, "ia.user.image.sign", true);
        player.addAttachment(plugin, "ia.user.image.book", true);
        player.addAttachment(plugin, "ia.user.image.anvil", true);
        player.addAttachment(plugin, "ia.user.image.gui", true);
        player.addAttachment(plugin, "ia.user.image.use", true);
        player.addAttachment(plugin, "ia.user.image.use.poggers", true);
        player.addAttachment(plugin, "ia.user.image.use.kekw", true);
        player.addAttachment(plugin, "ia.user.image.use.ez", true);
        player.addAttachment(plugin, "ia.user.image.use.based", true);
        player.addAttachment(plugin, "ia.user.image.use.monkas", true);
        player.addAttachment(plugin, "ia.user.image.use.pepelook", true);
        player.addAttachment(plugin, "ia.user.image.use.pepelove", true);
        player.addAttachment(plugin, "ia.user.image.use.pepeloveminecraft", true);
        player.addAttachment(plugin, "ia.user.image.use.pikao", true);
        player.addAttachment(plugin, "ia.user.image.use.sadge", true);
        player.addAttachment(plugin, "ia.user.image.use.monkahmm", true);
        player.addAttachment(plugin, "ia.user.image.use.aintnoway", true);
        player.addAttachment(plugin, "ia.user.image.use.cinema", true);
        player.addAttachment(plugin, "ia.user.image.use.cooked", true);
        player.addAttachment(plugin, "ia.user.image.use.deadass", true);
        player.addAttachment(plugin, "ia.user.image.use.frfr", true);
        player.addAttachment(plugin, "ia.user.image.use.hecrazy", true);
        player.addAttachment(plugin, "ia.user.image.use.huh", true);
        player.addAttachment(plugin, "ia.user.image.use.jaaa", true);
        player.addAttachment(plugin, "ia.user.image.use.lol", true);
        player.addAttachment(plugin, "ia.user.image.use.mhm", true);
        player.addAttachment(plugin, "ia.user.image.use.o7", true);
        player.addAttachment(plugin, "ia.user.image.use.omeh", true);
        player.addAttachment(plugin, "ia.user.image.use.omegalul", true);
        player.addAttachment(plugin, "ia.user.image.use.ong", true);
        player.addAttachment(plugin, "ia.user.image.use.oooo", true);
        player.addAttachment(plugin, "ia.user.image.use.pausechamp", true);
        player.addAttachment(plugin, "ia.user.image.use.saj", true);
        player.addAttachment(plugin, "ia.user.image.use.saved", true);
        player.addAttachment(plugin, "ia.user.image.use.aintnoway", true);
        player.addAttachment(plugin, "ia.user.image.use.sus", true);
        player.addAttachment(plugin, "ia.user.image.use.toosmart", true);
        player.addAttachment(plugin, "ia.user.image.use.wass", true);
        player.addAttachment(plugin, "ia.user.image.use.well", true);
        player.addAttachment(plugin, "ia.user.image.use.ww", true);

    }

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();
        if (LuckPermsUtils.isAdmin(player.getUniqueId())) {
            event.allow();
            return;
        }
        if (gameState.isPlayerRevive(player)) {
            event.allow();
            return;
        }
        if (gameState.isPlayerDead(player)) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Component.text("Du bist bereits eliminiert!", TextColor.color(0xe74c3c)));
            return;
        }
        if (gameState.isInvited(player)) {
            event.allow();
            return;
        }

        if (gameState.getState().equals(GameStateEnum.RUNNING)) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Component.text("Das Spiel ist bereits im Vollen gange du kannst leider nicht mehr joinen!", TextColor.color(0xe74c3c)));
            return;
        }
        if (gameState.getState().equals(GameStateEnum.JOIN) || gameState.getState().equals(GameStateEnum.JOIN_SUB)) {
            if (gameState.getState().equals(GameStateEnum.JOIN_SUB)) {
                if (gameState.getAllAlivePlayer().size() >= gameState.getPlayerLimit()) {
                    event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Component.text("Spieler Limit erreicht... warte auf mehr Slots", TextColor.color(0xe74c3c)));
                    return;
                }
                if (isPlayerSub(player)) {
                    event.allow();
                    return;
                }
                event.disallow(PlayerLoginEvent.Result.KICK_OTHER, getJoinErrorWithUrl(player));
                return;
            }
            if (gameState.getPlayerLimit() < 100) {
                if (gameState.getAllAlivePlayer().size() >= gameState.getPlayerLimit()) {
                    event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Component.text("Spieler Limit erreicht... warte auf mehr Slots", TextColor.color(0xe74c3c)));
                    return;
                }
            }
            event.allow();
            return;
        }

        event.disallow(PlayerLoginEvent.Result.KICK_OTHER, getJoinErrorWithUrl(player));
    }

    private boolean isPlayerSub(Player player) {
        try {
            var twitchUser = twitchUserRepository.findUserById(player.getUniqueId());
            return twitchUser.getHasSubscription() == 1;

        } catch (Exception e) {
            return false;
        }
    }

    public void onAdminJoin(Player player) {
        var world = Bukkit.getWorld(WorldUtils.CIRCLE_WORD_NAME);
        TeleportUtils.safeTeleport(player, new Location(world, 7.0, 61, 7.0));
        player.setGameMode(GameMode.CREATIVE);
        WorldUtils.clearInv(player);
        player.addAttachment(plugin, "freeze.immune", true);
    }

    private TextComponent getJoinMsg(Optional<TwitchUser> twitchUser, Player player) {
        var chatUser = chatUserService.createByTwitchUser(twitchUser, player);
        return Component.text()
                .append(Component.text("[", NamedTextColor.DARK_GRAY))
                .append(Component.text("+", TextColor.fromHexString("#27ae60")))
                .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                .append(Component.text(chatUser.getRank()))
                .append(Component.text(" " + chatUser.getName(), chatUser.getTextColor()))
                .append(Component.text(chatUser.getTwitchName().isEmpty() ? "" : " [" + chatUser.getTwitchName() + "]", TextColor.fromHexString("#6441a5")))
                .build();
    }

    private TextComponent getJoinErrorWithUrl(Player player) {

        var response = Component.text()
                .append(Component.text("Die Join Phase hat noch nicht begonnen!", TextColor.color(0xe74c3c)))
                .appendNewline();
        try {
            var user = twitchUserRepository.findUserById(player.getUniqueId());
            if (user != null) {
                response.appendNewline()
                        .append(Component.text("Dein Minecraft Konto ist schon verbunden!", TextColor.fromHexString("#f1c40f")))
                        .appendNewline()
                        .append(Component.text(user.getHasSubscription() == 1 ? "Du bist Subscriber" : "Du bist kein Subscriber", TextColor.fromHexString("#3498db")));
                return response.build();
            }
            final var connectionString = twitchServerApiClient.getConnectString(player.getUniqueId().toString());
            response.appendNewline()
                    .append(Component.text("Verbinde dein Twitch Konto mit Minecraft gehe auf die Website:", TextColor.fromHexString("#f1c40f")))
                    .appendNewline()
                    .append(Component.text("https://kreis.letshugo.de/", TextColor.fromHexString("#3498db")))
                    .appendNewline()
                    .appendNewline()
                    .append(Component.text("Dein Minecraft Code:", TextColor.fromHexString("#e74c3c")))
                    .appendNewline()
                    .append(Component.text(connectionString, TextColor.fromHexString("#f1c40f")));

        } catch (Exception e) {
            getLogger().warning("Could not get Connection string Reason:" + e.getMessage());
        }
        return response.build();
    }
}