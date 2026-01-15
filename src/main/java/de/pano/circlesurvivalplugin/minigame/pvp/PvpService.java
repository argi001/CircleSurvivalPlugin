package de.pano.circlesurvivalplugin.minigame.pvp;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.service.FreezeService;
import de.pano.circlesurvivalplugin.ui.PvpMenu;
import de.pano.circlesurvivalplugin.util.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class PvpService {
    private final Plugin plugin;
    private final GameState gameState;
    private final List<UUID> fightPlayer = new ArrayList<>();
    private final Map<UUID, UUID> currentDuels = new HashMap<>();
    private BukkitTask duelMonitor;


    public PvpService(Plugin plugin, GameState gameState) {
        this.plugin = plugin;
        this.gameState = gameState;
    }

    public void startGame() {
        if (currentDuels.size() > 1) {
            gameState.getAllOnlineAdmins().forEach(player -> player.sendMessage(ChatColor.RED + "Aktuell läuft noch ein Duell."));
            return;
        }
        final var duels = getRandomDuel();
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "screeneffect fullscreen BLACK 10 40 30 freeze all");
        movePlayerTogether(duels);
        gameState.getAllOnlineAdmins().forEach(this::addControls);
    }

    private void addControls(Player player) {
        player.getInventory().setItem(6, GuiUtils.getControlItem("_iainternal:icon_next_orange", "Nächstes Duell"));
        player.getInventory().setItem(4, GuiUtils.getControlItem("_iainternal:icon_cancel", "Duelle Beenden"));
        player.getInventory().setItem(2, GuiUtils.getControlItem("_iainternal:icon_arrow_chest", "PVP Kit"));

    }


    private void movePlayerTogether(Map<Player, Player> duels) {
        duels.forEach((player1, player2) -> {
            FreezeService.freezePlayer(player1);
            FreezeService.freezePlayer(player2);
            TeleportUtils.safeTeleport(player1, new Location(player1.getWorld(), 13, 61, 7));
            TeleportUtils.safeTeleport(player2, new Location(player2.getWorld(), 1, 61, 7));
            giveKitTo(player1);
            giveKitTo(player2);

            currentDuels.put(player1.getUniqueId(), player2.getUniqueId());
            currentDuels.put(player2.getUniqueId(), player1.getUniqueId());

            startDuelMonitor(player1, player2);
            Bukkit.getScheduler().runTaskLater(plugin, () -> startFinalCountdownForPlayers(player1, player2), 60);

        });
    }

    private Map<Player, Player> getRandomDuel() {
        final var allPlayers =
                gameState.getAllAlivePlayer().stream()
                        .filter(player -> !fightPlayer.contains(player.getUniqueId()))
                        .toList();
        List<Player> players = new ArrayList<>(allPlayers);


        if (players.size() < 2) {
            gameState.getAllOnlineAdmins().forEach(admin -> {
                admin.sendMessage(ChatColor.RED + " Keine PVP Matches mehr übrig alle haben gekämpft!");
            });
            MiniGameManager.stopPvp();
            throw new IllegalStateException("Keine PVP Matches mehr übrig alle haben gekämpft!");
        }
        Collections.shuffle(players);
        Map<Player, Player> duels = new HashMap<>();
        if (players.size() >= 2) {
            var p1 = players.get(0);
            var p2 = players.get(1);
            duels.put(p2, p1);
            fightPlayer.add(p1.getUniqueId());
            fightPlayer.add(p2.getUniqueId());
        }
        return duels;
    }

    public static void giveKitTo(Player player) {
        List<ItemStack> kit = PvpKitStorage.getKit();

        if (kit == null) {
            player.sendMessage("§cKein Kit definiert.");
            return;
        }
        WorldUtils.healPlayer(player);
        for (ItemStack item : kit) {
            player.getInventory().addItem(item.clone());
        }
    }


    public void stopGame() {
        duelMonitor.cancel();
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "screeneffect fullscreen BLACK 10 40 30 freeze all");
        gameState.getAllAlivePlayer().forEach(player -> {
            TeleportUtils.safeTeleport(player, gameState.getLocationByPlayer(player).clone().add(0, 1, 0));
        });
        Bukkit.getOnlinePlayers().forEach(WorldUtils::clearInvAndHeal);
        currentDuels.clear();
        fightPlayer.clear();
    }

    private void startDuelMonitor(Player player1, Player player2) {
        duelMonitor = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player1.isOnline() || player1.isDead() || gameState.isPlayerDead(player1)) {
                    endDuel(player2, player1);
                    cancel();
                } else if (!player2.isOnline() || player2.isDead() || gameState.isPlayerDead(player2)) {
                    endDuel(player1, player2);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 20L, 20L); // 1 Sekunde
    }

    private void endDuel(Player winner, Player loser) {
        winner.sendMessage("§aDu hast das Duell gewonnen!");
        loser.sendMessage("§cDu wurdest besiegt!");

        currentDuels.clear();
        FireWorkUtils.celebrateWinner(winner, plugin);
        gameState.getAllOnlineAdmins().forEach(admin -> admin.sendMessage("§7Duell beendet: §a" + winner.getName() + " §7hat gegen §c" + loser.getName() + " §7gewonnen."));

        // nächstes Duell?
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            TeleportUtils.safeTeleport(winner, gameState.getLocationByPlayer(winner).clone().add(0, 1, 0));
        }, 60L);
    }

    public void onInteract(PlayerInteractEvent event) {
        if (!LuckPermsUtils.isAdmin(event.getPlayer().getUniqueId())) return;
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        String display = item.getItemMeta().getDisplayName();
        if (display.contains("Nächstes Duell")) {
            this.startGame();

        } else if (display.contains("Duelle Beenden")) {
            MiniGameManager.stopPvp();
        } else if (display.contains("PVP Kit")) {
            PvpMenu.open(event.getPlayer());
        }
        event.setCancelled(true);
    }

    private void startFinalCountdownForPlayers(Player player1, Player player2) {
        new BukkitRunnable() {
            int count = 3;

            @Override
            public void run() {
                if (count > 0) {
                    for (Player player : gameState.getAllAlivePlayer()) {
                        if (!player.isOnline()) continue;

                        player.sendActionBar("§ePVP Kampf startet in §c" + count + "...");
                        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
                    }
                    count--;
                } else {
                    for (Player player : gameState.getAllAlivePlayer()) {
                        if (!player.isOnline()) continue;
                        player.sendActionBar("§aPVP Kampf beginnt!");
                        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1f);
                    }
                    FreezeService.unfreezePlayer(player1);
                    FreezeService.unfreezePlayer(player2);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 20L); // Alle Sekunde
    }
}
