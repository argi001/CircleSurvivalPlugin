package de.pano.circlesurvivalplugin.config;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.minigame.ego.EgoHandler;
import de.pano.circlesurvivalplugin.minigame.hotpotato.HotPotatoHandler;
import de.pano.circlesurvivalplugin.minigame.mlg.MlgHandler;
import de.pano.circlesurvivalplugin.minigame.monster.MonsterHandler;
import de.pano.circlesurvivalplugin.minigame.pvp.PvpHandler;
import de.pano.circlesurvivalplugin.minigame.shooter.ShooterHandler;
import de.pano.circlesurvivalplugin.minigame.tower.TowerHandler;
import de.pano.circlesurvivalplugin.service.ChatUserService;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlaceholderConfig extends PlaceholderExpansion {

    private static final String IDENTIFIER = "circlegame";
    private final Plugin plugin;
    private final GameState gameState;
    private final ChatUserService chatUserService;

    public PlaceholderConfig(Plugin plugin, GameState gameState, ChatUserService chatUserService) {
        this.plugin = plugin;
        this.gameState = gameState;
        this.chatUserService = chatUserService;
    }

    @Override
    public @NotNull String getIdentifier() {
        return IDENTIFIER;
    }

    @Override
    public @NotNull String getAuthor() {
        return plugin.getDescription().getAuthors().isEmpty()
                ? "unknown"
                : plugin.getDescription().getAuthors().get(0);
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return false;
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String identifier) {
        if (player == null) {
            return "";
        }

        switch (identifier.toLowerCase()) {
            case "alive_player":
                return String.valueOf(gameState.getAllAlivePlayer().size());
            case "game_time":
                return gameState.getGameTimerFormatted();
            case "player_rank": {
                if (LuckPermsUtils.isAdmin(player)) return "admin";
                var rank = "player";
                var twitchUser = chatUserService.getTwitchUser(player);
                if (twitchUser.isPresent()) {
                    rank = "twitch";
                    if (twitchUser.get().getHasSubscription() == 1) {
                        rank = "sub";
                    }
                }
                return rank;
            }
            case "mini_game":
                if (MiniGameManager.isMiniGameOngoing()) {
                    var active = MiniGameManager.getActiveHandler();
                    if (active instanceof HotPotatoHandler) return "TNT-Wurf Game";
                    if (active instanceof MlgHandler) return "MLG Game";
                    if (active instanceof MonsterHandler) return "Monster Hunter";
                    if (active instanceof TowerHandler) return "Tower Build";
                    if (active instanceof PvpHandler) return "PVP Arena";
                    if (active instanceof ShooterHandler) return "Shooter Game";
                    if (active instanceof EgoHandler) return "Ego vs Ehre";
                }
                return ""; // kein Spiel aktiv

            default:
                return ""; // unbekannter Placeholder
        }
    }
}
