package de.pano.circlesurvivalplugin.core;

import de.pano.circlesurvivalplugin.service.ChatUserService;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import de.pano.circlesurvivalplugin.util.MessageUtils;
import de.pano.circlesurvivalplugin.util.TimerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.stream.Collectors;

public class GameState {
    private final HashMap<UUID, Location> playerCenters = new HashMap<>();
    private final MessageUtils messageUtils;
    private final List<UUID> deadPlayer = new ArrayList<>();
    private final HashMap<UUID, Location> revivePlayer = new HashMap<>();
    private final List<String> invitedPlayer = new ArrayList<>();
    private final Plugin plugin;
    private GameStateEnum state = GameStateEnum.LOBBY;
    private int gameTimer = 0;
    private int PlayerLimit = 100;
    private String gameTimerFormatted = "00:00";
    private BukkitRunnable gameTimerRunner;

    public GameState(Plugin plugin, ChatUserService chatUserService) {
        this.messageUtils = new MessageUtils(chatUserService);
        this.plugin = plugin;
    }

    public void registerPlayerCenter(UUID playerUid, Location location) {
        Location loc = location.clone();
        playerCenters.put(playerUid, loc);
        Bukkit.getLogger().info("Player Registered: " + playerUid.toString() + " Size:" + playerCenters.size());
    }


    public HashMap<UUID, Location> getPlayerCenters() {
        return playerCenters.entrySet()
                .stream()
                .filter(entry -> isPlayerAlive(entry.getKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> b,
                        HashMap::new
                ));
    }

    public List<Player> getAllAlivePlayer() {
        return playerCenters.keySet().stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .filter(player -> !LuckPermsUtils.isAdmin(player.getUniqueId()))
                .filter(player -> !deadPlayer.contains(player.getUniqueId()))
                .toList();
    }

    public Location getLocationByPlayer(Player player) {
        return playerCenters.get(player.getUniqueId());
    }

    public List<Player> getAllOnlineAdmins() {
        return Bukkit.getOnlinePlayers()
                .stream()
                .filter(player -> LuckPermsUtils.isAdmin(player.getUniqueId()))
                .map(player -> (Player) player)
                .toList();
    }

    public HashMap<UUID, Location> getAllPlayerCenters() {
        return playerCenters;
    }

    public List<UUID> getDeadPlayer() {
        return deadPlayer;
    }

    public boolean isPlayerDead(final Player player) {
        return deadPlayer.contains(player.getUniqueId());
    }

    public boolean isPlayerAlive(final UUID uuid) {
        return !deadPlayer.contains(uuid);
    }

    public void setPlayerDead(final Player player, GameDeathEnum deathEnum) {
        setPlayerDead(player, deathEnum, "");
    }

    public void setPlayerDead(final Player player, GameDeathEnum deathEnum, String cause) {
        UUID uuid = player.getUniqueId();

        // Spieler markieren
        if (!deadPlayer.contains(uuid)) {
            deadPlayer.add(uuid);
        }

        // Blitz ohne Schaden erzeugen
        Location loc = player.getLocation();
        loc.getWorld().strikeLightningEffect(loc);
        loc.getWorld().playSound(loc, "entity.lightning_bolt.thunder", 1.0f, 1.0f);
        Bukkit.broadcast(messageUtils.createDeathMessageByType(player, cause, deathEnum));
        // Spieler kicken
        player.kickPlayer("§cDu wurdest eliminiert!");
    }

    public void revivePlayer(OfflinePlayer player) {
        if (deadPlayer.contains(player.getUniqueId())) {
            deadPlayer.remove(player.getUniqueId());
            var loc = playerCenters.get(player.getUniqueId());
            playerCenters.keySet().forEach(p -> Bukkit.getLogger().info(p.toString()));
            revivePlayer.put(player.getUniqueId(), loc != null ? loc.clone() : null);
            playerCenters.remove(player.getUniqueId());
        }
    }

    public boolean isInvited(Player player) {
        var invPlayer = invitedPlayer.stream()
                .filter(invitedPlayer -> invitedPlayer.equalsIgnoreCase(player.getName()))
                .toList();
        return !invPlayer.isEmpty();
    }

    public void invitePlayer(String playerName) {
        invitedPlayer.add(playerName);
    }

    public List<String> getInvitedPlayer() {
        return invitedPlayer;
    }

    public GameStateEnum getState() {
        return state;
    }

    public void setState(GameStateEnum state) {
        this.state = state;
    }

    public int getGameTimer() {
        return gameTimer;
    }

    public void pauseGameTimer() {
        gameTimerRunner.cancel();
    }

    public void startGameTimer() {
        gameTimerRunner = new BukkitRunnable() {

            @Override
            public void run() {
                gameTimerFormatted = TimerUtil.formatTime(gameTimer);
                gameTimer++;
            }
        };
        gameTimerRunner.runTaskTimer(plugin, 20L, 20L);
    }

    public boolean isPlayerRevive(Player player) {
        return revivePlayer.containsKey(player.getUniqueId());
    }

    public void removeRevivePlayer(Player player) {
        revivePlayer.remove(player.getUniqueId());
    }

    public Location getCenterByRevivedPlayer(Player player) {
        return revivePlayer.get(player.getUniqueId());
    }

    public String getGameTimerFormatted() {
        return gameTimerFormatted;
    }

    public int getPlayerLimit() {
        return PlayerLimit;
    }

    public void setPlayerLimit(int playerLimit) {
        PlayerLimit = playerLimit;
    }
}
