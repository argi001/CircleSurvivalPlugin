package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.service.MiniGameService;
import de.pano.circlesurvivalplugin.ui.ChallengeMenu;
import de.pano.circlesurvivalplugin.ui.MlgMenu;
import de.pano.circlesurvivalplugin.ui.PvpMenu;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

import static org.bukkit.Bukkit.getLogger;


public class MenuInventoryListener implements Listener {
    private final static int MAX_CHALLENGES = 7;
    private final static String START_OPT = "start";
    private final MiniGameService miniGameService;
    private final JavaPlugin plugin;

    public MenuInventoryListener(MiniGameService miniGameService, JavaPlugin plugin) {
        this.miniGameService = miniGameService;
        this.plugin = plugin;
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) return;
        event.setCancelled(true); // Verhindere Herausnehmen

        String name = clicked.getItemMeta().getDisplayName();
        UUID uuid = player.getUniqueId();
        int currentPage = ChallengeMenu.getPage(uuid);

        if (name.contains("Nächstes")) {
            if (currentPage < MAX_CHALLENGES) {
                ChallengeMenu.open(player, currentPage + 1);
            } else {
                ChallengeMenu.open(player, 1);
            }
        } else if (name.contains("Vorheriges")) {
            if (currentPage > 1) {
                ChallengeMenu.open(player, currentPage - 1);
            } else {
                ChallengeMenu.open(player, MAX_CHALLENGES);
            }
        } else if (name.contains("Start PVP")) {
            getLogger().info("Clicked Start PVP");
            player.closeInventory();
            PvpMenu.handleOnStartPVP(event, player);
        } else if (name.contains("Water Bucket MLG")) {
            player.closeInventory();
            MlgMenu.openMLGHeightSign(player, plugin, "water");
        } else if (name.contains("Wind Charge MLG")) {
            player.closeInventory();
            MlgMenu.openMLGHeightSign(player, plugin, "wind");
        } else if (name.contains("Bett MLG")) {
            player.closeInventory();
            MlgMenu.openMLGHeightSign(player, plugin, "bed");
        } else if (name.contains("Boot MLG")) {
            player.closeInventory();
            MlgMenu.openMLGHeightSign(player, plugin, "boat");
        } else if (name.contains("Slime MLG")) {
            player.closeInventory();
            MlgMenu.openMLGHeightSign(player, plugin, "slime");
        } else if (name.contains("Cobweb MLG")) {
            player.closeInventory();
            MlgMenu.openMLGHeightSign(player, plugin, "cobweb");
        } else if (name.contains("Scaffolding MLG")) {
            player.closeInventory();
            MlgMenu.openMLGHeightSign(player, plugin, "scaffolding");
        } else if (name.contains("Start")) {
            player.closeInventory();
            handleStart(currentPage, player);
        } else if (name.contains("Laufende Challenge beenden")) {
            player.closeInventory();
            MiniGameManager.stopActiveGame();
        }
    }

    private void handleStart(int challengeId, Player player) {
        switch (challengeId) {
            case 1:
                miniGameService.handleTnt(new String[]{START_OPT}, player);
                break;
            case 2:
                miniGameService.handleTower(START_OPT, player);
                break;
            case 3:
                miniGameService.handleMonster(START_OPT, player);
                break;
            case 4:
                miniGameService.handleShooter(START_OPT, player);
                break;
            case 5:
                miniGameService.handlePvp(START_OPT, player);
                break;
            case 6:
                miniGameService.handleMlg(new String[]{START_OPT}, player);
                break;
            case 7:
                miniGameService.handleEgo(START_OPT, player);
        }
    }

}
