package de.pano.circlesurvivalplugin.minigame.monster;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.util.GuiUtils;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.TitlePart;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import static org.bukkit.Bukkit.getLogger;

public class MonsterService {

    private final GameState gameState;
    private final Plugin plugin;
    private BukkitTask waveTask;
    private double speedSec = 5.0;

    private int playTimeTicks = 300 * 20;


    public MonsterService(GameState gameState, Plugin plugin) {
        this.gameState = gameState;
        this.plugin = plugin;
    }

    public void startGame() {
        gameState.getAllOnlineAdmins().forEach(this::addControls);
        gameState.getAllAlivePlayer().forEach(player -> {
            WorldUtils.healPlayer(player);
            player.getInventory().setItemInOffHand(createShield());
            player.getInventory().setItemInMainHand(createSword());
            player.getInventory().addItem(createInstantHealPotions());
        });
        WorldUtils.setNightTime();
        startWaveCountdown();
    }

    public static ItemStack createInstantHealPotions() {
        // Erstelle einen Stack aus 3 gewöhnlichen Potions
        ItemStack potions = new ItemStack(Material.POTION, 3);

        // Meta in PotionMeta casten
        PotionMeta meta = (PotionMeta) potions.getItemMeta();
        if (meta != null) {
            // Setze den Potion-Typ auf Instant Heal
            meta.setBasePotionData(new PotionData(PotionType.HEALING));

            // Optional: eigenen Namen vergeben
            meta.setDisplayName("§cSofort-Heiltrank");

            potions.setItemMeta(meta);
        }

        return potions;
    }

    public ItemStack createSword() {
        ItemStack sword = ItemStack.of(Material.STONE_SWORD);

        // Hole das ItemMeta und setze es unzerstörbar
        ItemMeta meta = sword.getItemMeta();
        if (meta != null) {
            meta.setUnbreakable(true);
            sword.setItemMeta(meta);
        }
        return sword;
    }

    public ItemStack createShield() {
        ItemStack sword = ItemStack.of(Material.SHIELD);

        // Hole das ItemMeta und setze es unzerstörbar
        ItemMeta meta = sword.getItemMeta();
        if (meta != null) {
            meta.setUnbreakable(true);
            sword.setItemMeta(meta);
        }
        return sword;
    }

    public void stopGame() {
        if (waveTask != null) waveTask.cancel();
        WorldUtils.deleteAllEntity();
        WorldUtils.setTimeDay();

        gameState.getAllAlivePlayer().forEach(WorldUtils::clearInvAndHeal);
    }

    private void addControls(Player player) {
        player.getInventory().setItem(2, GuiUtils.getControlItem("_iainternal:icon_left_blue", "Langsamer"));
        player.getInventory().setItem(6, GuiUtils.getControlItem("_iainternal:icon_right_blue", "Schneller"));
    }


    private void spawnZombie(Player player) {
        final var world = player.getWorld();
        Location loc = gameState.getLocationByPlayer(player).clone();
        loc.setY(61.0);

        Zombie zombie = (Zombie) world.spawnEntity(loc, EntityType.ZOMBIE);
        zombie.setTarget(player);

        String rawName = ":zombie:";
        String parsedName = FontImageWrapper.replaceFontImages(rawName);

        zombie.setCustomName(parsedName);
        zombie.setCustomNameVisible(true);
    }

    private void startWaveCountdown() {
        new BukkitRunnable() {
            int count = 3;

            @Override
            public void run() {
                if (count > 0) {
                    final var title = Component.text("Monster Wave startet in...", TextColor.fromHexString("#FF5F5D"), TextDecoration.BOLD);
                    gameState.getAllAlivePlayer().forEach(player -> {
                        player.sendTitlePart(TitlePart.TITLE, title);
                        player.sendTitlePart(TitlePart.SUBTITLE, Component.text(count, TextColor.fromHexString("#2ecc71")));
                        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
                    });
                    count--;
                } else {
                    gameState.getAllAlivePlayer().forEach(player -> {
                        player.playSound(player.getLocation(), Sound.ENTITY_ZOMBIE_AMBIENT, 1f, 0.8f);
                        spawnZombie(player);
                    });
                    startZombieSpawner();
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void updateSpeedStatus() {
        String display = "§eSpawnrate: §6" + speedSec + "s";
        Component component = Component.text(display);
        for (Player player : gameState.getAllOnlineAdmins()) {
            player.sendActionBar(component);
        }
    }

    private void startZombieSpawner() {
        waveTask = new BukkitRunnable() {
            int zombieTicker = 0;

            @Override
            public void run() {
                if (speedSec * 20 == zombieTicker) {
                    gameState.getAllAlivePlayer().forEach(player -> {
                        spawnZombie(player);
                    });
                    zombieTicker = 0;
                } else {
                    zombieTicker += 10;
                }
                updateSpeedStatus();
                if ((playTimeTicks) <= 0) {
                    getLogger().info("Playtime Over End Game!" + playTimeTicks);
                    gameState.getAllAlivePlayer().forEach(player -> player.sendTitle(
                            "&aDu hast alle Waves überlebt!",
                            "&bGlückwunsch du bist einer von " + gameState.getAllAlivePlayer().size() + " Überlebenden"));
                    stopGame();
                }
                playTimeTicks -= 10;

            }
        }.runTaskTimer(plugin, 0L, 10L);
    }

    public void onInteract(PlayerInteractEvent event) {
        if (!LuckPermsUtils.isAdmin(event.getPlayer().getUniqueId())) return;
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        String display = item.getItemMeta().getDisplayName();
        waveTask.cancel();
        if (display.contains("Langsamer")) {
            speedSec += 0.5;
        } else if (display.contains("Schneller")) {
            speedSec = Math.max(1.0, speedSec - 0.5);
        }

        updateSpeedStatus();
        startZombieSpawner();
        event.setCancelled(true);
    }
}
