package de.pano.circlesurvivalplugin.service;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.util.MessageUtils;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import dev.lone.itemsadder.api.CustomFurniture;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class VoteService {
    private final GameState gameState;
    private final Plugin plugin;
    private final MessageUtils messageUtils;
    private final Map<UUID, Boolean> playerVote = new HashMap<>();
    private final Map<Location, Color> beacon = new HashMap<>();
    private final List<CustomFurniture> placedVoteStations = new ArrayList<>();
    private BukkitTask beaconEffect;
    private static BossBar voteBar;
    private static String question;

    public VoteService(GameState gameState, Plugin plugin, ChatUserService chatUserService) {
        this.gameState = gameState;
        this.plugin = plugin;
        this.messageUtils = new MessageUtils(chatUserService);
    }

    public void startVote(String voteMessage) {
        gameState.getAllAlivePlayer().forEach(this::placeVoteStation);
        hide();
        question = voteMessage;
        showTitleQuestion(voteMessage);
        startBeaconEffect();
        voteBar = Bukkit.createBossBar(formatTitle(0.0), BarColor.GREEN, BarStyle.SEGMENTED_10);
        voteBar.setProgress(0.0);
        for (Player player : Bukkit.getOnlinePlayers()) {
            voteBar.addPlayer(player);
        }
    }

    public void stopVote() {
        var yesCount = getYesVoteCount();
        var noCount = getNoVoteCount();
        hide();
        sendResultMessage(yesCount, noCount);
        removeAllFurniture();
        beaconEffect.cancel();
        this.playerVote.clear();
        this.beacon.clear();
        this.placedVoteStations.clear();

    }

    public void revealResults() {
        var yesCount = getYesVoteCount();
        var noCount = getNoVoteCount();
        sendResultMessage(yesCount, noCount);
    }

    public void addPlayerVote(Player player, boolean vote, Location location) {
        if (!hasPlayerAlreadyVoted(player)) {
            playerVote.put(player.getUniqueId(), vote);
            beacon.put(location, vote ? Color.GREEN : Color.RED);
            updateProgress(getYesVoteCount(), playerVote.size());
            player.sendMessage(Component.text("Du hast deine Stimme Abgegeben: ", NamedTextColor.GOLD)
                    .append(Component.text(vote ? "JA" : "NEIN", NamedTextColor.LIGHT_PURPLE)));
            Bukkit.broadcast(messageUtils.createVoteMessage(player));

        } else {
            player.sendMessage(Component.text("Du hast bereits abgestimmt und kannst nicht erneut abstimmen!", NamedTextColor.DARK_RED));
        }
    }

    public boolean hasPlayerAlreadyVoted(Player player) {
        var vote = playerVote.get(player.getUniqueId());
        return vote != null;
    }

    public int getVoteResultPercent() {
        var size = playerVote.size();
        var yesVotes = playerVote.values().stream().filter(vote -> vote).toList().size();
        return Math.round((100f * yesVotes) / size);
    }

    public int getYesVoteCount() {
        return playerVote.values().stream().filter(vote -> vote).toList().size();
    }

    public int getNoVoteCount() {
        return playerVote.size() - getYesVoteCount();
    }

    public Map<UUID, Boolean> getPlayerVotes() {
        return playerVote;
    }


    private void placeVoteStation(Player player) {
        var center = gameState.getLocationByPlayer(player).clone();
        var locYes = center.clone().add(2, 1, 1).getBlock();
        var locNo = center.clone().add(2, 1, -1).getBlock();

        var voteYes = CustomFurniture.spawn("pgeneric:vote_terminal_yes", locYes);
        var voteNo = CustomFurniture.spawn("pgeneric:vote_terminal_no", locNo);
        placedVoteStations.addAll(List.of(voteYes, voteNo));
    }

    public void startBeaconEffect() {
        beaconEffect = new BukkitRunnable() {
            @Override
            public void run() {
                beacon.forEach((loc, color) -> {
                    for (double y = 2.5; y < 60; y += 0.2) {
                        loc.getWorld().spawnParticle(
                                Particle.DUST,
                                loc.clone().add(0, y, 0),
                                5,
                                0.05, 0, 0.05,
                                new Particle.DustOptions(color, 0.4f)
                        );
                    }
                });
            }
        }.runTaskTimer(plugin, 0L, 2L); // alle 2 Ticks
    }

    private void showTitleQuestion(String question) {
        Bukkit.getOnlinePlayers().forEach(player -> {
            player.sendTitle("§eAbstimmung gestartet!", "§f" + question, 10, 60, 10);
        });
    }

    private void sendResultMessage(int yesCount, int noCount) {
        Bukkit.broadcast(Component.text("Die Abstimmung hat folgendes Ergebnis gebracht", NamedTextColor.BLUE)
                .appendNewline()
                .append(Component.text("Ja: ", NamedTextColor.WHITE))
                .append(Component.text(String.valueOf(yesCount), NamedTextColor.GREEN))
                .appendNewline()
                .append(Component.text("Nein: ", NamedTextColor.WHITE))
                .append(Component.text(String.valueOf(noCount), NamedTextColor.RED)));
    }

    public static void hide() {
        if (voteBar != null) {
            voteBar.removeAll();
            voteBar = null;
            question = null;
        }
    }

    private static String formatTitle(double percent) {
        int percentage = (int) Math.round(percent * 100);
        return "§eAbstimmung: §f" + question + " §7(§aJA: " + percentage + "%§7)";
    }

    public static void updateProgress(int yesVotes, int totalVotes) {
        if (voteBar == null || totalVotes == 0) return;

        double progress = (double) yesVotes / totalVotes;
        voteBar.setProgress(progress);
        voteBar.setTitle(formatTitle(progress));
    }

    public void removeAllFurniture() {
        placedVoteStations.forEach(f -> {
            f.remove(false);
        });

        var world = Bukkit.getWorld(WorldUtils.CIRCLE_WORD_NAME);
        if (world != null) {
            for (Entity entity : world.getEntities()) {
                if (entity.getType().equals(EntityType.PLAYER)) continue;
                try {
                    CustomFurniture furniture = CustomFurniture.byAlreadySpawned(entity);
                    if (furniture != null) {
                        furniture.remove(false);
                    }
                } catch (Exception ignored) {
                }

            }
        }
    }

}
