package de.pano.circlesurvivalplugin.minigame.ego;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.model.EgoSquad;
import de.pano.circlesurvivalplugin.util.*;
import dev.lone.itemsadder.api.CustomFurniture;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class EgoService {
    private final static int VICTIM_COUNT = 5;
    private static Location VICTIM_CENTER;
    private static Location DECISION_CENTER;
    private final GameState gameState;
    private final Plugin plugin;
    private EgoSquad currentSquad;
    private final List<UUID> pastSquads = new ArrayList<>();
    private Player lastDecisionMaker;
    private final List<CustomFurniture> furnitures = new ArrayList<>();

    public EgoService(GameState gameState, Plugin plugin) {
        this.gameState = gameState;
        this.plugin = plugin;
    }

    public void startGame() {
        if (currentSquad != null) {
            gameState.getAllOnlineAdmins().forEach(player -> {
                player.sendMessage(Component.text("Aktuell läuft noch eine Entscheidung warte bis diese vorüber ist!", NamedTextColor.RED, TextDecoration.BOLD));
            });
            return;
        }
        try {
            initLocations();
            getRandomEgoSquad();
            if (currentSquad != null) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "screeneffect fullscreen BLACK 10 40 30 freeze all");
                movePlayerTogether();
                moveDecisionMaker();
                gameState.getAllOnlineAdmins().forEach(this::addControls);
            }
        } catch (RuntimeException e) {
            gameState.getAllOnlineAdmins().forEach(player -> {
                player.sendMessage(Component.text("Bei der Ausführung ist ein Fehler aufgetreten: ", NamedTextColor.RED, TextDecoration.BOLD)
                        .append(Component.text(e.getMessage(), NamedTextColor.GRAY)));
            });
        }
    }

    public void stopGame() {
        cleanup(null);
        pastSquads.clear();
        currentSquad = null;
        lastDecisionMaker = null;
        Bukkit.getOnlinePlayers().forEach(WorldUtils::clearInvAndHeal);
    }

    protected void initLocations() throws RuntimeException {
        if (VICTIM_CENTER == null || DECISION_CENTER == null) {
            var world = Bukkit.getWorld(WorldUtils.CIRCLE_WORD_NAME);
            if (world == null) {
                throw new RuntimeException("Fehler: Welt '" + WorldUtils.CIRCLE_WORD_NAME + "' konnte nicht gefunden werden!");
            }
            VICTIM_CENTER = new Location(world, 12.5, 61, 5.5, 90, 0);
            DECISION_CENTER = new Location(world, 2.5, 61, 7.5, -90, 0);
        }
    }

    protected void addControls(Player player) {
        player.getInventory().setItem(6, GuiUtils.getControlItem("_iainternal:icon_next_orange", "Nächste Teilnehmer", "next"));
        player.getInventory().setItem(4, GuiUtils.getControlItem("_iainternal:icon_cancel", "Spiel Beenden", "cancel"));
    }

    protected void getRandomEgoSquad() {
        final var allPlayers =
                gameState.getAllAlivePlayer().stream()
                        .filter(player -> !pastSquads.contains(player.getUniqueId()))
                        .toList();
        if (allPlayers.size() < VICTIM_COUNT + 1) {
            gameState.getAllOnlineAdmins().forEach(p -> p.sendMessage(Component.text("Es sind nicht mehr genügend Spieler übrig für ein Ego Spiel!", NamedTextColor.RED)));
            MiniGameManager.stopActiveGame();
            return;
        }
        Bukkit.broadcastMessage("§e[Minigame] §aEgo vs Ehre wurde gestartet!");

        List<Player> players = new ArrayList<>(allPlayers);
        Collections.shuffle(players);
        var victims = new ArrayList<Player>();
        for (int i = 0; i < VICTIM_COUNT; i++) {
            if (i == VICTIM_COUNT - 1 && lastDecisionMaker != null
                    && !victims.contains(lastDecisionMaker)
                    && !gameState.isPlayerDead(lastDecisionMaker)) {
                victims.add(lastDecisionMaker);
            } else {
                victims.add(players.get(i));
            }
        }
        victims.forEach(p -> pastSquads.add(p.getUniqueId()));
        this.currentSquad = new EgoSquad(victims, players.get(VICTIM_COUNT), false);
    }

    protected void moveDecisionMaker() {
        Player player = currentSquad.getDecisionMaker();
        if (player != null) {
            TeleportUtils.safeTeleport(player, DECISION_CENTER);
        }
        var locYes = DECISION_CENTER.clone().add(2, 0, 1).getBlock();
        var locNo = DECISION_CENTER.clone().add(2, 0, -1).getBlock();

        var yes = CustomFurniture.spawn("pgeneric:vote_terminal_yes", locYes);
        var no = CustomFurniture.spawn("pgeneric:vote_terminal_no", locNo);
        if (yes != null) furnitures.add(yes);
        if (no != null) furnitures.add(no);
    }

    protected void movePlayerTogether() {
        for (int i = 0; i < VICTIM_COUNT; i++) {
            Player player = currentSquad.getVictims().get(i);
            TeleportUtils.safeTeleport(player, VICTIM_CENTER.clone().add(0, 0, i));
        }
    }

    public void voted(Player player, boolean vote, Location location) {
        if (currentSquad.hasVoted()) return;
        FireWorkUtils.spawnFancyFirework(location);
        if (vote) {
            Bukkit.broadcast(Component.text(player.getName() + " hat für Ja gestimmt und Opfert sich für das Team :cinema:", NamedTextColor.GREEN));
        } else {
            Bukkit.broadcast(Component.text(player.getName() + " hat für Nein gestimmt und rettet sich selbst damit und eliminiert die anderen Spieler :o7:", NamedTextColor.RED));
        }
        currentSquad.setHasVoted(true);
        startCountdown(vote);
    }

    private void cleanup(Boolean vote) {
        furnitures.forEach(furniture -> {
            furniture.remove(false);
        });
        furnitures.clear();
        if (currentSquad == null) return;
        if (vote != null) {
            if (vote) {
                currentSquad.getVictims().forEach(this::teleportPlayerBackIfExists);
                lastDecisionMaker = null;
                return;
            } else {
                teleportPlayerBackIfExists(currentSquad.getDecisionMaker());
            }
            lastDecisionMaker = currentSquad.getDecisionMaker();
        } else {
            currentSquad.getVictims().forEach(this::teleportPlayerBackIfExists);
            teleportPlayerBackIfExists(currentSquad.getDecisionMaker());
        }

        currentSquad = null;
    }

    private void teleportPlayerBackIfExists(Player player) {
        if (player != null)
            TeleportUtils.safeTeleport(player, gameState.getLocationByPlayer(player).toHighestLocation().add(0, 1, 0));
    }

    protected void startCountdown(boolean vote) {
        new BukkitRunnable() {
            int seconds = 20;

            @Override
            public void run() {
                if (seconds <= 0) {
                    Bukkit.getOnlinePlayers().forEach(p -> {
                        p.showTitle(
                                Title.title(
                                        Component.text(":o7:"),
                                        Component.text("")
                                )
                        );
                    });
                    try {
                        if (vote) {
                            currentSquad.getDecisionMaker().setHealth(0);
                        } else {
                            currentSquad.getVictims().forEach(player -> player.setHealth(0));
                        }
                        cleanup(vote);
                    } catch (Exception e) {
                        Bukkit.getLogger().warning("Could not damage User -> pls check manually");
                    }
                    cancel();
                    return;
                }
                // Titel anzeigen
                Bukkit.getOnlinePlayers().forEach(p -> {
                    p.showTitle(
                            Title.title(
                                    Component.text(seconds, NamedTextColor.DARK_RED),
                                    Component.text("Zeit für ein paar letzte Worte", NamedTextColor.GOLD)
                            )
                    );
                    // Sound in den letzten 5 Sekunden
                    if (seconds <= 5) {
                        p.playSound(
                                p.getLocation(),
                                Sound.BLOCK_NOTE_BLOCK_PLING,
                                SoundCategory.MASTER,
                                1f,
                                1.5f
                        );
                    }
                });

                seconds--;
            }
        }.runTaskTimer(plugin, 0L, 20L); // alle 20 Ticks = 1 Sekunde
    }

    public void onPlayerMove(PlayerMoveEvent event) {
        if (currentSquad == null) return;
        var player = event.getPlayer();
        var victim = currentSquad.getVictims().stream().filter(p -> p.getUniqueId().equals(player.getUniqueId())).findFirst();
        if (victim.isEmpty()) return;
        if (event.hasChangedPosition()) {
            player.sendActionBar(Component.text("Du bist eingefroren!", NamedTextColor.AQUA));
            event.setCancelled(true);
        }
    }

    public void onInteract(PlayerInteractEvent event) {
        if (!LuckPermsUtils.isAdmin(event.getPlayer().getUniqueId())) return;
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        NamespacedKey key = new NamespacedKey(GuiUtils.NAMESPACE, GuiUtils.CONTROL_ACTION);
        String action = meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);

        if (action == null) return;

        switch (action) {
            case "next" -> this.startGame();
            case "cancel" -> MiniGameManager.stopEgo();
        }
        event.setCancelled(true);
    }
}
